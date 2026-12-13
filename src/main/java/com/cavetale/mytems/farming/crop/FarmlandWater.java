package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.FarmingKeys;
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

    public static boolean drink(final Block block, final Farmland farmland, final PersistentDataContainer tag,
                                  final Instant now, final WateringNeed need, final boolean rainedOn) {
        final Instant due = FarmingKeys.LAST_DRINK.getInstant(tag).plus(need.getDrinkInterval());
        final int moisture = farmland.getMoisture();
        final int maximum = farmland.getMaximumMoisture();
        if (rainedOn && moisture < maximum) {
            farmland.setMoisture(maximum);
            block.setBlockData(farmland, false);
        }
        if (now.isBefore(due)) return false;
        final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag);
        if (farmland.getMoisture() < maximum) {
            if (!hydrated) return false;
            FarmingKeys.HYDRATED.setBoolean(tag, false);
            return true;
        }
        FarmingKeys.HYDRATED.setBoolean(tag, true);
        FarmingKeys.LAST_DRINK.setInstant(tag, now);
        if (!rainedOn) {
            farmland.setMoisture(0);
            block.setBlockData(farmland, false);
        }
        return true;
    }
}
