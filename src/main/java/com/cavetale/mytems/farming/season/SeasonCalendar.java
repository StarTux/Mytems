package com.cavetale.mytems.farming.season;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One farming year, with midnight aligned to the network restart. */
public record SeasonCalendar(String month, String zone, List<Integer> days) {
    public static final ZoneOffset ZONE = ZoneOffset.ofHours(-11);

    public SeasonCalendar {
        if (!ZONE.getId().equals(zone)) throw new IllegalArgumentException("Unexpected farming time zone " + zone);
        days = List.copyOf(days);
        if (days.size() != SeasonWindow.values().length
            || days.stream().anyMatch(d -> d != 2 && d != 3)
            || days.stream().mapToInt(Integer::intValue).sum() != YearMonth.parse(month).lengthOfMonth()) {
            throw new IllegalArgumentException("Invalid farming calendar for " + month);
        }
    }

    static SeasonCalendar generate(final YearMonth month) {
        final int count = SeasonWindow.values().length;
        final int longer = month.lengthOfMonth() - 2 * count;
        final List<Integer> days = new ArrayList<>(count);
        for (int i = 0; i < count; i += 1) days.add(i < longer ? 3 : 2);
        Collections.shuffle(days);
        return new SeasonCalendar(month.toString(), ZONE.getId(), days);
    }

    SeasonCalendar next() {
        return generate(YearMonth.parse(month).plusMonths(1));
    }

    public LocalDate start(final SeasonWindow window) {
        final int offset = days.subList(0, window.ordinal()).stream().mapToInt(Integer::intValue).sum();
        return YearMonth.parse(month).atDay(1 + offset);
    }

    public LocalDate end(final SeasonWindow window) {
        return start(window).plusDays(days.get(window.ordinal()) - 1);
    }

    SeasonCycle.Window at(final Instant instant) {
        final LocalDate date = instant.atZone(ZONE).toLocalDate();
        if (!YearMonth.from(date).equals(YearMonth.parse(month))) throw new IllegalArgumentException("Date outside farming year");
        LocalDate first = date.withDayOfMonth(1);
        for (final SeasonWindow window : SeasonWindow.values()) {
            final LocalDate next = first.plusDays(days.get(window.ordinal()));
            if (date.isBefore(next)) {
                return new SeasonCycle.Window(window, first.atStartOfDay(ZONE).toInstant(), next.atStartOfDay(ZONE).toInstant());
            }
            first = next;
        }
        throw new IllegalStateException("Incomplete farming calendar");
    }
}
