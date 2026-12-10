package com.cavetale.mytems.farming;

import java.time.Instant;
import org.bukkit.HeightMap;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.persistence.PersistentDataContainer;

public final class FarmlandWater {
    private FarmlandWater() { }

    public static boolean drink(final Block block, final Farmland farmland, final PersistentDataContainer tag,
                         final Instant now, final WateringNeed need) {
        final Instant due = FarmingKeys.LAST_DRINK.getInstant(tag).plus(need.getDrinkInterval());
        final boolean rainedOn = block.getWorld().hasStorm()
            && block.getWorld().getHighestBlockYAt(block.getX(), block.getZ(), HeightMap.WORLD_SURFACE) <= block.getY();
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
