package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthClock;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.bukkit.block.Block;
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
        if (plant.getRules() instanceof SeasonalCropRules seasonal && seasonal.needsWater()) {
            raining = PlantWater.isRaining(block, placement.getCustomData(ItemDisplay.class));
        }
        final PersistentDataContainer tag = placement.editTag(this::update);
        if (newStage != oldStage) {
            plant.replaceStage(block, oldStage, newStage);
        }
        plant.updateFlower(block, tag);
    }

    private boolean update(final PersistentDataContainer tag) {
        final CropRules rules = plant.getRules();
        final CropProgress progress = new CropProgress(rules, tag);
        if (!(rules instanceof SeasonalCropRules seasonal)) return advance(progress, null, null);
        final Climate climate = Climate.of(block);
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) return false;
        final boolean hibernating = FarmingKeys.HIBERNATING.getBoolean(tag);
        if (!seasonal.canGrow(climate, season.season())) {
            if (hibernating) return false;
            FarmingKeys.HIBERNATING.setBoolean(tag, true);
            progress.enterDormancy();
            setStage(tag, plant.stageForAge(block, progress.age()));
            return true;
        }

        final boolean changed = season.startsAt().toEpochMilli() != FarmingKeys.LAST_SEASON_CHECK.getLong(tag, -1);
        if (hibernating || (changed && plant.skippedOffSeason(tag, climate, now))) {
            if (seasonal.lifetime().limitedPerennial()) {
                FarmingKeys.DORMANCIES.setInt(tag, FarmingKeys.DORMANCIES.getInt(tag, 0) + 1);
            }
            FarmingKeys.HIBERNATING.remove(tag);
            progress.enterDormancy();
            setStage(tag, plant.stageForAge(block, progress.age()));
        } else if (changed && progress.mature() && rules.doesRegrow()
                   && (!progress.inProductionSeason(climate, season.season()) || plant.skippedProductionGap(tag, climate, now))) {
            progress.clearFruit();
            setStage(tag, plant.stageForAge(block, progress.age()));
        }
        if (changed) FarmingKeys.LAST_SEASON_CHECK.setInstant(tag, season.startsAt());
        final boolean collected = plant.getVariety().getFruiting().collect(placement, now, raining);
        return advance(progress, climate, season.season()) || collected || changed || hibernating;
    }

    private boolean advance(final CropProgress progress, final Climate climate, final SeasonWindow window) {
        final PersistentDataContainer tag = progress.tag();
        final CropPhase phase = progress.phase(climate, window);
        if (!phase.active()) return stopClock(tag);
        final boolean suitable = progress.rules().growthProblem(block) == null;
        final int water = progress.wateringDays(phase);
        // Credit the completed day under the old phase before deciding whether to drink.
        final boolean ready = suitable && GrowthClock.due(tag, now) && hasSupplies(tag, phase, water);
        final boolean grew = ready && (water == 0 || PlantWater.coversDay(tag, water)) && grow(progress);
        final CropPhase next = grew ? progress.phase(climate, window) : phase;
        if (!next.active()) return stopClock(tag) || grew;
        final int nextWater = progress.wateringDays(next);
        final Instant through = grew ? FarmingKeys.GROWTH_START.getInstant(tag) : now;
        final PlantWater.DrinkResult drink = nextWater > 0
            ? PlantWater.drink(block, block.getBlockData(), tag, through, now, nextWater, raining)
            : PlantWater.DrinkResult.UNCHANGED;
        final boolean watered = drink != PlantWater.DrinkResult.UNCHANGED;
        if (!suitable || !hasSupplies(tag, next, nextWater)) return stopClock(tag) || grew || watered;
        if (!FarmingKeys.GROWTH_START.has(tag) || (!grew && (ready || drink == PlantWater.DrinkResult.DRANK))) {
            FarmingKeys.GROWTH_START.setInstant(tag, now);
            return true;
        }
        return grew || watered;
    }

    private boolean stopClock(final PersistentDataContainer tag) {
        if (!FarmingKeys.GROWTH_START.has(tag)) return false;
        FarmingKeys.GROWTH_START.remove(tag);
        return true;
    }

    private boolean hasSupplies(final PersistentDataContainer tag, final CropPhase phase, final int water) {
        if (water > 0 && !FarmingKeys.HYDRATED.getBoolean(tag)) return false;
        return phase != CropPhase.FRUITING || plant.getVariety().getFruiting().isSatisfied(tag);
    }

    private boolean grow(final CropProgress progress) {
        final int nextStage = plant.stageForAge(block, progress.age() + progress.fruitAge() + 1);
        if (nextStage != newStage && !plant.getStages().get(nextStage).canPlace(block)) return false;
        final PersistentDataContainer tag = progress.tag();
        progress.advance();
        if (progress.ripe()) plant.getVariety().getFruiting().consume(tag);
        setStage(tag, nextStage);
        FarmingKeys.GROWTH_START.setInstant(tag, GrowthClock.advance(tag, now));
        return true;
    }

    private void setStage(final PersistentDataContainer tag, final int index) {
        newStage = index;
        FarmingKeys.GROWTH_STAGE.setInt(tag, index);
    }
}
