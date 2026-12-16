package com.cavetale.mytems.farming.season;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import java.time.Instant;
import java.util.function.Predicate;
import org.bukkit.World;
import org.bukkit.block.Block;

/** Inclusive, wrapping interval shared by planting and growth. */
public record GrowingSeason(SeasonWindow start, SeasonWindow end, Climate favoriteClimate) {
    public boolean allows(final Climate climate, final SeasonWindow window) {
        if (climate == favoriteClimate && (window == start.previous() || window == end.next())) return true;
        return start.ordinal() <= end.ordinal()
            ? window.ordinal() >= start.ordinal() && window.ordinal() <= end.ordinal()
            : window.ordinal() >= start.ordinal() || window.ordinal() <= end.ordinal();
    }

    public String describe() {
        return describe(start, end);
    }

    public String describe(final Climate climate) {
        return describe(climate, window -> true);
    }

    /** A climate bonus cannot extend into a mandatory dormancy window. */
    public String describe(final Climate climate, final Predicate<SeasonWindow> available) {
        if (climate != favoriteClimate || end.next() == start) return describe();
        final SeasonWindow first = available.test(start.previous()) ? start.previous() : start;
        final SeasonWindow last = available.test(end.next()) ? end.next() : end;
        if (first == last && first != start) return "Year-round";
        return describe(first, last);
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
