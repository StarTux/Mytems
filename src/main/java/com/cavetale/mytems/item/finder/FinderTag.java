package com.cavetale.mytems.item.finder;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.item.upgradable.UpgradableItemMenu;
import com.cavetale.mytems.item.upgradable.UpgradableItemTag;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.core.font.Unicode.tiny;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.space;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.*;
import static net.kyori.adventure.text.format.TextDecoration.STRIKETHROUGH;

public abstract class FinderTag extends UpgradableItemTag {
    public static final class Structure extends FinderTag {
        @Override
        public FinderTier getUpgradableItemTier() {
            return FinderTier.STRUCTURE;
        }
    }

    public static final class Secret extends FinderTag {
        @Override
        public FinderTier getUpgradableItemTier() {
            return FinderTier.SECRET;
        }
    }

    public static final class Mystic extends FinderTag {
        @Override
        public FinderTier getUpgradableItemTier() {
            return FinderTier.MYSTIC;
        }
    }

    public static final class Master extends FinderTag {
        @Override
        public FinderTier getUpgradableItemTier() {
            return FinderTier.MASTER;
        }
    }

    @Override
    public abstract FinderTier getUpgradableItemTier();

    @Override
    public final FinderItem getUpgradableItem() {
        return FinderItem.finderItem();
    }

    @Override
    public final List<Component> getTooltipDescription() {
        return List.of(text("Search structures", GRAY),
                       text("with this Finder.", GRAY),
                       empty(),
                       textOfChildren(Mytems.MOUSE_RIGHT, text(" Show structures", GRAY)),
                       text("ahead of you. Center one", GRAY),
                       text("to point the Finder at it.", GRAY),
                       empty(),
                       textOfChildren(text("Once located, ", GRAY), Mytems.MOUSE_LEFT),
                       text("the structure to", GRAY),
                       text("earn " + tiny("xp") + " and " + tiny("lv") + " up.", GRAY),
                       empty(),
                       textOfChildren(text(tiny("range"), GRAY), text(" " + getRange(), WHITE)));
    }

    @Override
    public final void onMenuCreated(UpgradableItemMenu menu) {
        menu.getGui().setItem(0, Mytems.MAGNIFYING_GLASS.createIcon(List.of(text("Find Structures", GRAY))), click -> {
                if (!click.isLeftClick()) return;
                final Player player = menu.getPlayer();
                player.closeInventory();
                player.sendMessage(
                    textOfChildren(
                        getUpgradableItemTier().getMytems(),
                        text(" Hold this item in your hand and ", GRAY),
                        Mytems.MOUSE_RIGHT,
                        text(" right click to see the structures ahead of you above your hotbar.", GRAY),
                        text(" Turn until an icon is between the brackets and click again.", GRAY),
                        text(" The Finder will point at that structure.", GRAY)
                    )
                );
                new FinderCompass(player, menu.getItemStack(), this).use();
            });
        final ItemStack infoItem = Mytems.INFO_BUTTON.createIcon(getFindableStructuresInfo());
        menu.getGui().setItem(8, infoItem);
    }

    @Override
    public final boolean shouldAutoPlaceArrows() {
        return true;
    }

    public final List<FoundType> getFindableStructures() {
        final List<FoundType> result = new ArrayList<>();
        for (FoundType foundType : FoundType.values()) {
            if (foundType.isDisabled()) {
                continue;
            }
            final FinderStat requiredStat = foundType.getRequiredStat();
            if (requiredStat == null || getEffectiveUpgradeLevel(requiredStat) > 0) {
                result.add(foundType);
            }
        }
        return result;
    }

    public final int getRange() {
        final int level = getUpgradeLevel(FinderStat.RANGE);
        if (level == 0) {
            return 100;
        }
        return ((FinderStat.RangeLevel) FinderStat.RANGE.getLevel(level)).getRange();
    }

    public final List<Component> getFindableStructuresInfo() {
        List<Component> result = new ArrayList<>();
        final List<FoundType> findable = getFindableStructures();
        final FinderTier thisTier = getUpgradableItemTier();
        result.add(text(thisTier.getDisplayName() + " can locate:", thisTier.getColor()));
        for (FoundType foundType : FoundType.values()) {
            if (foundType.isDisabled()) {
                continue;
            }
            final FinderTier tier = foundType.getRequiredTier();
            if (findable.contains(foundType)) {
                result.add(textOfChildren(tier.getMytems(), space(), text(foundType.getDisplayName(), tier.getColor())));
            } else {
                result.add(textOfChildren(tier.getMytems(), space(), text(foundType.getDisplayName(), tier.getColor(), STRIKETHROUGH)));
            }
        }
        return result;
    }
}
