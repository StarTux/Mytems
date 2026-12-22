package com.cavetale.mytems.item.garden;

import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.util.Json;
import com.cavetale.mytems.util.Text;
import io.papermc.paper.datacomponent.DataComponentTypes;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.core.font.Unicode.tiny;
import static com.cavetale.mytems.util.Items.tooltip;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.GRAY;
import static net.kyori.adventure.text.format.NamedTextColor.GREEN;

/**
 * A garden spray or tool with a few uses. It breaks when they run
 * out. The plants decide what it does.
 */
@Getter
@RequiredArgsConstructor
public final class PlantSpray implements Mytem {
    public static final int USES = 8;
    public static final int BRUSH_USES = 32;
    private final Mytems key;
    private Component displayName;
    private ItemStack prototype;

    @Override
    public void enable() {
        displayName = text(Text.toCamelCase(key, " "), GREEN);
        prototype = new ItemStack(key.material);
        prototype.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        prototype.setData(DataComponentTypes.MAX_DAMAGE, uses(key));
        prototype.setData(DataComponentTypes.DAMAGE, 0);
        tooltip(
            prototype,
            displayName,
            textOfChildren(
                Mytems.MOUSE_RIGHT,
                text(tiny(" " + action(key)), GRAY)
            )
        );
        key.markItemStack(prototype);
    }

    private static String action(final Mytems key) {
        return switch (key) {
        case POLLINATOR_BRUSH -> "pollinate plant";
        case BLIGHT_TREATMENT, BARK_SPRAY -> "treat tree";
        default -> "treat plant";
        };
    }

    /** How many times the item can be used. */
    public static int uses(final Mytems key) {
        return key == Mytems.POLLINATOR_BRUSH ? BRUSH_USES : USES;
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    /** Farming wears the spray down when it cures a plant. */
    @Override
    public void onPlayerItemDamage(final PlayerItemDamageEvent event) { }

    @Override
    public PlantSprayTag serializeTag(final ItemStack itemStack) {
        final PlantSprayTag tag = new PlantSprayTag();
        tag.load(key, itemStack);
        return tag.isEmpty() ? null : tag;
    }

    @Override
    public ItemStack deserializeTag(final String serialized) {
        final ItemStack itemStack = createItemStack();
        final PlantSprayTag tag = Json.deserialize(serialized, PlantSprayTag.class);
        if (tag != null && !tag.isEmpty()) tag.store(key, itemStack);
        return itemStack;
    }
}
