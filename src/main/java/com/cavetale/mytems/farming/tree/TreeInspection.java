package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.crop.PlantWater;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import com.cavetale.mytems.farming.tree.FruitTreeProfile.Shape;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.farming.crop.CropTick.MINIMUM_SKY_LIGHT;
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

    List<String> inspect(final PlacedBlock part, final Instant now, final boolean detailed) {
        final Block soil = part.root();
        if (soil == null) return List.of("The tree's root is unavailable.");
        final PersistentDataContainer tag = placements().getTag(soil);
        final Part root = parts.find(soil);
        if (root == null || root.kind() != Kind.SOIL) return List.of("The tree marker is unavailable.");
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final String stage = age < GERMINATION_DAY ? "Seed" : age < FIRST_LOG_DAY ? "Sapling"
            : age < rules.tree().structuralGrowthDays() ? "Young tree"
            : age < rules.tree().bearingAgeDays() ? "Waiting for bearing age" : "Mature tree";
        final List<String> lines = new ArrayList<>();
        lines.add(variety.getDisplayName() + " · " + stage + " · " + age + " growth days");
        if (detailed) {
            lines.add("Structural growth target: day " + rules.tree().structuralGrowthDays()
                      + " · Bearing age: day " + rules.tree().bearingAgeDays());
        }
        variety.getFruiting().inspect(tag, age >= rules.tree().bearingAgeDays(), lines);
        final SeasonCycle.Window current = Farming.seasons().current(now);
        if (current == null) {
            lines.add("Waiting for the authoritative farming season.");
            return lines;
        }
        final Climate climate = Climate.of(soil);
        lines.add("Local growing season: " + rules.tree().growingSeason().describe(climate, rules.tree()::leafySeason));
        lines.add("Fruit season: " + rules.fruit().ripening().describe(climate, rules.tree()::leafySeason));
        final boolean inSeason = rules.tree().canGrow(climate, current.season());
        final boolean fruitSeason = rules.canRipen(climate, current.season());
        final LeafShedding shedding = rules.tree().shedding();
        final String activity;
        if (shedding != null && shedding.active(current.season())) {
            activity = shedding.isBare(current.season()) ? "Bare" : "Shedding leaves";
        } else if (inSeason) {
            activity = fruitSeason ? "Growth and fruit season" : "Growing season";
        } else {
            activity = fruitSeason ? "Fruit season" : "Dormant";
        }
        lines.add(climate.getDisplayName() + " · " + current.season().getDisplayName()
                  + " · " + activity);
        if (age < FIRST_LOG_DAY) {
            final Block above = soil.getRelative(BlockFace.UP);
            final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag)
                && now.isBefore(FarmingKeys.LAST_DRINK.getInstant(tag).plus(PlantWater.drinkInterval(WATERING_DAYS)));
            final boolean watered = soil.getBlockData() instanceof Farmland farmland && farmland.getMoisture() == farmland.getMaximumMoisture();
            lines.add((hydrated ? "Hydrated" : watered ? "Water available" : "Needs water") + " · Skylight "
                      + above.getLightFromSky() + " (needs " + MINIMUM_SKY_LIGHT + ")");
            if (!above.isEmpty()) lines.add("Clear the block above the farmland.");
            if (age == FIRST_LOG_DAY - 1) {
                if (!isFree(above.getRelative(BlockFace.UP))) lines.add("The first leaves need room above the trunk.");
                if (wood.nextRoot(TreeSite.of(root, profile), List.of(root)) == null) lines.add("The first root needs adjacent dirt.");
            }
        } else {
            final TreeSurvey state = new TreeSurvey(parts, profile, root);
            if (state.incomplete) {
                lines.add("Some of the tree is in unloaded chunks.");
                return lines;
            }
            if (detailed) {
                lines.add(state.logs.size() + " logs · " + state.roots.size() + "/" + state.requiredRoots() + " root blocks · "
                          + state.daylitLeaves + "/" + state.requiredLeaves() + " daylit leaves");
            } else if (state.roots.size() < state.requiredRoots()) {
                lines.add("Needs more roots (" + state.roots.size() + "/" + state.requiredRoots() + ").");
            }
            if (!detailed && rules.tree().leafySeason(current.season()) && state.daylitLeaves < state.requiredLeaves()) {
                lines.add("Needs more daylit leaves (" + state.daylitLeaves + "/" + state.requiredLeaves() + ").");
            }
            final TreeSite site = TreeSite.of(root, profile);
            lines.add("Lifetime log growth remaining " + TreeWood.logsRemaining(site, tag) + "/" + site.growth().lifetimeLogLimit());
            if (state.roots.size() < state.requiredRoots() && wood.rootSteps(site, TreeWood.rootParents(root, state)).isEmpty()) {
                lines.add("The roots need more connected dirt.");
            }
            if (profile.shape() == Shape.ARBOR) lines.add(state.vines.size() + " hanging vine segments");
            if (age >= rules.tree().bearingAgeDays()) {
                final int capacity = rules.fruit().capacity(state.sunlitLeaves);
                final String count = state.fruit + "/" + capacity + (profile.shape() == Shape.BANANA ? " bunches" : " fruit");
                final boolean canFruit = fruitSeason && state.healthy() && state.fruit < capacity;
                final int sites = fruit.availableSites(site, state);
                if (!detailed) {
                    lines.add(count);
                    if (state.healthy() && state.fruit < capacity) {
                        if (!canFruit) lines.add("Outside the fruiting season.");
                        else if (sites == 0) lines.add("No room for new fruit.");
                    }
                    return lines;
                }
                lines.add(count + " · " + state.sunlitLeaves + " full-sun leaves · " + sites + " available sites · "
                          + (canFruit && variety.getFruiting().isSatisfied(tag) ? TreeFruit.fruitChance(sites) : 0) + "% hourly fruit chance");
            }
        }
        return lines;
    }
}
