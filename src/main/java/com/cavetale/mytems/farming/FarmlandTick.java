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

    private final FarmlandPlantBlock plant;
    private final Block block;
    private final Farmland farmland;
    private final Instant now;
    private final int oldStage;
    private int newStage;

    void run() {
        newStage = oldStage;
        BlockMarker.getTag(block, false, this::update);
        // WorldMarker saves a snapshot of the entire vertical section. Write
        // part markers only after the root's metadata has been saved.
        if (newStage != oldStage) {
            plant.replaceStage(block, oldStage, newStage);
        }
    }

    private boolean update(final PersistentDataContainer tag) {
        final FarmingPlantType type = plant.getType();
        if (!type.getSeasons().contains(Season.getCurrentSeason(now))) {
            if (FarmingKeys.HIBERNATING.getBoolean(tag)) return false;
            FarmingKeys.HIBERNATING.setBoolean(tag, true);
            FarmingKeys.GROWTH_START.remove(tag);
            if (!type.isPerennial()) {
                resetGrowth(tag);
            }
            return true;
        }

        final boolean wasHibernating = FarmingKeys.HIBERNATING.getBoolean(tag);
        final boolean skippedOffSeason = plant.skippedOffSeason(tag, now);
        final Instant nextSeasonCheck = Season.getNextWeekStart(now);
        final boolean newWeek = !nextSeasonCheck.equals(FarmingKeys.NEXT_SEASON_CHECK.getInstant(tag));
        if (wasHibernating || skippedOffSeason) {
            FarmingKeys.HIBERNATING.remove(tag);
            FarmingKeys.GROWTH_START.remove(tag);
            if (skippedOffSeason && !type.isPerennial()) resetGrowth(tag);
        }
        if (newWeek) {
            FarmingKeys.NEXT_SEASON_CHECK.setInstant(tag, nextSeasonCheck);
        }

        final LightRequirement requirement = type.getLightRequirement();
        final int light = block.getRelative(0, 1, 0).getLightFromSky();
        final boolean suitableLight = light >= requirement.getMinimumLightLevel() && light <= requirement.getMaximumLightLevel();
        // Credit a completed day before checking for the next drink.
        final boolean grew = suitableLight && FarmingKeys.HYDRATED.getBoolean(tag) && grow(tag);
        final boolean drank = drink(tag);
        final boolean growing = suitableLight && FarmingKeys.HYDRATED.getBoolean(tag) && !plant.isRipe(tag);
        if (growing && !FarmingKeys.GROWTH_START.has(tag)) {
            FarmingKeys.GROWTH_START.setInstant(tag, now);
            return true;
        }
        if (!growing && FarmingKeys.GROWTH_START.has(tag)) {
            FarmingKeys.GROWTH_START.remove(tag);
            return true;
        }
        return grew || drank || wasHibernating || newWeek;
    }

    private void resetGrowth(final PersistentDataContainer tag) {
        FarmingKeys.AGE.setInt(tag, 0);
        FarmingKeys.RIPE.setBoolean(tag, false);
        setStage(tag, 0);
    }

    private boolean drink(final PersistentDataContainer tag) {
        final Instant due = FarmingKeys.LAST_DRINK.getInstant(tag).plus(plant.getType().getWateringNeed().getDrinkInterval());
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
        final FarmingPlantType type = plant.getType();
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        if (age >= type.getGrowthTime() || !FarmingKeys.GROWTH_START.has(tag)) return false;
        if (now.isBefore(FarmingKeys.GROWTH_START.getInstant(tag).plus(GROWTH_DAY))) return false;
        final int nextAge = Math.max(0, age) + 1;
        final int nextStage = plant.stageForAge(nextAge);
        if (nextStage != oldStage && !type.getGrowthStages().get(nextStage).canPlace(block)) return false;
        setStage(tag, nextStage);
        FarmingKeys.AGE.setInt(tag, nextAge);
        FarmingKeys.TOTAL_AGE.setInt(tag, 1 + FarmingKeys.TOTAL_AGE.getInt(tag, 0));
        FarmingKeys.RIPE.setBoolean(tag, nextAge >= type.getGrowthTime());
        FarmingKeys.GROWTH_START.setInstant(tag, now);
        return true;
    }

    private void setStage(final PersistentDataContainer tag, final int index) {
        newStage = index;
        FarmingKeys.GROWTH_STAGE.setInt(tag, index);
    }
}
