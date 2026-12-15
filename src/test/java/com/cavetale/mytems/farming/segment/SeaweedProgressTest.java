package com.cavetale.mytems.farming.segment;

import com.cavetale.mytems.farming.FarmingTestData;
import com.cavetale.mytems.farming.season.SeasonCycle;
import java.time.Instant;
import org.junit.Test;
import static com.cavetale.mytems.farming.Climate.*;
import static com.cavetale.mytems.farming.FarmingKeys.*;
import static com.cavetale.mytems.farming.season.SeasonWindow.*;
import static com.cavetale.mytems.farming.segment.SeaweedRules.*;
import static org.junit.Assert.*;

public final class SeaweedProgressTest {
    @Test
    public void noriTrimsDoNotRestartEstablishment() {
        final SeaweedProgress progress = new SeaweedProgress(NORI, FarmingTestData.tag());
        for (int day = 1; day <= 182; day += 1) {
            final boolean due = day >= 50 && (day - 50) % 12 == 0;
            assertEquals(due, progress.advanceDay());
            if (due || day == 55) progress.trimmed(1, Instant.EPOCH.plusSeconds(day * 1200L));
        }
        assertEquals(12, progress.produced());
        for (int day = 0; day < 50; day += 1) assertFalse(progress.advanceDay());
        progress.resetSeason();
        assertEquals(0, progress.produced());
        assertEquals(50, progress.daysNeeded());
    }

    @Test
    public void wakameProducesOneColumn() {
        final SeaweedProgress progress = new SeaweedProgress(WAKAME, FarmingTestData.tag());
        for (int day = 1; day <= 140; day += 1) {
            assertEquals(day <= 120 && day % 20 == 0, progress.advanceDay());
        }
        assertEquals(WAKAME.height() - 1, progress.produced());
    }

    @Test
    public void winterCropsExtendIntoFavoriteClimates() {
        assertTrue(NORI.growingSeason().allows(HOT, HIGH_WINTER));
        assertFalse(NORI.growingSeason().allows(HOT, EARLY_FALL));
        assertTrue(NORI.growingSeason().allows(TEMPERATE, EARLY_FALL));
        assertTrue(NORI.growingSeason().allows(TEMPERATE, HIGH_SPRING));
        assertFalse(WAKAME.growingSeason().allows(TEMPERATE, LATE_SPRING));
        assertTrue(WAKAME.growingSeason().allows(COOL, LATE_SPRING));
        assertTrue(WAKAME.growingSeason().allows(COOL, HIGH_FALL));
        assertFalse(WAKAME.growingSeason().allows(COOL, EARLY_SUMMER));
    }

    @Test
    public void missedSummerClearsPartialGrowth() {
        final SeaweedProgress progress = new SeaweedProgress(NORI, FarmingTestData.tag());
        final Instant now = Instant.parse("2026-01-01T12:00:00Z");
        final SeasonCycle cycle = new SeasonCycle(now);
        LAST_SEASON_CHECK.setInstant(progress.tag(), cycle.set(HIGH_WINTER, now).startsAt());
        GROWTH_START.setInstant(progress.tag(), now);
        for (int day = 0; day < 55; day += 1) progress.advanceDay();
        cycle.set(EARLY_SPRING, now.plusSeconds(1));
        assertFalse(progress.skippedOffSeason(cycle, TEMPERATE, now.plusSeconds(1)));
        cycle.set(HIGH_SUMMER, now.plusSeconds(2));
        cycle.set(HIGH_FALL, now.plusSeconds(3));
        assertTrue(progress.skippedOffSeason(cycle, TEMPERATE, now.plusSeconds(3)));
        progress.resetSeason();
        assertFalse(GROWTH_START.has(progress.tag()));
        assertFalse(AGE.has(progress.tag()));
        assertEquals(0, progress.produced());
        assertFalse(progress.skippedOffSeason(cycle, TEMPERATE, now.plusSeconds(3)));
    }
}
