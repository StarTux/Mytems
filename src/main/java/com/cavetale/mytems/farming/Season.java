package com.cavetale.mytems.farming;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import lombok.Getter;
import static com.cavetale.core.util.CamelCase.toCamelCase;

@Getter
public enum Season {
    SPRING,
    SUMMER,
    FALL,
    WINTER,
    ;

    private static final ZoneOffset ZONE = ZoneOffset.ofHours(-11);
    private static final LocalDate FIRST_WEEK = LocalDate.of(2024, 12, 30);
    private static final Season[] CYCLE = values();
    private final String displayName = toCamelCase(" ", this);

    public static Season getCurrentSeason(final Instant now) {
        final LocalDate date = LocalDate.ofInstant(now, ZONE);
        final long weeks = Math.floorDiv(ChronoUnit.DAYS.between(FIRST_WEEK, date), 7L);
        return CYCLE[Math.floorMod(weeks, CYCLE.length)];
    }

    public static Instant getNextWeekStart(final Instant now) {
        final LocalDate date = LocalDate.ofInstant(now, ZONE);
        final long weeks = Math.floorDiv(ChronoUnit.DAYS.between(FIRST_WEEK, date), 7L);
        return FIRST_WEEK.plusWeeks(weeks + 1L).atStartOfDay().toInstant(ZONE);
    }

    /**
     * Check the season changes since a crop was last active, including
     * seasons that passed with its chunk unloaded.
     */
    static boolean stayedInSeason(final Instant nextSeasonCheck, final Instant now, final Set<Season> seasons) {
        Instant boundary = nextSeasonCheck;
        // After one complete cycle we have checked every season.
        for (int i = 0; i < CYCLE.length && !boundary.isAfter(now); i += 1) {
            if (!seasons.contains(getCurrentSeason(boundary))) return false;
            boundary = boundary.plus(7L, ChronoUnit.DAYS);
        }
        return true;
    }
}
