package com.cavetale.mytems.farming.season;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import java.time.Instant;
import java.util.EnumSet;
import java.util.StringJoiner;
import java.util.function.Predicate;
import org.bukkit.World;
import org.bukkit.block.Block;

/** Inclusive, wrapping interval shared by planting and growth. */
public record GrowingSeason(SeasonWindow start, SeasonWindow end, Climate favoriteClimate) {
    public boolean allows(final Climate climate, final SeasonWindow window) {
        if (climate == favoriteClimate && (window == start.previous() || window == end.next())) return true;
        return window.isBetween(start, end);
    }

    /** The next local window after the current one, or null if there is none. */
    public SeasonWindow next(final Climate climate, final SeasonWindow current, final Predicate<SeasonWindow> available) {
        for (SeasonWindow window = current.next(); window != current; window = window.next()) {
            if (allows(climate, window) && available.test(window)) return window;
        }
        return null;
    }

    public SeasonWindow next(final Climate climate, final SeasonWindow current) {
        return next(climate, current, window -> true);
    }

    public String describe() {
        return describe(start, end);
    }

    public String describe(final Climate climate) {
        return describe(climate, window -> true);
    }

    /** Describe the actual local windows, including interruptions by leaf shedding. */
    public String describe(final Climate climate, final Predicate<SeasonWindow> available) {
        final EnumSet<SeasonWindow> windows = EnumSet.noneOf(SeasonWindow.class);
        for (final SeasonWindow window : SeasonWindow.values()) {
            if (allows(climate, window) && available.test(window)) windows.add(window);
        }
        if (windows.isEmpty()) return "None";
        if (windows.size() == SeasonWindow.values().length) return "Year-round";
        final StringJoiner result = new StringJoiner(", ");
        for (final SeasonWindow first : windows) {
            if (windows.contains(first.previous())) continue;
            SeasonWindow last = first;
            while (windows.contains(last.next())) last = last.next();
            result.add(describe(first, last));
        }
        return result.toString();
    }

    private static String describe(final SeasonWindow first, final SeasonWindow last) {
        if (last.next() == first) return "Year-round";
        if (first == last) return first.getDisplayName();
        return first.getDisplayName() + " – " + last.getDisplayName();
    }

    public String plantingProblem(final Block soil, final Instant now) {
        return plantingProblem(soil, now, window -> true);
    }

    public String plantingProblem(final Block soil, final Instant now, final Predicate<SeasonWindow> available) {
        final World.Environment environment = soil.getWorld().getEnvironment();
        if (environment == World.Environment.NETHER || environment == World.Environment.THE_END) {
            return "This plant grows in the Overworld.";
        }
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) return "Waiting for the authoritative farming season.";
        final Climate climate = Climate.of(soil);
        if (available.test(season.season()) && allows(climate, season.season())) return null;
        return "Local growing season: " + describe(climate, available) + ".";
    }
}
