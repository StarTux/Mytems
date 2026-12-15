package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.season.SeasonCycle;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

final class CropInspection {
    private CropInspection() { }

    static List<String> inspect(final CropBlock plant, final Block soil, final Instant now) {
        if (soil == null || !plant.getRules().accepts(soil.getType())) return List.of("The soil is unavailable.");
        final PersistentDataContainer tag = blockRegistry().getPlacements().getTag(soil);
        if (tag == null) return List.of("The crop is unavailable.");
        final CropRules rules = plant.getRules();
        final CropProgress progress = new CropProgress(rules, tag);
        final int stage = plant.stageIndex(tag);
        final List<String> lines = new ArrayList<>();
        lines.add(plant.getVariety().getDisplayName() + " · Stage " + (stage + 1) + "/" + plant.getStages().size()
                  + " · " + progress.age() + "/" + rules.maturityDays() + " growth days");
        if (rules.doesRegrow() && progress.mature()) {
            lines.add("Production " + progress.fruitAge() + "/" + rules.regrowthDays() + " days");
        }
        if (!(rules instanceof SeasonalCropRules seasonal)) {
            inspectNonseasonal(plant, soil, stage, plant.isRipe(tag), lines);
            return lines;
        }
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) {
            lines.add("Waiting for the farming season.");
            return lines;
        }
        final Climate climate = Climate.of(soil);
        final CropLifetime lifetime = seasonal.lifetime();
        if (plant.expired(tag, soil, now)) {
            lines.add("This plant has reached the end of its life.");
            return lines;
        }
        if (lifetime.limitedPerennial()) {
            lines.add("Off-seasons survived " + FarmingKeys.DORMANCIES.getInt(tag, 0) + "/" + lifetime.maxDormancies());
        }
        final CropPhase phase = progress.phase(climate, season.season());
        if (rules instanceof FarmlandRules field && field.production() != null) {
            lines.add("Local production season: " + field.production().season().describe(climate));
            if (rules.maxHarvests() != CropProductionRules.UNLIMITED) {
                lines.add("Harvests this season " + progress.harvests() + "/" + rules.maxHarvests());
            }
        }
        plant.getVariety().getFruiting().inspect(tag, phase == CropPhase.FRUITING, lines);
        lines.add("Local growing season: " + seasonal.growingSeason().describe(climate));
        final boolean growing = seasonal.canGrow(climate, season.season());
        lines.add(climate.getDisplayName() + " · " + season.season().getDisplayName()
                  + " · " + phase);
        final Block above = soil.getRelative(0, 1, 0);
        if (rules instanceof MushroomRules mushroom) {
            final int sky = above.getLightFromSky();
            final int artificial = above.getLightFromBlocks();
            lines.add("Light " + Math.max(sky, artificial) + " (sky " + sky + ", block " + artificial
                      + ") · Maximum " + mushroom.maxLight()
                      + (mushroom.allowsLight(sky, artificial) ? "" : " · Too bright"));
        }
        if (!growing) return lines;
        if (phase == CropPhase.EXHAUSTED) {
            lines.add("Finished producing for this growing season.");
            return lines;
        }
        if (phase == CropPhase.MATURE) {
            lines.add("Mature · Waiting for the production season.");
            return lines;
        }
        if (plant.canHarvest(tag, soil, now)) {
            lines.add(rules.doesRegrow() ? "Ready to harvest with a right-click." : "Ready to harvest with a left-click.");
            return lines;
        }
        if (phase == CropPhase.RIPE || plant.skippedOffSeason(tag, climate, now)) {
            lines.add("Waiting for the next seasonal update.");
            return lines;
        }
        if (rules instanceof PitayaRules pitaya) {
            lines.add(pitaya.allowsLight(above.getLightFromSky(), above.getLightFromBlocks()) ? "Enough daylight" : "Needs more daylight");
        }
        if (rules instanceof FarmlandRules field && soil.getBlockData() instanceof Farmland farmland) {
            final int water = progress.wateringDays(phase);
            final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag)
                && now.isBefore(FarmingKeys.LAST_DRINK.getInstant(tag).plus(FarmlandWater.drinkInterval(water)));
            final boolean watered = farmland.getMoisture() == farmland.getMaximumMoisture();
            lines.add((water == 0 ? "No water required" : hydrated ? "Hydrated" : watered ? "Water available" : "Needs water") + " · "
                      + (field.allowsLight(above.getLightFromSky(), above.getLightFromBlocks()) ? "Enough daylight" : "Needs more daylight"));
        }
        final int next = plant.stageForAge(soil, progress.age() + progress.fruitAge() + 1);
        if (next != stage && !plant.getStages().get(next).canPlace(soil)) lines.add("The next stage needs more room.");
        return lines;
    }

    private static void inspectNonseasonal(final CropBlock plant, final Block soil, final int stage,
                                          final boolean ripe, final List<String> lines) {
        final CropRules rules = plant.getRules();
        if (rules instanceof DragonbloomRules) {
            lines.add(DragonbloomRules.moonInfo(soil.getWorld()));
            if (ripe && !DragonbloomRules.blooms(soil.getWorld())) {
                lines.add("Mature · Waiting for midnight under a full moon.");
                return;
            }
        }
        if (rules instanceof GlowrootRules glowroot) {
            final Block above = soil.getRelative(0, 1, 0);
            lines.add("Skylight " + above.getLightFromSky() + " · Block light " + above.getLightFromBlocks()
                      + " · Emits " + glowroot.emittedLight(stage));
        }
        if (ripe) {
            lines.add(rules.doesRegrow() ? "Ready to harvest with a right-click." : "Ready to harvest with a left-click.");
            return;
        }
        final String problem = rules.growthProblem(soil);
        if (problem != null) lines.add(problem);
        else if (rules instanceof NetherWartRules) lines.add("Warm enough.");
        else if (rules instanceof DragonbloomRules && stage < 2 && !plant.getStages().get(2).canPlace(soil)) {
            lines.add("Needs two blocks of space above the sand.");
        }
    }
}
