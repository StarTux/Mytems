package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.crop.PlantWater;
import com.cavetale.mytems.farming.crop.PlantWater.DrinkResult;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.Instant;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.Test;
import static com.cavetale.mytems.farming.FarmingKeys.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class GrowthClockTest {
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Duration NORMAL = Duration.ofMinutes(5);

    @Test
    public void onlySuccessfulOverdueStepsExpediteTheNextVisit() {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final Instant now = START.plusSeconds(2700);
        assertFalse(GrowthClock.due(tag, now));
        GROWTH_START.setInstant(tag, START);
        assertEquals(NORMAL, GrowthClock.cooldown(tag, START, now, NORMAL));
        GROWTH_START.setInstant(tag, GrowthClock.advance(tag, now));
        assertEquals(START.plusSeconds(1200), GROWTH_START.getInstant(tag));
        assertEquals(Duration.ZERO, GrowthClock.cooldown(tag, START, now, NORMAL));
        GROWTH_START.setInstant(tag, GrowthClock.advance(tag, now));
        assertEquals(START.plusSeconds(2400), GROWTH_START.getInstant(tag));
        assertEquals(NORMAL, GrowthClock.cooldown(tag, START.plusSeconds(1200), now, NORMAL));
        assertFalse(GrowthClock.due(tag, now));
        assertTrue(GrowthClock.due(tag, START.plusSeconds(3600)));
    }

    @Test
    public void backlogIsLimitedToOneRealDay() {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final Instant now = START.plus(Duration.ofDays(10));
        GROWTH_START.setInstant(tag, START);
        for (int i = 0; i < 72; i += 1) {
            assertTrue(GrowthClock.due(tag, now));
            GROWTH_START.setInstant(tag, GrowthClock.advance(tag, now));
        }
        assertEquals(now, GROWTH_START.getInstant(tag));
        assertFalse(GrowthClock.due(tag, now));
    }

    @Test
    public void catchUpSpendsOnlyStoredWaterEvenInRain() {
        for (final int wateringDays : new int[] {1, 2, 3, 4, 5, 7, 14}) {
            checkWater(wateringDays, false);
            checkWater(wateringDays, true);
        }
    }

    @Test
    public void sandHoldsOneDrinkAndRainCannotFundPastDays() {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final BlockData sand = sand();
        final Instant due = START.plus(GrowthClock.DAY.multipliedBy(14));
        final Instant now = due.plus(GrowthClock.DAY.multipliedBy(14));
        WATERED.setBoolean(tag, true);
        assertEquals(DrinkResult.DRANK, PlantWater.drink(null, sand, tag, START, START, 14, false));
        assertTrue(HYDRATED.getBoolean(tag));
        assertFalse(PlantWater.hasWater(sand, tag));
        assertEquals(DrinkResult.CHANGED, PlantWater.drink(null, sand, tag, START, START, 14, true));
        assertTrue(PlantWater.hasWater(sand, tag));
        assertEquals(DrinkResult.DRANK, PlantWater.drink(null, sand, tag, due, now, 14, true));
        assertFalse(PlantWater.hasWater(sand, tag));
        assertEquals(due, LAST_DRINK.getInstant(tag));
        assertEquals(DrinkResult.CHANGED, PlantWater.drink(null, sand, tag, now, now, 14, false));
        assertFalse(HYDRATED.getBoolean(tag));
    }

    /** Rain used to restart the growth day, costing one day per refill. */
    @Test
    public void rainRefillPreservesGrowthDays() {
        for (final int wateringDays : new int[] {1, 2, 3, 4, 5, 7, 14}) {
            assertEquals(wateringDays, daysGrown(wateringDays, false));
            assertEquals(2 * wateringDays, daysGrown(wateringDays, true));
        }
    }

    /** Follow the clock rules of CropTick once a minute. Rain falls for one visit, ten minutes after planting. */
    private static int daysGrown(final int wateringDays, final boolean rain) {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final BlockData sand = sand();
        WATERED.setBoolean(tag, true);
        int days = 0;
        for (int minute = 0; minute <= 60 * wateringDays; minute += 1) {
            final Instant now = START.plus(Duration.ofMinutes(minute));
            final boolean ready = GrowthClock.due(tag, now) && HYDRATED.getBoolean(tag);
            final boolean grew = ready && PlantWater.coversDay(tag, wateringDays);
            if (grew) {
                days += 1;
                GROWTH_START.setInstant(tag, GrowthClock.advance(tag, now));
            }
            final Instant through = grew ? GROWTH_START.getInstant(tag) : now;
            final DrinkResult drink = PlantWater.drink(null, sand, tag, through, now, wateringDays, rain && minute == 10);
            if (!HYDRATED.getBoolean(tag)) {
                GROWTH_START.remove(tag);
            } else if (!GROWTH_START.has(tag) || (!grew && (ready || drink == DrinkResult.DRANK))) {
                GROWTH_START.setInstant(tag, now);
            }
        }
        return days;
    }

    @Test
    public void inspectionShowsTheReserve() {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final BlockData sand = sand();
        assertEquals("No water required", PlantWater.describe(sand, tag, 0, START));
        assertEquals("Needs water", PlantWater.describe(sand, tag, 3, START));
        WATERED.setBoolean(tag, true);
        assertEquals("Water available", PlantWater.describe(sand, tag, 3, START));
        PlantWater.drink(null, sand, tag, START, START, 3, false);
        assertEquals("Hydrated · Soil dry", PlantWater.describe(sand, tag, 3, START));
        WATERED.setBoolean(tag, true);
        assertEquals("Hydrated · Water in reserve", PlantWater.describe(sand, tag, 3, START));
        assertEquals("Water available", PlantWater.describe(sand, tag, 3, START.plus(PlantWater.drinkInterval(3))));
    }

    @Test
    public void dryTimeIncludesTheReserve() {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final BlockData sand = sand();
        assertEquals(Duration.ZERO, PlantWater.timeUntilDry(sand, tag, 3, START));
        WATERED.setBoolean(tag, true);
        assertEquals(Duration.ofMinutes(60), PlantWater.timeUntilDry(sand, tag, 3, START));
        PlantWater.drink(null, sand, tag, START, START, 3, false);
        final Instant later = START.plus(Duration.ofMinutes(45));
        assertEquals(Duration.ofMinutes(15), PlantWater.timeUntilDry(sand, tag, 3, later));
        WATERED.setBoolean(tag, true);
        assertEquals(Duration.ofMinutes(75), PlantWater.timeUntilDry(sand, tag, 3, later));
        WATERED.remove(tag);
        assertEquals(Duration.ZERO, PlantWater.timeUntilDry(sand, tag, 3, START.plus(Duration.ofHours(2))));
    }

    private static BlockData sand() {
        return (BlockData) Proxy.newProxyInstance(GrowthClockTest.class.getClassLoader(), new Class<?>[] {BlockData.class},
            (proxy, method, args) -> { throw new AssertionError(method); });
    }

    private void checkWater(final int wateringDays, final boolean reserve) {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final Instant now = START.plus(Duration.ofDays(3));
        GROWTH_START.setInstant(tag, START);
        LAST_DRINK.setInstant(tag, START);
        HYDRATED.setBoolean(tag, true);
        final int[] moisture = {reserve ? 7 : 0};
        final Farmland field = (Farmland) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Farmland.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "getMoisture" -> moisture[0];
                case "getMaximumMoisture" -> 7;
                case "setMoisture" -> moisture[0] = (int) args[0];
                default -> throw new AssertionError(method);
            });
        final Block soil = (Block) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Block.class},
            (proxy, method, args) -> {
                assertEquals("setBlockData", method.getName());
                return null;
            });
        final int days = wateringDays * (reserve ? 2 : 1);
        for (int i = 0; i < days; i += 1) {
            assertTrue(PlantWater.coversDay(tag, wateringDays));
            final Instant through = GrowthClock.advance(tag, now);
            GROWTH_START.setInstant(tag, through);
            PlantWater.drink(soil, field, tag, through, now, wateringDays, true);
            if (!reserve && i == 0) moisture[0] = 7;
            if (reserve && i + 1 == wateringDays) {
                assertEquals(0, moisture[0]);
                // Water supplied after the reserve was used cannot buy more historical days.
                moisture[0] = 7;
            }
        }
        assertFalse(HYDRATED.getBoolean(tag));
        assertFalse(PlantWater.coversDay(tag, wateringDays));
        assertEquals(DrinkResult.DRANK, PlantWater.drink(soil, field, tag, now, now, wateringDays, true));
        assertEquals(now, LAST_DRINK.getInstant(tag));
    }
}
