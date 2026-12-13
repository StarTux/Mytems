package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.season.SeasonSchedule;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import static com.cavetale.mytems.util.Text.wrapLore;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.format.NamedTextColor.GRAY;

/** Shared formatting for planting instructions and variety-specific requirements. */
public final class PlantLore {
    private final List<Component> lines = new ArrayList<>();

    public PlantLore(final Component displayName) {
        lines.add(displayName);
        section();
    }

    public void section() {
        lines.add(empty());
    }

    public void paragraph(final String text) {
        lines.addAll(wrapLore(text, c -> c.color(GRAY)));
    }

    public void plantingWindows(final SeasonSchedule planting) {
        for (final Climate climate : Climate.values()) {
            final String windows = planting.describe(climate);
            if (!windows.isEmpty()) paragraph(climate.getDisplayName() + " plots can be planted in " + windows + ".");
        }
    }

    public static String growthTime(final int days) {
        return days + (days == 1 ? " hour" : " hours");
    }

    List<Component> lines() {
        return lines;
    }
}
