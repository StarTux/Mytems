package com.cavetale.mytems.farming;

import com.cavetale.worldmarker.block.BlockMarker;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.bukkit.HeightMap;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.persistence.PersistentDataContainer;

@RequiredArgsConstructor
final class FarmlandTick {
    static final Duration GROWTH_DAY = Duration.ofHours(1);
    private static final int MINIMUM_SKY_LIGHT = 8;

    private final FarmlandPlantBlock plant;
    private final Block block;
    private final Farmland farmland;
    private final Instant now;
    private final int oldStage;
    private int newStage;

    void run() {
        newStage = oldStage;
        BlockMarker.getTag(block, false, this::update);
        if (newStage != oldStage) {
            plant.replaceStage(block, oldStage, newStage);
        }
    }

    private boolean update(final PersistentDataContainer tag) {
        final FarmlandRules rules = plant.getRules();
        final Climate climate = Climate.of(block);
        if (!rules.canGrow(climate, now)) {
            if (FarmingKeys.HIBERNATING.getBoolean(tag)) return false;
            FarmingKeys.HIBERNATING.setBoolean(tag, true);
            FarmingKeys.GROWTH_START.remove(tag);
            if (!rules.perennial()) {
                resetGrowth(tag);
            }
            return true;
        }

        final boolean wasHibernating = FarmingKeys.HIBERNATING.getBoolean(tag);
        final boolean skippedOffSeason = plant.skippedOffSeason(tag, climate, now);
        final Instant nextGrowthCheck = Season.nextDayStart(now);
        final boolean newDay = !nextGrowthCheck.equals(FarmingKeys.NEXT_GROWTH_CHECK.getInstant(tag));
        if (wasHibernating || skippedOffSeason) {
            FarmingKeys.HIBERNATING.remove(tag);
            FarmingKeys.GROWTH_START.remove(tag);
            if (skippedOffSeason && !rules.perennial()) resetGrowth(tag);
        }
        if (newDay) {
            FarmingKeys.NEXT_GROWTH_CHECK.setInstant(tag, nextGrowthCheck);
        }

        final boolean daylight = block.getRelative(0, 1, 0).getLightFromSky() >= MINIMUM_SKY_LIGHT;
        // Credit a completed day before checking for the next drink.
        final boolean grew = daylight && FarmingKeys.HYDRATED.getBoolean(tag) && grow(tag);
        final boolean drank = drink(tag);
        final boolean growing = daylight && FarmingKeys.HYDRATED.getBoolean(tag) && !plant.isRipe(tag);
        if (growing && !FarmingKeys.GROWTH_START.has(tag)) {
            FarmingKeys.GROWTH_START.setInstant(tag, now);
            return true;
        }
        if (!growing && FarmingKeys.GROWTH_START.has(tag)) {
            FarmingKeys.GROWTH_START.remove(tag);
            return true;
        }
        return grew || drank || wasHibernating || newDay;
    }

    private void resetGrowth(final PersistentDataContainer tag) {
        FarmingKeys.AGE.setInt(tag, 0);
        FarmingKeys.RIPE.setBoolean(tag, false);
        setStage(tag, 0);
    }

    private boolean drink(final PersistentDataContainer tag) {
        final Instant due = FarmingKeys.LAST_DRINK.getInstant(tag).plus(plant.getRules().watering().getDrinkInterval());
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

    private boolean grow(final PersistentDataContainer tag) {
        final FarmlandRules rules = plant.getRules();
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        if (age >= rules.growthDays() || !FarmingKeys.GROWTH_START.has(tag)) return false;
        if (now.isBefore(FarmingKeys.GROWTH_START.getInstant(tag).plus(GROWTH_DAY))) return false;
        final int nextAge = Math.max(0, age) + 1;
        final int nextStage = plant.stageForAge(nextAge);
        if (nextStage != oldStage && !plant.getStages().get(nextStage).canPlace(block)) return false;
        setStage(tag, nextStage);
        FarmingKeys.AGE.setInt(tag, nextAge);
        FarmingKeys.TOTAL_AGE.setInt(tag, 1 + FarmingKeys.TOTAL_AGE.getInt(tag, 0));
        FarmingKeys.RIPE.setBoolean(tag, nextAge >= rules.growthDays());
        FarmingKeys.GROWTH_START.setInstant(tag, now);
        return true;
    }

    private void setStage(final PersistentDataContainer tag, final int index) {
        newStage = index;
        FarmingKeys.GROWTH_STAGE.setInt(tag, index);
    }
}
