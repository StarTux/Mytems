package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthClock;
import com.cavetale.mytems.farming.crop.PlantWater;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.farming.crop.CropTick.MINIMUM_SKY_LIGHT;
import static com.cavetale.mytems.farming.tree.FruitTree.GERMINATION_DAY;
import static com.cavetale.mytems.farming.tree.FruitTree.WATERING_DAYS;
import static com.cavetale.mytems.farming.tree.FruitTree.isFree;
import static com.cavetale.mytems.farming.tree.FruitTree.placements;
import static com.cavetale.mytems.farming.tree.TreeGrowthRules.FIRST_LOG_DAY;

@RequiredArgsConstructor
final class TreeSapling {
    private final FruitTreeParts parts;
    private final FruitTreeProfile profile;
    private final TreeGrowthRules rules;
    private final TreeRenderers displays;
    private final TreeWood wood;
    private final TreeCanopy canopy;

    static boolean completedDay(final PersistentDataContainer tag, final Instant now) {
        return GrowthClock.due(tag, now) && PlantWater.coversDay(tag, WATERING_DAYS);
    }

    void advance(final PlacedBlock placement, final Part root, final Farmland farmland,
                 final int age, final Instant now, final boolean forced) {
        final Block soil = placement.block();
        final Block above = soil.getRelative(BlockFace.UP);
        final Part sapling = parts.find(above);
        final boolean room = above.isEmpty() && (!placements().isMarked(above)
                                                || (sapling != null && root.tree().equals(sapling.tree()) && sapling.kind() == Kind.SAPLING));
        final Climate climate = Climate.of(soil);
        final boolean inSeason = rules.canGrow(climate, Farming.seasons().current(now).season());
        final boolean suitable = inSeason && room && above.getLightFromSky() >= MINIMUM_SKY_LIGHT;
        final PersistentDataContainer tag = placement.getTag();
        final boolean continuousSeason = FarmingKeys.GROWTH_START.has(tag)
            && !Farming.seasons().endedAfter(FarmingKeys.GROWTH_START.getInstant(tag), now, window -> !rules.canGrow(climate, window));
        final boolean completed = suitable && continuousSeason && completedDay(tag, now);
        final Instant through = completed && !forced ? GrowthClock.advance(tag, now) : now;
        final PersistentDataContainer updated = placement.editTag(writable -> {
                final PlantWater.DrinkResult drink = inSeason
                    ? PlantWater.drink(soil, farmland, writable, through, now, WATERING_DAYS, PlantWater.isRaining(soil, null))
                    : PlantWater.DrinkResult.UNCHANGED;
                final boolean drank = drink == PlantWater.DrinkResult.DRANK;
                final boolean growing = suitable && FarmingKeys.HYDRATED.getBoolean(writable);
                if (growing == FarmingKeys.GROWTH_START.has(writable) && (!growing || (continuousSeason && !drank))) {
                    return drink != PlantWater.DrinkResult.UNCHANGED;
                }
                if (growing) FarmingKeys.GROWTH_START.setInstant(writable, now);
                else FarmingKeys.GROWTH_START.remove(writable);
                return true;
            });
        final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(updated);
        if (!completed && !(forced && suitable && hydrated)) return;
        final int nextAge = age + 1;
        if (nextAge == FIRST_LOG_DAY) {
            final TreeSite site = TreeSite.of(root, profile);
            final Block shoot = above.getRelative(BlockFace.UP);
            final GrowthStep firstRoot = wood.nextRoot(site, List.of(root));
            if (!site.allows(shoot) || !isFree(shoot) || firstRoot == null) {
                if (hydrated) {
                    FarmingKeys.GROWTH_START.setInstant(tag, now);
                    placement.save();
                }
                return;
            }
            displays.reconcileSapling(placement, nextAge);
            wood.setLog(soil, soil);
            if (sapling != null) parts.replace(sapling, Kind.TRUNK);
            else parts.add(above, root, Kind.TRUNK, 0);
            wood.setLog(above, soil);
            canopy.growLeaf(new GrowthStep(parts.find(above), shoot, Kind.TRUNK_SHOOT, 0));
            wood.growRoot(firstRoot);
        } else if (nextAge >= GERMINATION_DAY) {
            if (sapling == null) parts.add(above, root, Kind.SAPLING, 0);
            displays.reconcileSapling(placement, nextAge);
        }
        placement.editTag(writable -> {
                FarmingKeys.AGE.setInt(writable, nextAge);
                if (nextAge == FIRST_LOG_DAY) {
                    writable.set(TreeWood.LOGS_GROWN, PersistentDataType.INTEGER, 1);
                    FarmingKeys.HYDRATED.remove(writable);
                    FarmingKeys.LAST_DRINK.remove(writable);
                    FarmingKeys.NO_WATER_RESERVE.remove(writable);
                }
                if (hydrated || nextAge == FIRST_LOG_DAY) FarmingKeys.GROWTH_START.setInstant(writable, through);
                return true;
            });
    }
}
