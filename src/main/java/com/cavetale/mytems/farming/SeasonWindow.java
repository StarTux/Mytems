package com.cavetale.mytems.farming;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import static com.cavetale.core.util.CamelCase.toCamelCase;
import static com.cavetale.mytems.farming.Season.*;

@Getter
@RequiredArgsConstructor
public enum SeasonWindow {
    EARLY_SPRING(SPRING),
    HIGH_SPRING(SPRING),
    LATE_SPRING(SPRING),
    EARLY_SUMMER(SUMMER),
    HIGH_SUMMER(SUMMER),
    LATE_SUMMER(SUMMER),
    EARLY_FALL(FALL),
    HIGH_FALL(FALL),
    LATE_FALL(FALL),
    EARLY_WINTER(WINTER),
    HIGH_WINTER(WINTER),
    LATE_WINTER(WINTER),
    ;

    // Three consecutive phases per season, in the order of the calendar.
    private static final SeasonWindow[] WINDOWS = values();
    private final Season season;
    private final String displayName = toCamelCase(" ", this);

    public static Set<SeasonWindow> active(final Instant now) {
        final Season season = Season.getCurrentSeason(now);
        final int phase = phase(now);
        final SeasonWindow window = window(season, phase);
        if (phase == 0) {
            return EnumSet.of(window, window(season.previous(), 2));
        }
        return EnumSet.of(window);
    }

    static boolean matches(final Set<SeasonWindow> windows, final Instant now) {
        final Season season = Season.getCurrentSeason(now);
        final int phase = phase(now);
        return windows.contains(window(season, phase)) || (phase == 0 && windows.contains(window(season.previous(), 2)));
    }

    private static int phase(final Instant now) {
        final int day = Season.dayOfSeason(now);
        return day < 2 ? 0 : day < 5 ? 1 : 2;
    }

    private static SeasonWindow window(final Season season, final int phase) {
        return WINDOWS[season.ordinal() * 3 + phase];
    }

    static Set<SeasonWindow> forSeasons(final Season... seasons) {
        final Set<Season> selected = Set.of(seasons);
        final EnumSet<SeasonWindow> windows = EnumSet.noneOf(SeasonWindow.class);
        for (SeasonWindow window : WINDOWS) {
            if (selected.contains(window.season)) windows.add(window);
        }
        return windows;
    }

    /** Give already planted crops time to finish into the following season. */
    static Set<SeasonWindow> growthWindows(final Season... seasons) {
        final Set<SeasonWindow> windows = forSeasons(seasons);
        for (Season season : seasons) {
            windows.add(window(season.next(), 0));
            windows.add(window(season.next(), 1));
        }
        return windows;
    }
}
