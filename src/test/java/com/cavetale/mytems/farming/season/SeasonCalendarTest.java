package com.cavetale.mytems.farming.season;

import com.cavetale.core.util.Json;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class SeasonCalendarTest {
    private static final ZoneId ZONE = ZoneId.of("Pacific/Pago_Pago");

    @Test
    public void everyDateBelongsToExactlyOneWindow() {
        for (int i = 0; i < 24; i += 1) {
            final YearMonth month = YearMonth.of(2027, 1).plusMonths(i);
            final SeasonCalendar calendar = SeasonCalendar.generate(month);
            LocalDate date = month.atDay(1);
            for (final SeasonWindow window : SeasonWindow.values()) {
                assertEquals(date, calendar.start(window));
                final SeasonCycle.Window active = calendar.at(date.atStartOfDay(ZONE).toInstant());
                assertEquals(window, active.season());
                assertEquals(date.atStartOfDay(ZONE).toInstant(), active.startsAt());
                final int days = calendar.days().get(window.ordinal());
                assertTrue(days == 2 || days == 3);
                date = date.plusDays(days);
                assertEquals(date.minusDays(1), calendar.end(window));
                assertEquals(date.atStartOfDay(ZONE).toInstant(), active.endsAt());
                assertEquals(active, calendar.at(active.endsAt().minusMillis(1)));
            }
            assertEquals(month.plusMonths(1).atDay(1), date);
        }
    }

    @Test
    public void midMonthStartAndRolloverHonorThePublishedCalendar() {
        final Instant now = Instant.parse("2026-12-14T12:00:00Z");
        final SeasonCycle host = new SeasonCycle(now);
        final SeasonCalendar december = host.calendar(false);
        final SeasonCalendar january = host.calendar(true);
        assertEquals(december.at(now), host.current(now));
        assertTrue(host.endedAfter(now.minusSeconds(14 * 86400), now, w -> w == SeasonWindow.EARLY_SPRING));
        final Instant boundary = Instant.parse("2027-01-01T11:00:00Z");
        assertEquals(SeasonWindow.LATE_WINTER, host.current(boundary.minusMillis(1)).season());
        host.set(SeasonWindow.HIGH_SUMMER, boundary.minusMillis(1));
        assertEquals(january.at(boundary), host.current(boundary));
        assertEquals(january, host.calendar(false));
        assertEquals("2027-02", host.calendar(true).month());
    }

    @Test
    public void startupUsesRestartMidnightEvenAfterUtcMonthChange() {
        final Instant restart = Instant.parse("2028-03-01T11:00:00Z");
        final Instant before = restart.minusMillis(1);
        final SeasonCycle host = new SeasonCycle(before);
        assertEquals("2028-02", host.calendar(false).month());
        assertEquals(SeasonWindow.LATE_WINTER, host.current(before).season());
        assertEquals(SeasonWindow.EARLY_SPRING, host.current(restart).season());
        assertEquals(host.current(restart).startsAt(), new SeasonCycle(restart).current(restart).startsAt());
    }

    @Test
    public void testOverridesLeaveDatesIntact() {
        final Instant now = Instant.parse("2026-04-15T12:00:00Z");
        final SeasonCycle host = new SeasonCycle(now);
        final SeasonCycle.Window planned = host.current(now);
        final SeasonCalendar dates = host.calendar(false);
        assertEquals(planned.endsAt(), host.set(SeasonWindow.HIGH_WINTER, now).endsAt());
        assertEquals(planned.season(), host.set(null, now.plusSeconds(10)).season());
        host.set(SeasonWindow.LATE_FALL, now.plusSeconds(20));
        final SeasonCycle restarted = new SeasonCycle(true, host.snapshot());
        assertEquals(SeasonWindow.LATE_FALL, restarted.current(now.plusSeconds(30)).season());
        assertEquals(planned.season().next(), restarted.current(planned.endsAt()).season());
        assertEquals(dates, restarted.calendar(false));
    }

    @Test
    public void onlyValidCalendarsCanBeRestored() throws IOException {
        final Logger logger = Logger.getAnonymousLogger();
        logger.setLevel(Level.OFF);
        final Instant now = Instant.parse("2026-12-14T12:00:00Z");
        final SeasonCycle host = new SeasonCycle(now);
        final Path file = Files.createTempFile("season-test-", ".json");
        try {
            for (final String invalid : new String[] {"", "{broken", "null", "{\"revision\":1,\"season\":\"EARLY_SPRING\"}",
                                                       Json.serialize(host.snapshot()).replace("-11:00", "+01:00"),
                                                       Json.serialize(host.snapshot()).replace("2027-01", "2027-02")}) {
                Files.writeString(file, invalid);
                assertNull(SeasonSync.readCalendar(file, now, logger));
            }
            Files.writeString(file, Json.prettyPrint(host.snapshot()));
            assertEquals(host.snapshot(), SeasonSync.readCalendar(file, now, logger));
        } finally {
            Files.deleteIfExists(file);
        }
        assertNull(SeasonSync.readCalendar(file, now, logger));
    }
}
