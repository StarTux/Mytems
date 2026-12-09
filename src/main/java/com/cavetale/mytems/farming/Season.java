package com.cavetale.mytems.farming;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import static com.cavetale.core.util.CamelCase.toCamelCase;

@Getter
public enum Season {
    SPRING,
    SUMMER,
    FALL,
    WINTER,
    ;

    static final int DAYS_PER_SEASON = 7;
    static final int DAYS_PER_YEAR = DAYS_PER_SEASON * 4;
    private static final ZoneOffset ZONE = ZoneOffset.ofHours(-11);
    private static final LocalDate FIRST_WEEK = LocalDate.of(2024, 12, 30);
    private static final Season[] CYCLE = values();
    private final String displayName = toCamelCase(" ", this);

    public static Season getCurrentSeason(final Instant now) {
        final long weeks = Math.floorDiv(elapsedDays(now), DAYS_PER_SEASON);
        return CYCLE[Math.floorMod(weeks, CYCLE.length)];
    }

    Season previous() {
        return CYCLE[Math.floorMod(ordinal() - 1, CYCLE.length)];
    }

    Season next() {
        return CYCLE[(ordinal() + 1) % CYCLE.length];
    }

    static long year(final Instant now) {
        return Math.floorDiv(elapsedDays(now), DAYS_PER_YEAR);
    }

    static int dayOfSeason(final Instant now) {
        return Math.floorMod(elapsedDays(now), DAYS_PER_SEASON);
    }

    static Instant nextDayStart(final Instant now) {
        return LocalDate.ofInstant(now, ZONE).plusDays(1).atStartOfDay().toInstant(ZONE);
    }

    private static long elapsedDays(final Instant now) {
        return ChronoUnit.DAYS.between(FIRST_WEEK, LocalDate.ofInstant(now, ZONE));
    }
}
