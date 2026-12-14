package com.cavetale.mytems.farming.season;

import com.cavetale.core.util.Json;
import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class SeasonSyncTest {
    @Test
    public void savedSnapshotPreservesWindowAndTransitionHistory() {
        final Instant start = Instant.parse("2026-01-01T11:00:00Z");
        final SeasonCycle host = new SeasonCycle(start);
        host.set(SeasonWindow.LATE_WINTER, start.plusSeconds(5L));
        final Instant spring = start.plusSeconds(10L);
        final SeasonCycle.Window expected = host.set(SeasonWindow.EARLY_SPRING, spring);
        final String json = Json.serialize(host.snapshot());
        final SeasonCycle.Snapshot saved = Json.GSON.fromJson(json, SeasonCycle.Snapshot.class);
        final SeasonCycle restarted = new SeasonCycle(true, saved);

        assertEquals(host.snapshot(), saved);
        assertEquals(expected, restarted.current(spring));
        assertTrue(restarted.endedAfter(start, spring, window -> window == SeasonWindow.LATE_WINTER));
        assertEquals(SeasonWindow.HIGH_SPRING, restarted.current(expected.endsAt()).season());
        assertTrue(restarted.snapshot().revision() > saved.revision());
    }

    @Test
    public void followerUsesThePublishedDeadlineAndNeverRollsItsOwnWindow() {
        final Instant start = Instant.parse("2026-01-01T11:00:00Z");
        final SeasonCycle host = new SeasonCycle(start);
        final SeasonCycle follower = new SeasonCycle(false, null);
        assertNull(follower.current(start));
        follower.install(host.snapshot());
        final Instant end = host.current(start).endsAt();

        assertEquals(host.current(start), follower.current(end.minusMillis(1L)));
        assertNull(follower.current(end));
        final SeasonCycle.Window next = host.current(end);
        follower.install(host.snapshot());
        assertEquals(next, follower.current(end));
    }
}
