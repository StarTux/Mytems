package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.crop.CropTick;
import com.cavetale.mytems.farming.crop.FarmlandWater;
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
import static com.cavetale.mytems.farming.tree.FruitTree.WATERING;
import static com.cavetale.mytems.farming.tree.FruitTree.isFree;
import static com.cavetale.mytems.farming.tree.FruitTree.leafySeason;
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

    private static boolean missedLeaflessSeason(final Instant since, final Instant now) {
        return Farming.seasons().endedAfter(since, now, window -> !leafySeason(window));
    }

    static boolean completedDay(final PersistentDataContainer tag, final Instant now) {
        if (!FarmingKeys.GROWTH_START.has(tag) || !FarmingKeys.HYDRATED.getBoolean(tag)) return false;
        final Instant due = FarmingKeys.GROWTH_START.getInstant(tag).plus(CropTick.GROWTH_DAY);
        final Instant hydratedUntil = FarmingKeys.LAST_DRINK.getInstant(tag).plus(WATERING.getDrinkInterval());
        return !now.isBefore(due) && !due.isAfter(hydratedUntil);
    }

    void advance(final PlacedBlock placement, final Part root, final Farmland farmland,
                 final int age, final Instant now, final boolean forced) {
        final Block soil = placement.block();
        final Block above = soil.getRelative(BlockFace.UP);
        final Part sapling = parts.find(above);
        final boolean room = above.isEmpty() && (!placements().isMarked(above)
                                                || (sapling != null && root.tree().equals(sapling.tree()) && sapling.kind() == Kind.SAPLING));
        final boolean inSeason = rules.canGrow(Climate.of(soil), Farming.seasons().current(now).season());
        final boolean suitable = inSeason && room && above.getLightFromSky() >= MINIMUM_SKY_LIGHT;
        final PersistentDataContainer tag = placement.getTag();
        final boolean continuousSeason = FarmingKeys.GROWTH_START.has(tag)
            && !missedLeaflessSeason(FarmingKeys.GROWTH_START.getInstant(tag), now);
        final boolean completed = suitable && continuousSeason && completedDay(tag, now);
        final PersistentDataContainer updated = placement.editTag(writable -> {
                final boolean drank = inSeason && FarmlandWater.drink(soil, farmland, writable, now, WATERING, FarmlandWater.isRaining(soil, null));
                final boolean growing = suitable && FarmingKeys.HYDRATED.getBoolean(writable);
                if (growing == FarmingKeys.GROWTH_START.has(writable) && (!growing || (continuousSeason && !drank))) return drank;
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
            if (!site.allows(shoot) || !isFree(shoot) || firstRoot == null) return;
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
                if (nextAge == FIRST_LOG_DAY) writable.set(TreeWood.LOGS_GROWN, PersistentDataType.INTEGER, 1);
                if (hydrated || nextAge == FIRST_LOG_DAY) FarmingKeys.GROWTH_START.setInstant(writable, now);
                return true;
            });
    }
}
