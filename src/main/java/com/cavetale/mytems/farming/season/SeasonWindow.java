package com.cavetale.mytems.farming.season;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import static com.cavetale.core.util.CamelCase.toCamelCase;


@Getter
@RequiredArgsConstructor
public enum SeasonWindow {
    EARLY_SPRING(Season.SPRING),
    HIGH_SPRING(Season.SPRING),
    LATE_SPRING(Season.SPRING),
    EARLY_SUMMER(Season.SUMMER),
    HIGH_SUMMER(Season.SUMMER),
    LATE_SUMMER(Season.SUMMER),
    EARLY_FALL(Season.FALL),
    HIGH_FALL(Season.FALL),
    LATE_FALL(Season.FALL),
    EARLY_WINTER(Season.WINTER),
    HIGH_WINTER(Season.WINTER),
    LATE_WINTER(Season.WINTER),
    ;

    // Three consecutive phases per season, in the order of the cycle.
    private static final SeasonWindow[] WINDOWS = values();
    private final Season season;
    private final String displayName = toCamelCase(" ", this);

    /** Inclusive interval which may cross the year boundary. */
    public boolean isBetween(final SeasonWindow first, final SeasonWindow last) {
        return first.ordinal() <= last.ordinal()
            ? ordinal() >= first.ordinal() && ordinal() <= last.ordinal()
            : ordinal() >= first.ordinal() || ordinal() <= last.ordinal();
    }

    public SeasonWindow next() {
        return WINDOWS[(ordinal() + 1) % WINDOWS.length];
    }

    public SeasonWindow previous() {
        return WINDOWS[(ordinal() + WINDOWS.length - 1) % WINDOWS.length];
    }
}
