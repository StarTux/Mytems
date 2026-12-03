package com.cavetale.mytems.item.acula;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.gear.GearItem;
import com.cavetale.mytems.gear.ItemSet;
import com.cavetale.mytems.util.Text;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.core.font.Unicode.tiny;
import static com.cavetale.mytems.util.Items.tooltip;
import static io.papermc.paper.datacomponent.item.TooltipDisplay.tooltipDisplay;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.format.NamedTextColor.*;

/**
 * Adds the shared components and set tooltip to each Acula item.
 */
@RequiredArgsConstructor
abstract class AculaItem implements GearItem {
    @Getter protected final Mytems key;
    @Getter protected Component displayName;
    @Getter protected final List<Component> baseLore = new ArrayList<>();
    protected ItemStack prototype;

    @Override
    public final void enable() {
        displayName = creepify(getRawDisplayName());
        prototype = getRawItemStack();
        baseLore.addAll(Text.wrapLore(tiny(getDescription().toLowerCase()), t -> t.color(RED)));
        if (getUsage() != null) {
            baseLore.add(empty());
            baseLore.addAll(getUsage());
        }
        prototype.unsetData(DataComponentTypes.REPAIRABLE);
        prototype.setData(DataComponentTypes.UNBREAKABLE);
        prototype.setData(
            DataComponentTypes.TOOLTIP_DISPLAY,
            tooltipDisplay().addHiddenComponents(DataComponentTypes.UNBREAKABLE)
        );
        tooltip(prototype, createTooltip());
        key.markItemStack(prototype);
    }

    protected abstract String getDescription();

    protected List<Component> getUsage() {
        return null;
    }

    protected abstract String getRawDisplayName();

    protected abstract ItemStack getRawItemStack();

    protected final ItemStack createArmorItem() {
        final ItemStack item = new ItemStack(key.material);
        item.setData(
            DataComponentTypes.EQUIPPABLE,
            item.getData(DataComponentTypes.EQUIPPABLE)
            .toBuilder().assetId(Key.key("mytems", "acula"))
        );
        return item;
    }

    @Override
    public ItemSet getItemSet() {
        return AculaItemSet.getInstance();
    }

    protected Component creepify(String in) {
        int len = in.length();
        int iter = 255 / len * 3 / 4;
        TextComponent.Builder cb = text();
        for (int i = 0; i < len; i += 1) {
            cb.append(text(in.substring(i, i + 1), TextColor.color(255 - iter * i, 0, 0)));
        }
        return cb.build();
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }
}
