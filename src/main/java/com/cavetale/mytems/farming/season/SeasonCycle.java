package com.cavetale.mytems.farming.season;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

public final class SeasonCycle {
    public record Window(SeasonWindow season, Instant startsAt, Instant endsAt) { }

    private final Map<SeasonWindow, Instant> lastEnded = new EnumMap<>(SeasonWindow.class);
    private Window current;

    public SeasonCycle(final Instant now) {
        start(SeasonWindow.EARLY_SPRING, now.truncatedTo(ChronoUnit.MILLIS));
    }

    public Window current(final Instant now) {
        while (!now.isBefore(current.endsAt())) {
            start(current.season().next(), current.endsAt());
        }
        return current;
    }

    public Window set(final SeasonWindow window, final Instant now) {
        current(now);
        start(window, now.truncatedTo(ChronoUnit.MILLIS));
        return current;
    }

    /** Check whether a matching window elapsed while a plant was not being ticked. */
    public boolean endedAfter(final Instant since, final Instant now, final Predicate<SeasonWindow> matches) {
        current(now);
        return lastEnded.entrySet().stream().anyMatch(entry -> entry.getValue().isAfter(since) && matches.test(entry.getKey()));
    }

    private void start(final SeasonWindow window, final Instant now) {
        if (current != null && now.isAfter(current.startsAt())) lastEnded.put(current.season(), now);
        final int days = ThreadLocalRandom.current().nextInt(5, 8);
        current = new Window(window, now, now.plus(days, ChronoUnit.DAYS));
    }
}
