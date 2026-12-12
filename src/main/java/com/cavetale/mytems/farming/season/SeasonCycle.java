package com.cavetale.mytems.farming.season;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

public final class SeasonCycle {
    public record Window(SeasonWindow season, Instant startsAt, Instant endsAt) { }

    record Snapshot(long revision, SeasonWindow season, long startsAt, long endsAt, Map<SeasonWindow, Long> lastEnded) {
        Snapshot {
            if (revision <= 0 || season == null || startsAt >= endsAt) throw new IllegalArgumentException("Invalid season snapshot");
            lastEnded = Map.copyOf(lastEnded);
        }
    }

    private final boolean automatic;
    private Snapshot snapshot;
    private Window current;

    public SeasonCycle(final Instant now) {
        this(true, null);
        start(SeasonWindow.EARLY_SPRING, now.truncatedTo(ChronoUnit.MILLIS));
    }

    SeasonCycle(final boolean automatic, final Snapshot snapshot) {
        this.automatic = automatic;
        if (snapshot != null) install(snapshot);
    }

    Snapshot snapshot() {
        return snapshot;
    }

    void install(final Snapshot value) {
        snapshot = value;
        current = new Window(value.season(), Instant.ofEpochMilli(value.startsAt()), Instant.ofEpochMilli(value.endsAt()));
    }

    /** Return the active window, or null while a synchronized server awaits an update. */
    public Window current(final Instant now) {
        if (automatic) {
            while (!now.isBefore(current.endsAt())) {
                start(current.season().next(), current.endsAt());
            }
        }
        return current != null && now.isBefore(current.endsAt()) ? current : null;
    }

    public Window set(final SeasonWindow window, final Instant now) {
        if (!automatic) throw new IllegalStateException("Only the season authority can set the season");
        current(now);
        start(window, now.truncatedTo(ChronoUnit.MILLIS));
        return current;
    }

    /** Check whether a matching window elapsed while a plant was not being ticked. */
    public boolean endedAfter(final Instant since, final Instant now, final Predicate<SeasonWindow> matches) {
        current(now);
        return snapshot != null && snapshot.lastEnded().entrySet().stream()
            .anyMatch(entry -> entry.getValue() > since.toEpochMilli() && matches.test(entry.getKey()));
    }

    private void start(final SeasonWindow window, final Instant now) {
        final Map<SeasonWindow, Long> lastEnded = new EnumMap<>(SeasonWindow.class);
        if (snapshot != null) {
            lastEnded.putAll(snapshot.lastEnded());
            if (now.isAfter(current.startsAt())) lastEnded.put(current.season(), now.toEpochMilli());
        }
        final int days = ThreadLocalRandom.current().nextInt(5, 8);
        final long revision = snapshot == null ? Math.max(1L, now.toEpochMilli())
            : Math.max(snapshot.revision() + 1L, now.toEpochMilli());
        install(new Snapshot(revision, window, now.toEpochMilli(), now.plus(days, ChronoUnit.DAYS).toEpochMilli(), lastEnded));
    }
}
