package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.crop.PlantWater;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import com.cavetale.mytems.farming.inspection.PlantOverview;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import com.cavetale.mytems.farming.tree.FruitTreeProfile.Shape;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.farming.crop.CropTick.MINIMUM_SKY_LIGHT;
import static com.cavetale.mytems.farming.inspection.PlantDebug.field;
import static com.cavetale.mytems.farming.tree.FruitTree.GERMINATION_DAY;
import static com.cavetale.mytems.farming.tree.FruitTree.WATERING_DAYS;
import static com.cavetale.mytems.farming.tree.FruitTree.isFree;
import static com.cavetale.mytems.farming.tree.FruitTree.placements;
import static com.cavetale.mytems.farming.tree.TreeGrowthRules.FIRST_LOG_DAY;

@RequiredArgsConstructor
final class TreeInspection {
    private final FruitTreeParts parts;
    private final FruitTreeProfile profile;
    private final FruitTreeRules rules;
    private final PlantVariety variety;
    private final TreeWood wood;
    private final TreeFruit fruit;

    private Part findRoot(final PlacedBlock part) {
        final Block soil = part.root();
        final Part root = soil == null ? null : parts.find(soil);
        return root == null || root.kind() != Kind.SOIL ? null : root;
    }

    PlantOverview overview(final PlacedBlock part, final Instant now) {
        final PlantOverview overview = new PlantOverview(variety);
        final Part root = findRoot(part);
        if (root == null) return overview.problem("The root is out of reach");
        final SeasonCycle.Window current = Farming.seasons().current(now);
        if (current == null) return overview.idle("Waiting for the season");
        final PersistentDataContainer tag = placements().getTag(root.block());
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final Climate climate = Climate.of(root.block());
        final boolean inSeason = rules.tree().canGrow(climate, current.season());
        final SeasonWindow nextSeason = rules.tree().growingSeason().next(climate, current.season(), rules.tree()::leafySeason);
        if (age < FIRST_LOG_DAY) {
            return inSeason ? overviewSapling(overview, root, tag, age, now) : overview.resting(nextSeason);
        }
        final boolean bearing = age >= rules.tree().bearingAgeDays();
        final boolean fruitSeason = rules.canRipen(climate, current.season());
        final TreeSurvey state = new TreeSurvey(parts, profile, root);
        if (state.incomplete) return overview.idle("Part of the tree is too far away to see");
        if (inSeason || fruitSeason) addProblems(overview, root, state);
        final boolean craving = bearing && fruitSeason && !variety.getFruiting().isSatisfied(tag);
        if (state.fruit > 0) {
            overview.ready();
            if (overview.hasProblems()) overview.note("Some fruit is ready to harvest");
        } else if (craving && state.healthy()) {
            overview.craving(variety.getFruiting().craving());
        } else if (bearing && fruitSeason && state.healthy() && !hasFruitSite(root, state)) {
            overview.problem("No room for new fruit");
        } else if (!rules.tree().leafySeason(current.season()) && !rules.tree().shedding().isBare(current.season())) {
            overview.idle("Shedding its leaves");
        } else if (!inSeason && !fruitSeason) {
            overview.resting(nextSeason);
        } else if (needsLeaves(state)) {
            overview.growing("Growing new leaves");
        }
        if (bearing && !fruitSeason && !overview.hasProblems()) {
            final SeasonWindow nextFruit = rules.fruit().ripening().next(climate, current.season(), rules.tree()::leafySeason);
            if (nextFruit != null) overview.note("Next fruit season: " + nextFruit.getDisplayName());
        }
        return overview;
    }

    private PlantOverview overviewSapling(final PlantOverview overview, final Part root, final PersistentDataContainer tag,
                                          final int age, final Instant now) {
        final Block soil = root.block();
        overview.water(PlantWater.timeUntilDry(soil.getBlockData(), tag, WATERING_DAYS, now),
                       PlantWater.hasWater(soil.getBlockData(), tag));
        if (soil.getRelative(BlockFace.UP).getLightFromSky() < MINIMUM_SKY_LIGHT) overview.problem("Needs more daylight");
        for (final String problem : saplingObstructions(root, age)) overview.problem(problem);
        return overview;
    }

    private List<String> saplingObstructions(final Part root, final int age) {
        final List<String> problems = new ArrayList<>();
        final Block above = root.block().getRelative(BlockFace.UP);
        if (!above.isEmpty()) problems.add("Needs an empty block above the farmland");
        if (age == FIRST_LOG_DAY - 1) {
            if (!isFree(above.getRelative(BlockFace.UP))) problems.add("Needs room for leaves above the trunk");
            if (wood.nextRoot(TreeSite.of(root, profile), List.of(root)) == null) problems.add("Needs dirt next to the farmland");
        }
        return problems;
    }

    private boolean rootsBlocked(final Part root, final TreeSurvey state) {
        return state.roots.size() < state.requiredRoots()
            && wood.rootSteps(TreeSite.of(root, profile), TreeWood.rootParents(root, state)).isEmpty();
    }

    /** Distinguish a canopy which is still growing back from one in the shade. */
    private boolean needsLeaves(final TreeSurvey state) {
        return state.leaves.size() + state.shoots.size() < state.requiredLeaves();
    }

    private void addProblems(final PlantOverview overview, final Part root, final TreeSurvey state) {
        if (rootsBlocked(root, state)) overview.problem("The roots need more connected dirt");
        if (state.daylitLeaves < state.requiredLeaves() && !needsLeaves(state)) overview.problem("The leaves need more daylight");
    }

    /** An arbor creates its own room while its vines are still growing. */
    private boolean hasFruitSite(final Part root, final TreeSurvey state) {
        return profile.shape() == Shape.ARBOR || fruit.availableSites(TreeSite.of(root, profile), state) > 0;
    }

    PlantDebug debug(final PlacedBlock part, final Instant now) {
        final PlantDebug debug = new PlantDebug(variety.getDisplayName());
        final Part root = findRoot(part);
        if (root == null) return debug.note("The tree's root is unavailable.");
        final Block soil = root.block();
        final PersistentDataContainer tag = placements().getTag(soil);
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final String stage = age < GERMINATION_DAY ? "Seed" : age < FIRST_LOG_DAY ? "Sapling"
            : age < rules.tree().structuralGrowthDays() ? "Young tree"
            : age < rules.tree().bearingAgeDays() ? "Waiting for bearing age" : "Mature tree";
        debug.row(field("Stage", stage), field("Growth days", age));
        debug.row(field("Structural growth until day", rules.tree().structuralGrowthDays()),
                  field("Bearing age", rules.tree().bearingAgeDays()));
        variety.getFruiting().debug(tag, debug);
        final SeasonCycle.Window current = Farming.seasons().current(now);
        if (current == null) return debug.note("Waiting for the authoritative farming season.");
        final Climate climate = Climate.of(soil);
        final boolean fruitSeason = rules.canRipen(climate, current.season());
        debug.row(field("Climate", climate.getDisplayName()), field("Season", current.season().getDisplayName()),
                  field("Activity", activity(climate, current.season())));
        debug.row(field("Local growing season", rules.tree().growingSeason().describe(climate, rules.tree()::leafySeason)));
        debug.row(field("Local fruit season", rules.fruit().ripening().describe(climate, rules.tree()::leafySeason)));
        if (age < FIRST_LOG_DAY) {
            debug.row(field("Water", PlantWater.describe(soil.getBlockData(), tag, WATERING_DAYS, now)),
                      field("Interval", WATERING_DAYS + " days"),
                      field("Dry in", PlantWater.timeUntilDry(soil.getBlockData(), tag, WATERING_DAYS, now).toMinutes() + " minutes"));
            debug.row(field("Skylight", soil.getRelative(BlockFace.UP).getLightFromSky()), field("Minimum", MINIMUM_SKY_LIGHT));
            for (final String problem : saplingObstructions(root, age)) debug.note(problem);
            return debug;
        }
        final TreeSurvey state = new TreeSurvey(parts, profile, root);
        if (state.incomplete) return debug.note("Some of the tree is in unloaded chunks.");
        final TreeSite site = TreeSite.of(root, profile);
        debug.row(field("Logs", state.logs.size()), field("Roots", state.roots.size() + "/" + state.requiredRoots()),
                  field("Daylit leaves", state.daylitLeaves + "/" + state.requiredLeaves()));
        debug.row(field("Lifetime log growth remaining", TreeWood.logsRemaining(site, tag) + "/" + site.growth().lifetimeLogLimit()));
        if (profile.shape() == Shape.ARBOR) debug.row(field("Hanging vine segments", state.vines.size()));
        if (age >= rules.tree().bearingAgeDays()) {
            final int capacity = rules.fruit().capacity(state.sunlitLeaves);
            final int sites = fruit.availableSites(site, state);
            final boolean canFruit = fruitSeason && state.healthy() && state.fruit < capacity && variety.getFruiting().isSatisfied(tag);
            debug.row(field(profile.shape() == Shape.BANANA ? "Bunches" : "Fruit", state.fruit + "/" + capacity),
                      field("Full-sun leaves", state.sunlitLeaves), field("Available sites", sites),
                      field("Hourly fruit chance", (canFruit ? TreeFruit.fruitChance(sites) : 0) + "%"));
        }
        if (rootsBlocked(root, state)) debug.note("The roots need more connected dirt.");
        return debug;
    }

    private String activity(final Climate climate, final SeasonWindow season) {
        final LeafShedding shedding = rules.tree().shedding();
        if (shedding != null && shedding.active(season)) return shedding.isBare(season) ? "Bare" : "Shedding leaves";
        final boolean fruitSeason = rules.canRipen(climate, season);
        if (rules.tree().canGrow(climate, season)) return fruitSeason ? "Growth and fruit season" : "Growing season";
        return fruitSeason ? "Fruit season" : "Dormant";
    }
}
