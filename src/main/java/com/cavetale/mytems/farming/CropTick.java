package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.season.SeasonCycle;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.persistence.PersistentDataContainer;

@RequiredArgsConstructor
public final class CropTick {
    public static final Duration GROWTH_DAY = Duration.ofHours(1);
    public static final int MINIMUM_SKY_LIGHT = 8;

    private final CropBlock plant;
    private final Block block;
    private final Instant now;
    private final int oldStage;
    private int newStage;
    private boolean raining;

    void run(final PlacedBlock placement) {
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
        if (rules instanceof SpicyFigRules) {
            return !plant.isRipe(tag) && advance(tag, block.getWorld().getEnvironment() == World.Environment.NETHER);
        }
        if (rules instanceof EndStoneRules) {
            return !plant.isRipe(tag) && advance(tag, block.getWorld().getEnvironment() == World.Environment.THE_END);
        }
        if (rules instanceof DragonbloomRules) {
            return !plant.isRipe(tag) && advance(tag, block.getRelative(0, 1, 0).getLightFromSky() >= MINIMUM_SKY_LIGHT);
        }
        if (rules instanceof GlowrootRules glowroot) {
            if (plant.isRipe(tag)) return false;
            final Block above = block.getRelative(0, 1, 0);
            return advance(tag, glowroot.allowsLight(above.getLightFromSky(), above.getLightFromBlocks()));
        }
        if (rules instanceof NetherWartRules wart) {
            if (plant.isRipe(tag)) return false;
            return advance(tag, wart.habitat().allows(block) && NetherWartRules.hasLavaSource(block));
        }
        return updateSeasonal(tag, (SeasonalCropRules) rules);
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

        final Block above = block.getRelative(0, 1, 0);
        final boolean light = rules.allowsLight(above.getLightFromSky(), above.getLightFromBlocks());
        final boolean collected = plant.getVariety() == PlantVariety.SUNSET_TEA
            && SunsetTea.collect(PlacedBlock.at(block), now, raining);
        return advance(tag, light) || collected || wasHibernating || newSeason;
    }

    private boolean advance(final PersistentDataContainer tag, final boolean suitable) {
        final CropRules rules = plant.getRules();
        // Credit a completed day before checking for the next drink.
        final boolean grew = suitable && hasSupplies(tag) && grow(tag);
        final boolean drank = rules instanceof FarmlandRules field
            && FarmlandWater.drink(block, (Farmland) block.getBlockData(), tag, now, field.watering(), raining);
        final boolean growing = suitable && hasSupplies(tag) && !plant.isRipe(tag);
        if (growing && !FarmingKeys.GROWTH_START.has(tag)) {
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
        return switch (plant.getVariety()) {
        case CANDY_GRAPE -> CandyGrape.sugar(tag) >= CandyGrape.COST;
        case TURBO_COFFEE -> TurboCoffee.charge(tag) > 0;
        case SUNSET_TEA -> SunsetTea.stored(tag) >= SunsetTea.PER_HARVEST.toMillis();
        default -> true;
        };
    }

    private void resetGrowth(final PersistentDataContainer tag) {
        FarmingKeys.AGE.setInt(tag, 0);
        FarmingKeys.RIPE.setBoolean(tag, false);
        setStage(tag, 0);
    }

    private boolean grow(final PersistentDataContainer tag) {
        final CropRules rules = plant.getRules();
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        if (age >= rules.growthDays() || !FarmingKeys.GROWTH_START.has(tag)) return false;
        if (now.isBefore(FarmingKeys.GROWTH_START.getInstant(tag).plus(GROWTH_DAY))) return false;
        final int nextAge = Math.max(0, age) + 1;
        final int nextStage = plant.stageForAge(block, nextAge);
        if (nextStage != oldStage && !plant.getStages().get(nextStage).canPlace(block)) return false;
        if (nextAge == rules.growthDays()) {
            switch (plant.getVariety()) {
            case CANDY_GRAPE -> FarmingKeys.SUGAR.setInt(tag, CandyGrape.sugar(tag) - CandyGrape.COST);
            case TURBO_COFFEE -> FarmingKeys.LIGHTNING_CHARGE.setInt(tag, TurboCoffee.charge(tag) - 1);
            case SUNSET_TEA -> SunsetTea.consume(tag);
            default -> { }
            }
        }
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
