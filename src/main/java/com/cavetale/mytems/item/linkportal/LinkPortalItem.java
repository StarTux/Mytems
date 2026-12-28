package com.cavetale.mytems.item.linkportal;

import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.util.Json;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.core.font.Unicode.tiny;
import static com.cavetale.mytems.util.Items.tooltip;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.*;

/**
 * A portal in any color. This class only takes care of the color, so
 * that it survives on servers without the LinkPortal plugin. Said
 * plugin registers a subclass which can be placed.
 */
@Getter
@RequiredArgsConstructor
public class LinkPortalItem implements Mytem {
    private static final NamespacedKey COLOR = NamespacedKey.fromString("mytems:link_portal_color");
    private final Mytems key;
    private ItemStack prototype;
    private Component displayName;

    @Override
    public final void enable() {
        displayName = displayName(LinkPortalColor.DEFAULT);
        prototype = new ItemStack(key.material);
        key.markItemStack(prototype);
        dress(prototype, LinkPortalColor.DEFAULT);
    }

    @Override
    public final ItemStack createItemStack() {
        return prototype.clone();
    }

    /** Create a portal in the given color. */
    public static ItemStack createItemStack(final LinkPortalColor color) {
        final ItemStack item = Mytems.LINK_PORTAL.createItemStack();
        setColor(item, color);
        return item;
    }

    /** Return the color of a portal, or the default. */
    public static LinkPortalColor getColor(final ItemStack item) {
        final String name = item.getPersistentDataContainer().get(COLOR, PersistentDataType.STRING);
        final LinkPortalColor color = name != null ? LinkPortalColor.forName(name) : null;
        return color != null ? color : LinkPortalColor.DEFAULT;
    }

    public static void setColor(final ItemStack item, final LinkPortalColor color) {
        item.editPersistentDataContainer(tag -> {
                if (color == LinkPortalColor.DEFAULT) {
                    tag.remove(COLOR);
                } else {
                    tag.set(COLOR, PersistentDataType.STRING, color.name());
                }
            });
        dress(item, color);
    }

    private static void dress(final ItemStack item, final LinkPortalColor color) {
        // The order corresponds with the tint indexes in the resource pack.
        item.setData(
            DataComponentTypes.CUSTOM_MODEL_DATA,
            CustomModelData.customModelData()
                .addColor(color.inside)
                .addColor(color.rim)
                .build()
        );
        tooltip(
            item,
            List.of(
                displayName(color),
                text(tiny("links your portals"), GRAY),
                text(tiny("of the same color"), GRAY),
                text(tiny("craft with dye to color"), GRAY),
                textOfChildren(
                    Mytems.MOUSE_RIGHT,
                    text(tiny(" place"), GRAY)
                )
            )
        );
    }

    private static Component displayName(final LinkPortalColor color) {
        return text(color.displayName + " Link Portal", color.textColor);
    }

    @Override
    public final Component getDisplayName(final ItemStack item) {
        return displayName(getColor(item));
    }

    @Override
    public final LinkPortalTag serializeTag(final ItemStack item) {
        final LinkPortalTag tag = new LinkPortalTag();
        tag.load(key, item);
        return tag;
    }

    @Override
    public final ItemStack deserializeTag(final String serialized) {
        final ItemStack item = createItemStack();
        final LinkPortalTag tag = Json.deserialize(serialized, LinkPortalTag.class);
        if (tag != null && !tag.isEmpty()) tag.store(key, item);
        return item;
    }
}
