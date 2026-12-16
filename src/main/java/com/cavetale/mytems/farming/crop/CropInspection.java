package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.fruiting.FruitingRequirement;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import com.cavetale.mytems.farming.inspection.PlantOverview;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import java.time.Instant;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.inspection.PlantDebug.field;

/** Gathers the facts about one crop. The player and admin views each write their own text from them. */
final class CropInspection {
    private enum State {
        ACTIVE,
        READY,
        UNOPENED,
        NO_SEASON,
        EXPIRED,
        DORMANT,
        MATURE,
        EXHAUSTED,
        UPDATING;
    }

    private final CropBlock plant;
    private final CropRules rules;
    private final Block soil;
    private final PersistentDataContainer tag;
    private final Instant now;
    private final CropProgress progress;
    private final int stage;
    private final Climate climate;
    private final SeasonWindow season;
    private final CropPhase phase;
    private final State state;
    /** Set only while the crop is active. */
    private final String growthProblem;
    private final boolean cramped;
    private final boolean craving;

    private CropInspection(final CropBlock plant, final Block soil, final PersistentDataContainer tag, final Instant now) {
        this.plant = plant;
        this.rules = plant.getRules();
        this.soil = soil;
        this.tag = tag;
        this.now = now;
        progress = new CropProgress(rules, tag);
        stage = plant.stageIndex(tag);
        climate = Climate.of(soil);
        final SeasonCycle.Window window = rules instanceof SeasonalCropRules ? Farming.seasons().current(now) : null;
        season = window == null ? null : window.season();
        phase = rules instanceof SeasonalCropRules && season == null ? null : progress.phase(climate, season);
        state = findState();
        final boolean active = state == State.ACTIVE;
        growthProblem = active ? rules.growthProblem(soil) : null;
        cramped = active && isCramped();
        craving = active && phase == CropPhase.FRUITING && !requirement().isSatisfied(tag);
    }

    private static String unavailable(final CropBlock plant, final Block soil) {
        if (soil == null || !plant.getRules().accepts(soil.getType())) return "The soil is unavailable";
        return blockRegistry().getPlacements().getTag(soil) == null ? "The crop is unavailable" : null;
    }

    static PlantOverview overview(final CropBlock plant, final Block soil, final Instant now) {
        final PlantOverview overview = new PlantOverview(plant.getVariety());
        final String problem = unavailable(plant, soil);
        if (problem != null) return overview.problem(problem);
        return new CropInspection(plant, soil, blockRegistry().getPlacements().getTag(soil), now).fill(overview);
    }

    static PlantDebug debug(final CropBlock plant, final Block soil, final Instant now) {
        final PlantDebug debug = new PlantDebug(plant.getVariety().getDisplayName());
        final String problem = unavailable(plant, soil);
        if (problem != null) return debug.note(problem);
        return new CropInspection(plant, soil, blockRegistry().getPlacements().getTag(soil), now).fill(debug);
    }

    private FruitingRequirement requirement() {
        return plant.getVariety().getFruiting();
    }

    private State findState() {
        if (!(rules instanceof SeasonalCropRules)) {
            if (!progress.ripe()) return State.ACTIVE;
            return rules instanceof DragonbloomRules && !DragonbloomRules.blooms(soil.getWorld()) ? State.UNOPENED : State.READY;
        }
        if (season == null) return State.NO_SEASON;
        if (plant.expired(tag, soil, now)) return State.EXPIRED;
        return switch (phase) {
        case DORMANT -> State.DORMANT;
        case EXHAUSTED -> State.EXHAUSTED;
        case MATURE -> State.MATURE;
        case RIPE -> plant.canHarvest(tag, soil, now) ? State.READY : State.UPDATING;
        case GROWING, FRUITING -> plant.skippedOffSeason(tag, climate, now) ? State.UPDATING : State.ACTIVE;
        };
    }

    private boolean isCramped() {
        // The second stage of a Dragonbloom already needs the room of its flower.
        if (rules instanceof DragonbloomRules && stage < 2 && !plant.getStages().get(2).canPlace(soil)) return true;
        final int next = plant.stageForAge(soil, progress.age() + progress.fruitAge() + 1);
        return next != stage && !plant.getStages().get(next).canPlace(soil);
    }

    private PlantOverview fill(final PlantOverview overview) {
        switch (state) {
        case READY: return overview.ready();
        case UNOPENED: return overview.idle("Waiting for midnight under a full moon");
        case NO_SEASON: return overview.idle("Waiting for the season");
        case EXPIRED: return overview.idle("Reached the end of its life");
        case DORMANT: return overview.resting(((SeasonalCropRules) rules).growingSeason().next(climate, season));
        case MATURE: return overview.resting(((SeasonalCropRules) rules).production().season().next(climate, season));
        case EXHAUSTED: return overview.idle("Done producing for this season");
        case UPDATING: return overview.idle("Adjusting to the season");
        default: break;
        }
        final int wateringDays = progress.wateringDays(phase);
        if (wateringDays > 0) {
            overview.water(PlantWater.timeUntilDry(soil.getBlockData(), tag, wateringDays, now),
                           PlantWater.hasWater(soil.getBlockData(), tag));
        }
        if (growthProblem != null) overview.problem(growthProblem);
        if (cramped) overview.problem("Needs more room");
        if (craving && overview.hasProblems()) overview.problem(requirement().craving());
        else if (craving) overview.craving(requirement().craving());
        return overview;
    }

    private PlantDebug fill(final PlantDebug debug) {
        debug.row(field("Stage", (stage + 1) + "/" + plant.getStages().size()),
                  field("Growth days", progress.age() + "/" + rules.maturityDays()),
                  field("Phase", phase == null ? "unknown" : phase));
        if (rules.doesRegrow()) {
            final String limit = rules.maxHarvests() == CropProductionRules.UNLIMITED ? "" : "/" + rules.maxHarvests();
            debug.row(field("Production days", progress.fruitAge() + "/" + rules.regrowthDays()),
                      field("Harvests this season", progress.harvests() + limit));
        }
        if (rules instanceof SeasonalCropRules seasonal) debugSeasonal(seasonal, debug);
        if (rules instanceof DragonbloomRules) debug.row(field("Moon", DragonbloomRules.moonInfo(soil.getWorld())));
        requirement().debug(tag, debug);
        debugLight(debug);
        final String status = switch (state) {
        case ACTIVE -> null;
        case READY -> rules.doesRegrow() ? "Ready to harvest with a right-click." : "Ready to harvest with a left-click.";
        case UNOPENED -> "Mature. Waiting for midnight under a full moon.";
        case NO_SEASON -> "Waiting for the authoritative farming season.";
        case EXPIRED -> "This plant has reached the end of its life.";
        case DORMANT -> "Dormant.";
        case MATURE -> "Mature. Waiting for the production season.";
        case EXHAUSTED -> "Finished producing for this growing season.";
        case UPDATING -> FarmingKeys.LOCKED.getBoolean(tag) ? null : "Waiting for the next seasonal update.";
        };
        if (status != null) debug.note(status);
        if (growthProblem != null) debug.note(growthProblem);
        if (cramped) debug.note("The next stage needs more room.");
        if (craving) debug.note("Ripening supplies are missing.");
        return debug;
    }

    private void debugSeasonal(final SeasonalCropRules seasonal, final PlantDebug debug) {
        final CropLifetime lifetime = seasonal.lifetime();
        if (lifetime.limitedPerennial()) {
            debug.row(field("Off-seasons survived", FarmingKeys.DORMANCIES.getInt(tag, 0) + "/" + lifetime.maxDormancies()));
        }
        debug.row(field("Climate", climate.getDisplayName()),
                  field("Season", season == null ? "unknown" : season.getDisplayName()));
        debug.row(field("Local growing season", seasonal.growingSeason().describe(climate)));
        if (seasonal.production() != null) {
            debug.row(field("Local production season", seasonal.production().season().describe(climate)));
        }
        if (!seasonal.needsWater() || phase == null) return;
        final int wateringDays = progress.wateringDays(phase);
        final String status = PlantWater.describe(soil.getBlockData(), tag, wateringDays, now);
        if (wateringDays == 0) {
            debug.row(field("Water", status));
        } else {
            debug.row(field("Water", status), field("Interval", wateringDays + " days"),
                      field("Dry in", PlantWater.timeUntilDry(soil.getBlockData(), tag, wateringDays, now).toMinutes() + " minutes"));
        }
    }

    private void debugLight(final PlantDebug debug) {
        final Block above = soil.getRelative(0, 1, 0);
        debug.row(field("Skylight", above.getLightFromSky()), field("Block light", above.getLightFromBlocks()));
        if (rules instanceof MushroomRules mushroom) {
            debug.row(field("Maximum light", mushroom.maxLight()));
        } else if (rules instanceof GlowrootRules glowroot) {
            debug.row(field("Minimum block light", glowroot.minBlockLight()), field("Emits", glowroot.emittedLight(stage)));
        }
    }
}
