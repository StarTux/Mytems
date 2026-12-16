package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthClock;
import com.cavetale.mytems.farming.season.SeasonCycle;
import java.time.Duration;
import java.time.Instant;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Marker;
import org.bukkit.persistence.PersistentDataContainer;

public final class PlantWater {
    /** CHANGED needs saving but leaves the growth day alone. Only DRANK can restart it. */
    public enum DrinkResult {
        UNCHANGED,
        CHANGED,
        DRANK;

        static DrinkResult of(final boolean changed) {
            return changed ? CHANGED : UNCHANGED;
        }
    }

    private PlantWater() { }

    /** The watering can handles native farmland separately. */
    public static boolean waterCrop(final Block soil) {
        final PlacedBlock root = PlacedBlock.at(soil);
        if (root == null || !(root.type().behavior() instanceof CropBlock crop)
            || !(crop.getRules() instanceof SeasonalCropRules rules) || !rules.needsWater()
            || !rules.accepts(soil.getType()) || !soil.equals(root.root())) return false;
        final PersistentDataContainer tag = root.getTag();
        if (FarmingKeys.LOCKED.getBoolean(tag) || FarmingKeys.WATERED.getBoolean(tag)) return false;
        final SeasonCycle.Window window = Farming.seasons().current(Instant.now());
        if (window == null) return false;
        final CropProgress progress = new CropProgress(rules, tag);
        if (progress.wateringDays(progress.phase(Climate.of(soil), window.season())) == 0) return false;
        FarmingKeys.WATERED.setBoolean(tag, true);
        root.save();
        return true;
    }

    public static boolean hasWater(final BlockData data, final PersistentDataContainer tag) {
        return data instanceof Farmland farmland
            ? farmland.getMoisture() == farmland.getMaximumMoisture()
            : FarmingKeys.WATERED.getBoolean(tag);
    }

    public static String describe(final BlockData data, final PersistentDataContainer tag, final int wateringDays, final Instant now) {
        if (wateringDays == 0) return "No water required";
        final boolean stored = hasWater(data, tag);
        if (!hydration(tag, wateringDays, now).isZero()) return stored ? "Hydrated · Water in reserve" : "Hydrated · Soil dry";
        return stored ? "Water available" : "Needs water";
    }

    /** Time left on the current drink. */
    private static Duration hydration(final PersistentDataContainer tag, final int wateringDays, final Instant now) {
        if (!FarmingKeys.HYDRATED.getBoolean(tag)) return Duration.ZERO;
        final Instant expires = FarmingKeys.LAST_DRINK.getInstant(tag).plus(drinkInterval(wateringDays));
        return now.isBefore(expires) ? Duration.between(now, expires) : Duration.ZERO;
    }

    /** Time until the plant goes thirsty, including the drink stored in the soil. Zero means it needs water now. */
    public static Duration timeUntilDry(final BlockData data, final PersistentDataContainer tag, final int wateringDays, final Instant now) {
        final Duration hydration = hydration(tag, wateringDays, now);
        return hasWater(data, tag) ? hydration.plus(drinkInterval(wateringDays)) : hydration;
    }

    private static void setWater(final Block block, final BlockData data, final PersistentDataContainer tag, final boolean wet) {
        if (data instanceof Farmland farmland) {
            farmland.setMoisture(wet ? farmland.getMaximumMoisture() : 0);
            block.setBlockData(farmland, false);
        } else if (wet) {
            FarmingKeys.WATERED.setBoolean(tag, true);
        } else {
            FarmingKeys.WATERED.remove(tag);
        }
    }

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
    public static DrinkResult drink(final Block block, final BlockData data, final PersistentDataContainer tag,
                                    final Instant through, final Instant now, final int wateringDays, final boolean raining) {
        final boolean catchingUp = !through.plus(GrowthClock.DAY).isAfter(now);
        final boolean rainedOn = raining && !catchingUp;
        final boolean depleted = FarmingKeys.NO_WATER_RESERVE.getBoolean(tag);
        if (!catchingUp && depleted) FarmingKeys.NO_WATER_RESERVE.remove(tag);
        final Instant due = FarmingKeys.LAST_DRINK.getInstant(tag).plus(drinkInterval(wateringDays));
        final boolean refill = rainedOn && !hasWater(data, tag);
        if (refill) setWater(block, data, tag, true);
        if (through.isBefore(due)) {
            // Water added after we observed dry soil can only fund future growth.
            if (catchingUp && !depleted && !hasWater(data, tag)) {
                FarmingKeys.NO_WATER_RESERVE.setBoolean(tag, true);
                return DrinkResult.CHANGED;
            }
            return DrinkResult.of(refill || (!catchingUp && depleted));
        }
        final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag);
        if (!hasWater(data, tag) || (catchingUp && depleted)) {
            if (depleted) FarmingKeys.NO_WATER_RESERVE.remove(tag);
            if (!hydrated) return DrinkResult.of(depleted);
            FarmingKeys.HYDRATED.setBoolean(tag, false);
            return DrinkResult.CHANGED;
        }
        FarmingKeys.HYDRATED.setBoolean(tag, true);
        if (catchingUp) FarmingKeys.NO_WATER_RESERVE.setBoolean(tag, true);
        FarmingKeys.LAST_DRINK.setInstant(tag, through);
        if (!rainedOn) setWater(block, data, tag, false);
        return DrinkResult.DRANK;
    }
}
