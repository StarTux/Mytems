package com.cavetale.mytems.farming;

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
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final int stage = plant.stageIndex(tag);
        final List<String> lines = new ArrayList<>();
        lines.add(plant.getVariety().getDisplayName() + " · Stage " + (stage + 1) + "/" + plant.getStages().size()
                  + " · " + age + "/" + rules.growthDays() + " growth days");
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
        if (rules.doesRegrow()) {
            final int used = FarmingKeys.REGROWTHS.getInt(tag, 0);
            if (!lifetime.canRegrow(used, climate)) {
                lines.add("Final harvest. Replant after picking.");
            } else if (lifetime.maxRegrowths() != CropLifetime.UNLIMITED) {
                lines.add("Harvests remaining " + (1 + lifetime.maxRegrowths() - used));
            }
        }
        if (plant.getVariety() == PlantVariety.CANDY_GRAPE) {
            final int sugar = CandyGrape.sugar(tag);
            lines.add("Sugar " + sugar + "/" + CandyGrape.CAPACITY
                      + " · " + CandyGrape.COST + " per harvest");
            if (stage == plant.getStages().size() - 2 && sugar < CandyGrape.COST) {
                lines.add("Needs sugar to fruit. Right-click the farmland with sugar.");
            }
        } else if (plant.getVariety() == PlantVariety.TURBO_COFFEE) {
            final int charge = TurboCoffee.charge(tag);
            lines.add("Lightning charge " + charge + "/" + TurboCoffee.CAPACITY + " · 1 per harvest");
            if (stage == plant.getStages().size() - 2 && charge == 0) {
                lines.add("Needs a lightning strike within " + TurboCoffee.RADIUS + " blocks to fruit.");
            }
        } else if (plant.getVariety() == PlantVariety.SUNSET_TEA) {
            final long stored = SunsetTea.stored(tag);
            final long cost = SunsetTea.PER_HARVEST.toMillis();
            lines.add("Rain charges " + stored / cost + "/" + SunsetTea.CAPACITY + " · 1 per harvest");
            if (stored < cost * SunsetTea.CAPACITY) {
                lines.add("Rain toward next charge " + (stored % cost) / 1000 + "/" + SunsetTea.PER_HARVEST.toSeconds() + " seconds");
            }
            if (stage == plant.getStages().size() - 2 && stored < cost) lines.add("Needs rain to produce tea leaves.");
        }
        final boolean growing = seasonal.canGrow(climate, season.season());
        lines.add(climate.getDisplayName() + " · " + season.season().getDisplayName()
                  + (growing ? " · Growing season" : " · Dormant"));
        final Block above = soil.getRelative(0, 1, 0);
        if (rules instanceof MushroomRules mushroom) {
            final int sky = above.getLightFromSky();
            final int artificial = above.getLightFromBlocks();
            lines.add("Light " + Math.max(sky, artificial) + " (sky " + sky + ", block " + artificial
                      + ") · Maximum " + mushroom.maxLight()
                      + (mushroom.allowsLight(sky, artificial) ? "" : " · Too bright"));
        }
        if (!growing) return lines;
        if (plant.canHarvest(tag, soil, now)) {
            lines.add(rules.doesRegrow() ? "Ready to harvest with a right-click." : "Ready to harvest with a left-click.");
            return lines;
        }
        if (!seasonal.perennial() && plant.skippedOffSeason(tag, climate, now)) {
            lines.add("Growth will restart on the next tick.");
            return lines;
        }
        if (rules instanceof PitayaRules pitaya) {
            lines.add(pitaya.allowsLight(above.getLightFromSky(), above.getLightFromBlocks()) ? "Enough daylight" : "Needs more daylight");
        }
        if (rules instanceof FarmlandRules field && soil.getBlockData() instanceof Farmland farmland) {
            final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag)
                && now.isBefore(FarmingKeys.LAST_DRINK.getInstant(tag).plus(field.watering().getDrinkInterval()));
            final boolean watered = farmland.getMoisture() == farmland.getMaximumMoisture();
            lines.add((hydrated ? "Hydrated" : watered ? "Water available" : "Needs water") + " · "
                      + (field.allowsLight(above.getLightFromSky(), above.getLightFromBlocks()) ? "Enough daylight" : "Needs more daylight"));
        }
        final int next = plant.stageForAge(soil, age + 1);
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
