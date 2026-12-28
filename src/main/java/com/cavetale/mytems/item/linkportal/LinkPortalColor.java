package com.cavetale.mytems.item.linkportal;

import com.cavetale.mytems.util.Text;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Color;
import org.bukkit.Material;

/**
 * All colors of link portals. The names are saved in items, blocks
 * and the LinkPortal database, so they must not be changed.
 *
 * Portals consist of two grayscale layers which are tinted by the
 * client. A color without a dye could be added here at any time.
 */
public enum LinkPortalColor {
    WHITE(Material.WHITE_DYE, 0xffffff, 0x8f9ca8),
    LIGHT_GRAY(Material.LIGHT_GRAY_DYE, 0xc8c8c0, 0x62625e),
    GRAY(Material.GRAY_DYE, 0x87959b, 0x2f383b),
    BLACK(Material.BLACK_DYE, 0x565064, 0x100e16),
    BROWN(Material.BROWN_DYE, 0xc08050, 0x4e2f18),
    RED(Material.RED_DYE, 0xff4a3c, 0x7c1410),
    ORANGE(Material.ORANGE_DYE, 0xff9a2e, 0x9a4206),
    YELLOW(Material.YELLOW_DYE, 0xffee55, 0x9c7c08),
    LIME(Material.LIME_DYE, 0xa8ff38, 0x3f7a0c),
    GREEN(Material.GREEN_DYE, 0x6fb01c, 0x26400a),
    CYAN(Material.CYAN_DYE, 0x2ce0d8, 0x0a5558),
    LIGHT_BLUE(Material.LIGHT_BLUE_DYE, 0x62d4ff, 0x15608c),
    BLUE(Material.BLUE_DYE, 0x4a68ff, 0x161c80),
    PURPLE(Material.PURPLE_DYE, 0xb04cff, 0x451070),
    MAGENTA(Material.MAGENTA_DYE, 0xff5cf2, 0x7c1a74),
    PINK(Material.PINK_DYE, 0xffa6c8, 0xa84468);

    public static final LinkPortalColor DEFAULT = WHITE;

    public final Material dye;
    public final Color rim;
    public final Color inside;
    public final TextColor textColor;
    public final String displayName;

    LinkPortalColor(final Material dye, final int rim, final int inside) {
        this.dye = dye;
        this.rim = Color.fromRGB(rim);
        this.inside = Color.fromRGB(inside);
        this.textColor = TextColor.color(rim);
        this.displayName = Text.toCamelCase(this, " ");
    }

    /** Return the color or null. */
    public static LinkPortalColor ofDye(final Material material) {
        for (final LinkPortalColor it : values()) {
            if (it.dye == material) return it;
        }
        return null;
    }

    /** Return the color or null. */
    public static LinkPortalColor forName(final String name) {
        for (final LinkPortalColor it : values()) {
            if (it.name().equals(name)) return it;
        }
        return null;
    }
}
