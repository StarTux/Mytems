package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.crop.PlantWater;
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
        final BlockData sand = (BlockData) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {BlockData.class},
            (proxy, method, args) -> { throw new AssertionError(method); });
        final Instant due = START.plus(GrowthClock.DAY.multipliedBy(14));
        final Instant now = due.plus(GrowthClock.DAY.multipliedBy(14));
        WATERED.setBoolean(tag, true);
        assertTrue(PlantWater.drink(null, sand, tag, START, START, 14, false));
        assertTrue(HYDRATED.getBoolean(tag));
        assertFalse(PlantWater.hasWater(sand, tag));
        assertTrue(PlantWater.drink(null, sand, tag, START, START, 14, true));
        assertTrue(PlantWater.hasWater(sand, tag));
        assertTrue(PlantWater.drink(null, sand, tag, due, now, 14, true));
        assertFalse(PlantWater.hasWater(sand, tag));
        assertEquals(due, LAST_DRINK.getInstant(tag));
        assertTrue(PlantWater.drink(null, sand, tag, now, now, 14, false));
        assertFalse(HYDRATED.getBoolean(tag));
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
        assertTrue(PlantWater.drink(soil, field, tag, now, now, wateringDays, true));
        assertEquals(now, LAST_DRINK.getInstant(tag));
    }
}
