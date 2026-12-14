package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthClock;
import java.time.Duration;
import java.time.Instant;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Marker;
import org.bukkit.persistence.PersistentDataContainer;

public final class FarmlandWater {
    private FarmlandWater() { }

    public static boolean isRaining(final Block soil, final ItemDisplay display) {
        if (!soil.getWorld().hasStorm()) return false;
        final Block above = soil.getRelative(0, 1, 0);
        if (display != null && display.isValid() && display.getLocation().getBlock().equals(above)) {
            return display.isInRain();
        }
        // Seeds have no renderer. This marker is never added to the world.
        final Location center = above.getLocation().add(0.5, 0.5, 0.5);
        return soil.getWorld().createEntity(center, Marker.class).isInRain();
    }

    public static Duration drinkInterval(final int wateringDays) {
        return GrowthClock.DAY.multipliedBy(wateringDays);
    }

    public static boolean coversDay(final PersistentDataContainer tag, final int wateringDays) {
        final Instant end = FarmingKeys.GROWTH_START.getInstant(tag).plus(GrowthClock.DAY);
        final Instant expires = FarmingKeys.LAST_DRINK.getInstant(tag).plus(drinkInterval(wateringDays));
        return FarmingKeys.HYDRATED.getBoolean(tag) && !end.isAfter(expires);
    }

    /** During catch-up only one drink already stored in the soil can extend the backlog. */
    public static boolean drink(final Block block, final Farmland farmland, final PersistentDataContainer tag,
                                final Instant through, final Instant now, final int wateringDays, final boolean raining) {
        final boolean catchingUp = !through.plus(GrowthClock.DAY).isAfter(now);
        final boolean rainedOn = raining && !catchingUp;
        final boolean depleted = FarmingKeys.NO_WATER_RESERVE.getBoolean(tag);
        if (!catchingUp && depleted) FarmingKeys.NO_WATER_RESERVE.remove(tag);
        final Instant due = FarmingKeys.LAST_DRINK.getInstant(tag).plus(drinkInterval(wateringDays));
        final int moisture = farmland.getMoisture();
        final int maximum = farmland.getMaximumMoisture();
        if (rainedOn && moisture < maximum) {
            farmland.setMoisture(maximum);
            block.setBlockData(farmland, false);
        }
        if (through.isBefore(due)) {
            // Water added after we observed dry soil can only fund future growth.
            if (catchingUp && !depleted && moisture < maximum) {
                FarmingKeys.NO_WATER_RESERVE.setBoolean(tag, true);
                return true;
            }
            return !catchingUp && depleted;
        }
        final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag);
        if (farmland.getMoisture() < maximum || (catchingUp && depleted)) {
            if (depleted) FarmingKeys.NO_WATER_RESERVE.remove(tag);
            if (!hydrated) return depleted;
            FarmingKeys.HYDRATED.setBoolean(tag, false);
            return true;
        }
        FarmingKeys.HYDRATED.setBoolean(tag, true);
        if (catchingUp) FarmingKeys.NO_WATER_RESERVE.setBoolean(tag, true);
        FarmingKeys.LAST_DRINK.setInstant(tag, through);
        if (!rainedOn) {
            farmland.setMoisture(0);
            block.setBlockData(farmland, false);
        }
        return true;
    }
}
