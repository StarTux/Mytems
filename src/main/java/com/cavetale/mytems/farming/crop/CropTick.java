package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthClock;
import com.cavetale.mytems.farming.season.SeasonCycle;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.persistence.PersistentDataContainer;

@RequiredArgsConstructor
public final class CropTick {
    /** One uninterrupted Minecraft day, independent of world time and sleeping. */
    public static final Duration GROWTH_DAY = GrowthClock.DAY;
    public static final int MINIMUM_SKY_LIGHT = 8;

    private final CropBlock plant;
    private final PlacedBlock placement;
    private Block block;
    private final Instant now;
    private final int oldStage;
    private int newStage;
    private boolean raining;

    void run() {
        block = placement.block();
        newStage = oldStage;
        if (plant.getRules() instanceof FarmlandRules) {
            raining = FarmlandWater.isRaining(block, placement.getCustomData(ItemDisplay.class));
        }
        final PersistentDataContainer tag = placement.editTag(this::update);
        if (newStage != oldStage) {
            plant.replaceStage(block, oldStage, newStage);
        }
        plant.updateFlower(block, tag);
    }

    private boolean update(final PersistentDataContainer tag) {
        final CropRules rules = plant.getRules();
        if (rules instanceof SeasonalCropRules seasonal) return updateSeasonal(tag, seasonal);
        return !plant.isRipe(tag) && advance(tag, rules.growthProblem(block) == null);
    }

    private boolean updateSeasonal(final PersistentDataContainer tag, final SeasonalCropRules rules) {
        final Climate climate = Climate.of(block);
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) return false;
        if (!rules.canGrow(climate, season.season())) {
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
        final Instant seasonStart = season.startsAt();
        final boolean newSeason = seasonStart.toEpochMilli() != FarmingKeys.LAST_SEASON_CHECK.getLong(tag, -1);
        if (wasHibernating || skippedOffSeason) {
            if (rules.lifetime().limitedPerennial()) {
                FarmingKeys.DORMANCIES.setInt(tag, FarmingKeys.DORMANCIES.getInt(tag, 0) + 1);
            }
            FarmingKeys.HIBERNATING.remove(tag);
            FarmingKeys.GROWTH_START.remove(tag);
            if (skippedOffSeason && !rules.perennial()) resetGrowth(tag);
        }
        if (newSeason) {
            FarmingKeys.LAST_SEASON_CHECK.setInstant(tag, seasonStart);
        }

        final boolean light = rules.growthProblem(block) == null;
        final boolean collected = plant.getVariety().getFruiting().collect(placement, now, raining);
        return advance(tag, light) || collected || wasHibernating || newSeason;
    }

    private boolean advance(final PersistentDataContainer tag, final boolean suitable) {
        final CropRules rules = plant.getRules();
        // Credit a completed day before checking for the next drink.
        final boolean ready = suitable && hasSupplies(tag) && GrowthClock.due(tag, now);
        final boolean grew = ready && grow(tag);
        final Instant through = grew ? FarmingKeys.GROWTH_START.getInstant(tag) : now;
        final boolean drank = rules instanceof FarmlandRules field
            && FarmlandWater.drink(block, (Farmland) block.getBlockData(), tag, through, now, field.wateringDays(), raining);
        final boolean growing = suitable && hasSupplies(tag) && !plant.isRipe(tag);
        if (growing && (!FarmingKeys.GROWTH_START.has(tag) || (!grew && (ready || drank)))) {
            FarmingKeys.GROWTH_START.setInstant(tag, now);
            return true;
        }
        if (!growing && FarmingKeys.GROWTH_START.has(tag)) {
            FarmingKeys.GROWTH_START.remove(tag);
            return true;
        }
        return grew || drank;
    }

    private boolean hasSupplies(final PersistentDataContainer tag) {
        if (plant.getRules() instanceof FarmlandRules && !FarmingKeys.HYDRATED.getBoolean(tag)) return false;
        if (newStage < plant.getStages().size() - 2) return true;
        return plant.getVariety().getFruiting().isSatisfied(tag);
    }

    private void resetGrowth(final PersistentDataContainer tag) {
        FarmingKeys.AGE.setInt(tag, 0);
        setStage(tag, 0);
    }

    private boolean grow(final PersistentDataContainer tag) {
        final CropRules rules = plant.getRules();
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        if (age >= rules.growthDays() || !FarmingKeys.GROWTH_START.has(tag)) return false;
        if (rules instanceof FarmlandRules field && !FarmlandWater.coversDay(tag, field.wateringDays())) return false;
        final int nextAge = Math.max(0, age) + 1;
        final int nextStage = plant.stageForAge(block, nextAge);
        if (nextStage != oldStage && !plant.getStages().get(nextStage).canPlace(block)) return false;
        if (nextAge == rules.growthDays()) {
            plant.getVariety().getFruiting().consume(tag);
        }
        setStage(tag, nextStage);
        FarmingKeys.AGE.setInt(tag, nextAge);
        FarmingKeys.GROWTH_START.setInstant(tag, GrowthClock.advance(tag, now));
        return true;
    }

    private void setStage(final PersistentDataContainer tag, final int index) {
        newStage = index;
        FarmingKeys.GROWTH_STAGE.setInt(tag, index);
    }
}
