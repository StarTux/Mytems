package com.cavetale.mytems.farming.inspection;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.season.SeasonWindow;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import static net.kyori.adventure.text.Component.join;
import static net.kyori.adventure.text.Component.space;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.JoinConfiguration.separator;
import static net.kyori.adventure.text.format.NamedTextColor.*;

/**
 * What Green Thumb tells a player: how the plant is doing and whatever is wrong with it.
 * Growth stages, counters and light levels belong in PlantDebug.
 */
@RequiredArgsConstructor
public final class PlantOverview {
    private final PlantVariety variety;
    private final List<Component> problems = new ArrayList<>();
    private final List<Component> notes = new ArrayList<>();
    private Component status = text("Growing well", GREEN);

    private PlantOverview status(final String value, final TextColor color) {
        status = text(value, color);
        return this;
    }

    public PlantOverview growing(final String value) {
        return status(value, GREEN);
    }

    public PlantOverview ready() {
        return status("Ready to harvest", GOLD);
    }

    /** Nothing is wrong and there is nothing to do. */
    public PlantOverview idle(final String value) {
        return status(value, GRAY);
    }

    public PlantOverview resting(final SeasonWindow until) {
        return idle(until == null ? "Resting" : "Resting until " + until.getDisplayName());
    }

    /** A special craving of this variety. Hint at it and leave the details to discovery. */
    public PlantOverview craving(final String value) {
        return status(value, LIGHT_PURPLE);
    }

    /** Add the most urgent problem first. Any problem takes the place of the status. */
    public PlantOverview problem(final String value) {
        // The rules phrase their problems as sentences.
        final String phrase = value.endsWith(".") ? value.substring(0, value.length() - 1) : value;
        problems.add(
            textOfChildren(
                space(),
                Mytems.NO,
                space(),
                text(phrase, YELLOW)
            )
        );
        return this;
    }

    public PlantOverview note(final Component value) {
        notes.add(
            textOfChildren(
                space(),
                Mytems.INFO_BUTTON,
                space(),
                value
            )
        );
        return this;
    }

    public PlantOverview note(final String value) {
        return note(text(value, GRAY));
    }

    public boolean hasProblems() {
        return !problems.isEmpty();
    }

    /** Time until the plant goes thirsty, including water waiting in the soil. */
    public PlantOverview water(final Duration remaining, final boolean reserve) {
        if (remaining.isZero()) return problem("Needs water");
        note(
            textOfChildren(
                text("Dry in ", GRAY),
                text(approximate(remaining), AQUA)
            )
        );
        if (!reserve) {
            note("Room for more water");
        }
        return this;
    }

    /** Growth days would be misleading here. Players plan their next visit in real time. */
    static String approximate(final Duration duration) {
        final long minutes = Math.round(duration.toSeconds() / 300.0) * 5L;
        if (minutes < 5L) return "a few minutes";
        if (minutes < 60L) return "about " + minutes + " minutes";
        final long halves = Math.round(duration.toSeconds() / 1800.0);
        if (halves <= 2L) return "about 1 hour";
        return "about " + halves / 2L + (halves % 2L == 0L ? "" : "½") + " hours";
    }

    public List<Component> lines() {
        final List<Component> lines = new ArrayList<>();
        lines.add(
            textOfChildren(
                variety.getPlantingItem(),
                text(variety.getDisplayName(), GREEN),
                text(" · ", DARK_GRAY),
                hasProblems() ? text("Struggling", RED) : status
            )
        );
        lines.addAll(problems);
        lines.addAll(notes);
        return lines;
    }

    /** Decorative plants need nothing. */
    public List<Component> lockedLines() {
        return List.of(
            textOfChildren(
                variety.getPlantingItem(),
                text(variety.getDisplayName(), GREEN),
                text(" · ", DARK_GRAY),
                text("Growth locked", GRAY)
            ),
            textOfChildren(
                space(),
                Mytems.INFO_BUTTON,
                text(" Breaking this plant drops nothing", GRAY)
            )
        );
    }
}
