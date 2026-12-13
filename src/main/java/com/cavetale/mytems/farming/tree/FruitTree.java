package com.cavetale.mytems.farming.tree;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockRenderers;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.CropTick;
import com.cavetale.mytems.farming.FarmlandWater;
import com.cavetale.mytems.farming.GrowthLock;
import com.cavetale.mytems.farming.GrowthTestable;
import com.cavetale.mytems.farming.PlantModel;
import com.cavetale.mytems.farming.PlantSegments;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.WateringNeed;
import com.cavetale.mytems.farming.season.Season;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import com.cavetale.mytems.farming.tree.FruitTreeProfile.Shape;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.bukkit.Axis;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Cocoa;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import static com.cavetale.mytems.MytemsPlugin.plugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.FRUIT;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.key;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.loaded;
import static com.cavetale.mytems.farming.CropTick.MINIMUM_SKY_LIGHT;

/** An orchard tree with independently owned roots, wood, foliage, and fruit. */
@RequiredArgsConstructor
public final class FruitTree implements GrowthTestable, PlantSegments.Grower {
    private static final int GERMINATION_DAY = 3;
    private static final int FIRST_LOG_DAY = 14;
    private static final Duration LEAF_DROP_INTERVAL = Duration.ofHours(1);
    private static final int FALL_LEAVES_PER_TICK = 8;
    private static final WateringNeed WATERING = WateringNeed.MODERATE;
    private static final List<BlockFace> FACES = List.of(BlockFace.DOWN, BlockFace.UP, BlockFace.NORTH,
                                                        BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST);
    private static final List<BlockFace> HORIZONTAL = FACES.subList(2, 6);
    private static final long BREAK_LAYER_TICKS = 2L;
    private static final NamespacedKey PENDING_BREAK = key("pending_tree_break");
    private static final NamespacedKey DENIED = key("orchard_denied");
    private static final NamespacedKey LOGS_GROWN = key("orchard_logs_grown");
    private static final NamespacedKey BRANCH_MISSES = key("orchard_branch_misses");
    private static final NamespacedKey BRANCH_TRIED = key("orchard_branch_tried");
    private static final NamespacedKey LEAF_GROWN_AT = key("leaf_grown_at");
    private static final NamespacedKey LAST_LEAF_DROP = key("last_leaf_drop");

    private final PlantVariety variety;
    private final FruitTreeRules rules;
    private final FruitTreeProfile profile;
    private BlockType blockType;
    private FruitTreeParts parts;

    public void register(final BlockRegistry registry) {
        blockType = registry.register(variety.getHarvestItem().getId(), this, BlockType.EditPolicy.PROTECT_EXCEPT_BREAK);
        parts = new FruitTreeParts(registry.getPlacements(), blockType);
    }

    public String plant(final Player player, final Block soil, final Instant now) {
        if (soil.getType() != Material.FARMLAND || placements().isMarked(soil)) return "Plant on empty farmland.";
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) return "Waiting for the authoritative farming season.";
        if (!rules.tree().planting().allows(Climate.of(soil), season.season())) return "It is outside the planting season.";
        if (!soil.getChunk().isEntitiesLoaded() || !isFree(soil.getRelative(BlockFace.UP))) return "Leave space above the farmland.";
        if (soil.getRelative(BlockFace.UP).getLightFromSky() < MINIMUM_SKY_LIGHT) return "Tree seeds need daylight.";
        if (soil.getY() + 2 >= soil.getWorld().getMaxHeight()) return "The sapling needs more vertical room.";
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, soil)
            || !PlayerBlockAbilityQuery.Action.BUILD.query(player, soil.getRelative(0, 1, 0))
            || !PlayerBlockAbilityQuery.Action.BUILD.query(player, soil.getRelative(0, 2, 0))) {
            return "The sapling would grow into a protected plot.";
        }
        final String tree = UUID.randomUUID().toString();
        final FruitTreeGrowth growth = FruitTreeGrowth.of(tree, profile);
        // Core checks permissions for the planting player. Save the result for later ticks,
        // which also run when that player is offline.
        final BitSet denied = new BitSet();
        final int radius = FruitTreeGrowth.RADIUS;
        for (int dy = -FruitTreeGrowth.DEPTH; dy <= growth.height() + 5; dy += 1) {
            if (soil.getY() + dy < soil.getWorld().getMinHeight() || soil.getY() + dy >= soil.getWorld().getMaxHeight()) continue;
            for (int dx = -radius; dx <= radius; dx += 1) {
                for (int dz = -radius; dz <= radius; dz += 1) {
                    final int index = growth.siteIndex(dx, dy, dz);
                    if (index >= 0 && !PlayerBlockAbilityQuery.Action.BUILD.query(player, soil.getRelative(dx, dy, dz))) {
                        denied.set(index);
                    }
                }
            }
        }
        parts.plant(soil, tree);
        placements().editTag(soil, tag -> {
                tag.set(DENIED, PersistentDataType.BYTE_ARRAY, denied.toByteArray());
                return true;
            });
        return null;
    }

    @Override
    public Duration tick(final PlacedBlock placement, final Instant now) {
        advance(placement, now, false);
        return Duration.ofMinutes(5);
    }

    @Override
    public void cheatGrowth(final PlacedBlock placement, final Instant now) {
        advance(placement, now, true);
    }

    private void advance(final PlacedBlock placement, final Instant now, final boolean forced) {
        final Block soil = placement.block();
        if (!soil.getChunk().isEntitiesLoaded() || Farming.seasons().current(now) == null) return;
        final PersistentDataContainer tag = placement.getTag();
        final Part root = parts.find(soil);
        if (root == null || root.kind() != Kind.SOIL || FarmingKeys.LOCKED.getBoolean(tag)) return;
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        if (age < FIRST_LOG_DAY && soil.getBlockData() instanceof Farmland farmland) {
            advanceSeedling(placement, root, farmland, age, now, forced);
        } else if (age >= FIRST_LOG_DAY && (soil.getType() == profile.log() || soil.getType() == Material.DIRT)) {
            final SeasonWindow season = Farming.seasons().current(now).season();
            if (!leafySeason(season)) {
                if (!profile.evergreen()) advanceLeafDrop(root, tag, now, forced);
            } else if (rules.tree().planting().allows(Climate.of(soil), season)
                       && (forced || !now.isBefore(FarmingKeys.GROWTH_START.getInstant(tag).plus(CropTick.GROWTH_DAY)))) {
                if (soil.getType() == Material.DIRT) setLog(soil, soil);
                advanceWood(root, tag, age, now);
            }
        } else {
            removeSubtree(root, soil);
        }
    }

    private boolean growingSeason(final Block soil, final Instant now) {
        final SeasonWindow window = Farming.seasons().current(now).season();
        return leafySeason(window) && rules.tree().planting().allows(Climate.of(soil), window);
    }

    private static boolean leafySeason(final SeasonWindow window) {
        return window.getSeason() != Season.WINTER && window != SeasonWindow.LATE_FALL;
    }

    private static boolean missedLeaflessSeason(final Instant since, final Instant now) {
        return Farming.seasons().endedAfter(since, now, window -> !leafySeason(window));
    }

    private void advanceSeedling(final PlacedBlock placement, final Part root, final Farmland farmland,
                                 final int age, final Instant now, final boolean forced) {
        final Block soil = placement.block();
        final Block above = soil.getRelative(BlockFace.UP);
        final Part sapling = parts.find(above);
        final boolean room = above.isEmpty() && (!placements().isMarked(above)
                                                || (sapling != null && root.tree().equals(sapling.tree()) && sapling.kind() == Kind.SAPLING));
        final boolean inSeason = growingSeason(soil, now);
        final boolean suitable = inSeason && room && above.getLightFromSky() >= MINIMUM_SKY_LIGHT;
        final PersistentDataContainer tag = placement.getTag();
        final Instant started = FarmingKeys.GROWTH_START.getInstant(tag);
        final Instant due = started.plus(CropTick.GROWTH_DAY);
        final boolean continuousSeason = !missedLeaflessSeason(started, now);
        final boolean completed = suitable && continuousSeason && FarmingKeys.HYDRATED.getBoolean(tag)
            && !now.isBefore(due) && !due.isAfter(FarmingKeys.LAST_DRINK.getInstant(tag).plus(WATERING.getDrinkInterval()));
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
            final Site site = new Site(root, updated, profile);
            final Block shoot = above.getRelative(BlockFace.UP);
            final GrowthStep firstRoot = nextRoot(site, List.of(root));
            if (!site.allows(shoot) || !isFree(shoot) || firstRoot == null) return;
            reconcileSapling(placement, nextAge);
            setLog(soil, soil);
            if (sapling != null) parts.replace(sapling, Kind.TRUNK);
            else parts.add(above, root, Kind.TRUNK, 0);
            setLog(above, soil);
            growLeaf(new GrowthStep(parts.find(above), shoot, Kind.TRUNK_SHOOT, 0), now);
            growRoot(firstRoot);
        } else if (nextAge >= GERMINATION_DAY) {
            if (sapling == null) parts.add(above, root, Kind.SAPLING, 0);
            reconcileSapling(placement, nextAge);
        }
        placement.editTag(writable -> {
                FarmingKeys.AGE.setInt(writable, nextAge);
                if (nextAge == FIRST_LOG_DAY) writable.set(LOGS_GROWN, PersistentDataType.INTEGER, 1);
                if (hydrated || nextAge == FIRST_LOG_DAY) FarmingKeys.GROWTH_START.setInstant(writable, now);
                return true;
            });
    }

    private ItemStack saplingItem(final int age) {
        final List<PlantModel> models = variety.getSaplingModels();
        final int index = (age - GERMINATION_DAY) * models.size() / (FIRST_LOG_DAY - GERMINATION_DAY);
        final ItemStack item = new ItemStack(Material.SHORT_GRASS);
        item.setData(DataComponentTypes.ITEM_MODEL, models.get(index).getNamespacedKey());
        return item;
    }

    private record Site(Part root, FruitTreeGrowth growth, BitSet denied) {
        Site(final Part root, final PersistentDataContainer tag, final FruitTreeProfile profile) {
            this(root, FruitTreeGrowth.of(root.tree(), profile),
                 BitSet.valueOf(tag.getOrDefault(DENIED, PersistentDataType.BYTE_ARRAY, new byte[0])));
        }

        boolean allows(final Block block) {
            final int index = growth.siteIndex(root.block(), block);
            return index >= 0 && !denied.get(index) && loaded(block)
                && block.getY() >= block.getWorld().getMinHeight() && block.getY() < block.getWorld().getMaxHeight();
        }
    }

    private record GrowthStep(Part parent, Block block, Kind kind, int remaining) { }

    private static final class TreeState {
        private final List<Part> logs = new ArrayList<>();
        private final List<Part> roots = new ArrayList<>();
        private final List<Part> leaves = new ArrayList<>();
        private final List<Part> vines = new ArrayList<>();
        private final List<Part> shoots = new ArrayList<>();
        private boolean incomplete;
        private int daylitLeaves;
        private int sunlitLeaves;
        private int fruit;

        int requiredRoots() {
            return 1 + logs.size() / 12;
        }

        int requiredLeaves() {
            return 1 + logs.size() / 8;
        }

        boolean healthy() {
            return !incomplete && roots.size() >= requiredRoots() && daylitLeaves >= requiredLeaves();
        }
    }

    private TreeState survey(final Part root) {
        final TreeState state = new TreeState();
        surveyChildren(root, state);
        return state;
    }

    private void surveyChildren(final Part parent, final TreeState state) {
        final FruitTreeParts.Children children = parts.children(parent, false);
        state.incomplete |= children.incomplete();
        for (Part part : children.parts()) {
            if (part.block().getType() != material(part.kind())) continue;
            switch (part.kind()) {
            case TRUNK, BRANCH -> state.logs.add(part);
            case ROOT, ROOT_LOG -> state.roots.add(part);
            case VINE_TIP, VINE_BUD, VINE -> state.vines.add(part);
            case LEAF -> state.leaves.add(part);
            case TRUNK_SHOOT, BRANCH_SHOOT -> state.shoots.add(part);
            default -> { }
            }
            if (part.block().getType() == profile.leaves() && part.block().getLightFromSky() >= MINIMUM_SKY_LIGHT) {
                state.daylitLeaves += 1;
            }
            if (part.kind() == Kind.LEAF && part.block().getRelative(BlockFace.UP).getLightFromSky() == 15) {
                state.sunlitLeaves += 1;
            }
            if ((part.kind() == Kind.LEAF || part.kind() == Kind.POD || part.kind() == Kind.VINE) && part.fruit() > 0) state.fruit += 1;
            surveyChildren(part, state);
        }
    }

    private Material material(final Kind kind) {
        return switch (kind) {
        case SOIL -> profile.log();
        case SAPLING, VINE_TIP, VINE_BUD, VINE -> Material.AIR;
        case ROOT -> Material.ROOTED_DIRT;
        case ROOT_LOG, TRUNK, BRANCH -> profile.log();
        case TRUNK_SHOOT, BRANCH_SHOOT, LEAF -> profile.leaves();
        case POD -> Material.COCOA;
        };
    }

    private static List<Part> rootParents(final Part root, final TreeState state) {
        final List<Part> parents = new ArrayList<>(state.roots);
        parents.add(root);
        return parents;
    }

    private List<GrowthStep> rootSteps(final Site site, final List<Part> parents) {
        final List<GrowthStep> steps = new ArrayList<>();
        for (Part parent : parents) {
            if (parent.kind() != Kind.SOIL && Integer.bitCount(parent.children()) >= 2) continue;
            for (BlockFace face : FACES) {
                if (face == BlockFace.UP) continue;
                final Block block = parent.block().getRelative(face);
                if (!site.allows(block) || placements().isMarked(block)) continue;
                final Material material = block.getType();
                if ((profile.shape() == Shape.PALM && (material == Material.SAND || material == Material.RED_SAND))
                    || Tag.DIRT.isTagged(material) || switch (material) {
                    case GRASS_BLOCK, PODZOL, MYCELIUM, MUD -> true;
                    default -> false;
                    }) {
                    final GrowthStep step = new GrowthStep(parent, block, Kind.ROOT, 0);
                    steps.add(step);
                    if (face == BlockFace.DOWN) steps.add(step);
                }
            }
        }
        return steps;
    }

    private GrowthStep nextRoot(final Site site, final List<Part> parents) {
        return choose(rootSteps(site, parents));
    }

    private void growRoot(final GrowthStep step) {
        parts.add(step.block(), step.parent(), Kind.ROOT, 0);
        step.block().setType(Material.ROOTED_DIRT, false);
    }

    private static boolean missedWinter(final Instant since, final Instant now) {
        return Farming.seasons().endedAfter(since, now, window -> window.getSeason() == Season.WINTER);
    }

    private void advanceLeafDrop(final Part root, final PersistentDataContainer tag, final Instant now, final boolean forced) {
        final SeasonCycle.Window season = Farming.seasons().current(now);
        final Instant lastDrop = Instant.ofEpochMilli(tag.getOrDefault(LAST_LEAF_DROP, PersistentDataType.LONG, 0L));
        final boolean gradual = season.season() == SeasonWindow.LATE_FALL;
        final boolean enteringDormancy = !FarmingKeys.HIBERNATING.getBoolean(tag);
        if (!forced && !lastDrop.isBefore(season.startsAt()) && (gradual || !enteringDormancy)
            && now.isBefore(lastDrop.plus(LEAF_DROP_INTERVAL))) return;
        final TreeState state = survey(root);
        if (gradual) {
            int removed = 0;
            for (final Part vine : state.vines.reversed()) {
                removePart(vine, null);
                if (++removed == FALL_LEAVES_PER_TICK) break;
            }
            for (Part leaf : state.leaves.reversed()) {
                if (removed >= FALL_LEAVES_PER_TICK) break;
                final FruitTreeParts.Children children = parts.children(leaf, false);
                if (children.incomplete() || !children.parts().isEmpty()) continue;
                removePart(leaf, null);
                removed += 1;
                if (removed == FALL_LEAVES_PER_TICK) break;
            }
        } else {
            shedCanopy(state);
        }
        placements().editTag(root.block(), writable -> {
                writable.set(LAST_LEAF_DROP, PersistentDataType.LONG, now.toEpochMilli());
                FarmingKeys.HIBERNATING.setBoolean(writable, !gradual);
                return true;
            });
    }

    private void shedCanopy(final TreeState state) {
        for (final Part vine : state.vines.reversed()) removePart(vine, null);
        for (Part leaf : state.leaves.reversed()) removePart(leaf, null);
        for (Part shoot : state.shoots) removePart(shoot, null);
    }

    boolean isMature(final Block soil, final PersistentDataContainer tag) {
        return soil.getType() == profile.log() && FarmingKeys.AGE.getInt(tag, 0) >= rules.tree().maturationDays();
    }

    private boolean hasFruitPoints(final PersistentDataContainer tag) {
        return variety != PlantVariety.BLUESHELL_BANANA || BlueshellBanana.points(tag) >= BlueshellBanana.COST;
    }

    private void advanceWood(final Part root, final PersistentDataContainer tag, final int age, final Instant now) {
        final Block soil = root.block();
        final boolean missedDormancy = !profile.evergreen() && missedWinter(FarmingKeys.GROWTH_START.getInstant(tag), now);
        TreeState state = survey(root);
        for (Part part : state.roots) {
            if (part.kind() != Kind.ROOT_LOG) continue;
            parts.replace(part, Kind.ROOT);
            part.block().setType(Material.ROOTED_DIRT, false);
        }
        if (missedDormancy) {
            shedCanopy(state);
            state = survey(parts.find(soil));
        }

        final int top = state.logs.stream().mapToInt(log -> log.block().getY()).max().orElse(soil.getY());
        final int crownFloor = soil.getY() + Math.max(1, (top - soil.getY() + 1) / 2);
        // Temporary foliage supports a young trunk. Shed it as the living crown rises.
        if (profile.shape() == Shape.BRANCHING && !state.incomplete) {
            boolean shed = false;
            for (Part leaf : state.leaves) {
                if (leaf.block().getY() >= crownFloor || parts.find(leaf.block()) == null) continue;
                removeSubtree(leaf, null);
                shed = true;
            }
            if (shed) state = survey(parts.find(soil));
        }
        final Site site = new Site(root, tag, profile);
        if (state.roots.size() < site.growth().roots()) {
            final GrowthStep step = nextRoot(site, rootParents(parts.find(soil), state));
            if (step != null) growRoot(step);
        }
        if (profile.shape() == Shape.ARBOR) {
            growArbor(site, state, now);
        } else if (profile.shape() != Shape.BRANCHING) {
            final Part tip = trunkTip(state);
            if (tip != null) growTipCrown(site, tip, now);
        } else {
            growCanopy(site, state, crownFloor, top, now);
        }

        // Older trees have no history. Only initialize from a complete survey.
        if (!state.incomplete && !tag.has(LOGS_GROWN)) {
            tag.set(LOGS_GROWN, PersistentDataType.INTEGER, state.logs.size());
        }
        int nextAge = age;
        if (state.healthy()) {
            final int maturity = rules.tree().maturationDays();
            nextAge = Math.min(age + 1, maturity);
            final int target = 1 + (nextAge - FIRST_LOG_DAY) * (site.growth().logs() - 1) / (maturity - FIRST_LOG_DAY);
            if (state.logs.size() < target && logsRemaining(site, state, tag) > 0) growWood(site, state, tag, now);
            if (profile.shape() == Shape.ARBOR && top == soil.getY() + site.growth().height()) {
                growVines(site, state);
            }
            if (age >= maturity && hasFruitPoints(tag) && state.fruit < rules.fruit().capacity(state.sunlitLeaves)
                && rules.fruit().ripening().allows(Climate.of(soil), Farming.seasons().current(now).season())) {
                final List<FruitSite> sites = fruitSites(site, state);
                if (ThreadLocalRandom.current().nextInt(100) < fruitChance(sites.size())) {
                    final int amount = profile.shape() == Shape.BANANA ? ThreadLocalRandom.current().nextInt(3, 6) : 1;
                    if (placeFruit(choose(sites), amount) && variety == PlantVariety.BLUESHELL_BANANA) {
                        BlueshellBanana.spend(soil);
                    }
                }
            }
        }
        saveGrowth(soil, nextAge, now);
    }

    private static int logsRemaining(final Site site, final TreeState state, final PersistentDataContainer tag) {
        final int grown = tag.getOrDefault(LOGS_GROWN, PersistentDataType.INTEGER, state.logs.size());
        return Math.max(0, site.growth().lifetimeLogLimit() - grown);
    }

    private void growWood(final Site site, final TreeState state, final PersistentDataContainer tag, final Instant now) {
        if (!state.shoots.isEmpty()) {
            final Part shoot = state.shoots.getFirst();
            parts.replace(shoot, shoot.kind() == Kind.TRUNK_SHOOT ? Kind.TRUNK : Kind.BRANCH);
            if (shoot.kind() == Kind.BRANCH_SHOOT) {
                final Part parent = parts.find(shoot.parent());
                if (parent.kind() == Kind.TRUNK) saveBranchRoll(site.root().block(), parent.block(), 0);
            }
            setLog(shoot.block(), shoot.parent());
            tag.set(LOGS_GROWN, PersistentDataType.INTEGER, tag.get(LOGS_GROWN, PersistentDataType.INTEGER) + 1);
            if (profile.shape() == Shape.ARBOR && shoot.kind() == Kind.TRUNK_SHOOT) {
                for (final Part child : parts.children(parts.find(shoot.parent()), false).parts()) {
                    if (child.kind() == Kind.LEAF) removeSubtree(child, null);
                }
            } else if (profile.shape() == Shape.PALM || profile.shape() == Shape.BANANA) {
                // A taller trunk carries its crown up with it.
                final Part previousTip = parts.find(shoot.parent());
                for (Part child : parts.children(previousTip, false).parts()) {
                    if (child.kind() == Kind.LEAF) removeSubtree(child, null);
                }
                growTipCrown(site, parts.find(shoot.block()), now);
            }
            return;
        }

        final Block soil = site.root().block();
        final Part tip = trunkTip(state);
        if (tip == null) {
            final Block base = soil.getRelative(BlockFace.UP);
            if (woodRoom(site, base)) growShoot(new GrowthStep(site.root(), base, Kind.TRUNK_SHOOT, 0), now);
            return;
        }

        final Block above = tip.block().getRelative(BlockFace.UP);
        final boolean canRise = above.getY() - soil.getY() <= site.growth().height() && woodRoom(site, above);
        if (profile.shape() != Shape.BRANCHING) {
            if (canRise) {
                growShoot(new GrowthStep(tip, above, Kind.TRUNK_SHOOT, 0), now);
            } else if (profile.shape() == Shape.ARBOR && tip.block().getY() == soil.getY() + site.growth().height()) {
                growArborBranch(site, state, tip, now);
            }
            return;
        }

        final GrowthStep newBranch = tryBranch(site, tip);
        if (newBranch != null) {
            growShoot(newBranch, now);
            return;
        }
        final Set<Block> extended = new HashSet<>();
        for (Part log : state.logs) {
            if (log.kind() == Kind.BRANCH) extended.add(log.parent());
        }
        final List<GrowthStep> limbs = new ArrayList<>();
        for (Part branch : state.logs) {
            if (branch.kind() != Kind.BRANCH || branch.remaining() == 0 || extended.contains(branch.block())) continue;
            final GrowthStep step = extendBranch(site, branch);
            if (step != null) limbs.add(step);
        }

        if (canRise && (limbs.isEmpty() || ThreadLocalRandom.current().nextBoolean())) {
            growShoot(new GrowthStep(tip, above, Kind.TRUNK_SHOOT, 0), now);
        } else if (!limbs.isEmpty()) {
            growShoot(choose(limbs), now);
        }
    }

    private void growArbor(final Site site, final TreeState state, final Instant now) {
        final Part tip = trunkTip(state);
        if (tip == null) return;
        final List<GrowthStep> leaves = new ArrayList<>();
        for (final Part log : state.logs) {
            if (log.block().getY() != tip.block().getY()) continue;
            for (int dx = -1; dx <= 1; dx += 1) {
                for (int dz = -1; dz <= 1; dz += 1) {
                    final Block target = log.block().getRelative(dx, 1, dz);
                    if (site.allows(target) && isFree(target)) {
                        leaves.add(new GrowthStep(log, target, Kind.LEAF, 0));
                    }
                }
            }
        }
        Collections.shuffle(leaves);
        int added = 0;
        for (final GrowthStep leaf : leaves) {
            if (!isFree(leaf.block())) continue;
            growLeaf(leaf, now);
            if (++added == 4) break;
        }
    }

    private void growArborBranch(final Site site, final TreeState state, final Part tip, final Instant now) {
        final List<GrowthStep> steps = new ArrayList<>();
        for (final BlockFace face : HORIZONTAL) {
            Part parent = tip;
            for (int length = 1; length <= profile.limbLength(); length += 1) {
                final Block target = parent.block().getRelative(face);
                if (!site.allows(target)) break;
                if (isFree(target)) {
                    steps.add(new GrowthStep(parent, target, Kind.BRANCH_SHOOT, 0));
                    break;
                }
                final Part branch = parts.find(target);
                if (branch == null || branch.kind() != Kind.BRANCH || !branch.tree().equals(tip.tree())
                    || !parent.block().equals(branch.parent())) break;
                parent = branch;
            }
        }
        if (!steps.isEmpty()) growShoot(choose(steps), now);
    }

    private void growVines(final Site site, final TreeState state) {
        final Block soil = site.root().block();
        final List<Part> tips = new ArrayList<>();
        int count = 0;
        for (final Part vine : state.vines) {
            if (vine.children() != 0) continue;
            count += 1;
            if (!vine.block().getChunk().isEntitiesLoaded()) continue;
            if (vine.kind() == Kind.VINE_TIP || (vine.remaining() > 0 && vineRoom(site, vine.block()))) tips.add(vine);
        }
        if (!tips.isEmpty()) {
            final Part tip = choose(tips);
            if (tip.kind() == Kind.VINE_TIP) {
                parts.replace(tip, Kind.VINE_BUD);
            } else {
                final Block below = tip.block().getRelative(BlockFace.DOWN);
                parts.add(below, tip, Kind.VINE_TIP, tip.remaining() - 1);
                parts.replace(tip, Kind.VINE);
                renderVine(below);
            }
            renderVine(tip.block());
            return;
        }
        if (count >= Math.min(7, state.leaves.size() / 4)) return;
        final List<Part> supports = new ArrayList<>();
        for (final Part leaf : state.leaves) {
            final Block block = leaf.block();
            // Reserve the axes for extending wooden arms.
            if (block.getX() == soil.getX() || block.getZ() == soil.getZ()) continue;
            if (vineRoom(site, block) && vineRoom(site, block.getRelative(BlockFace.DOWN))) supports.add(leaf);
        }
        if (supports.isEmpty()) return;
        final Part leaf = choose(supports);
        final Block below = leaf.block().getRelative(BlockFace.DOWN);
        parts.add(below, leaf, Kind.VINE_TIP, ThreadLocalRandom.current().nextInt(1, 4));
        renderVine(below);
    }

    private boolean vineRoom(final Site site, final Block parent) {
        final Block below = parent.getRelative(BlockFace.DOWN);
        final Block gap = below.getRelative(BlockFace.DOWN);
        return gap.getY() > site.root().block().getY() && site.allows(below)
            && below.getChunk().isEntitiesLoaded() && isFree(below) && isFree(gap);
    }

    private PlantModel vineModel(final Part part) {
        final boolean gold = variety == PlantVariety.GOLD_KIWI;
        return switch (part.kind()) {
        case VINE_TIP -> gold ? PlantModel.GOLD_KIWI_1 : PlantModel.KIWI_1;
        case VINE_BUD -> gold ? PlantModel.GOLD_KIWI_2 : PlantModel.KIWI_2;
        case VINE -> part.fruit() > 0
            ? (gold ? PlantModel.GOLD_KIWI_4 : PlantModel.KIWI_4)
            : (gold ? PlantModel.GOLD_KIWI_3 : PlantModel.KIWI_3);
        default -> throw new IllegalArgumentException("Invalid vine segment");
        };
    }

    private void renderVine(final Block block) {
        PlantSegments.render(placements().findAt(block), vineModel(parts.find(block)));
    }

    @Override
    public void useSegment(final Player player, final PlacedBlock placement, final boolean prune) {
        final Block block = placement.block();
        final Part part = parts.find(block);
        if (part == null || !part.kind().isVine() || !block.getChunk().isEntitiesLoaded()
            || !PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) return;
        if (prune) {
            removeSubtree(part, null);
        } else if (part.fruit() > 0 && !GrowthLock.isLocked(placement)) {
            placements().editTag(block, tag -> {
                    tag.remove(FRUIT);
                    return true;
                });
            renderVine(block);
            dropFruit(block, part.fruit());
        }
    }

    private static Part trunkTip(final TreeState state) {
        return state.logs.stream().filter(part -> part.kind() == Kind.TRUNK)
            .max(Comparator.comparingInt(part -> part.block().getY())).orElse(null);
    }

    private GrowthStep tryBranch(final Site site, final Part tip) {
        if (tip.block().getY() - site.root().block().getY() < 3 || placements().getTag(tip.block()).has(BRANCH_TRIED)) return null;
        final List<Block> options = new ArrayList<>();
        for (BlockFace face : HORIZONTAL) {
            final Block side = tip.block().getRelative(face);
            if (woodRoom(site, side)) options.add(side);
            final Block aboveSide = side.getRelative(BlockFace.UP);
            if (woodRoom(site, aboveSide)) options.add(aboveSide);
        }
        if (options.isEmpty()) return null;

        final Block soil = site.root().block();
        final int misses = placements().getTag(soil).getOrDefault(BRANCH_MISSES, PersistentDataType.INTEGER, 0);
        final ThreadLocalRandom random = ThreadLocalRandom.current();
        final boolean success = random.nextInt(100) < FruitTreeGrowth.branchChance(misses);
        if (!success) saveBranchRoll(soil, tip.block(), Math.min(2, misses + 1));
        return success ? new GrowthStep(tip, choose(options), Kind.BRANCH_SHOOT, random.nextInt(1, profile.limbLength())) : null;
    }

    private static void saveBranchRoll(final Block soil, final Block trunk, final int misses) {
        placements().editTag(trunk, tag -> {
                tag.set(BRANCH_TRIED, PersistentDataType.BOOLEAN, true);
                return true;
            });
        placements().editTag(soil, tag -> {
                tag.set(BRANCH_MISSES, PersistentDataType.INTEGER, misses);
                return true;
            });
    }

    private GrowthStep extendBranch(final Site site, final Part branch) {
        final Block from = branch.block();
        final int dx = from.getX() - branch.parent().getX();
        final int dz = from.getZ() - branch.parent().getZ();
        final Block straight = from.getRelative(dx, 0, dz);
        final Block rising = straight.getRelative(BlockFace.UP);
        final List<Block> options = new ArrayList<>();
        if (woodRoom(site, straight)) options.add(straight);
        if (woodRoom(site, rising)) options.add(rising);
        for (BlockFace face : HORIZONTAL) {
            if (dx * face.getModX() + dz * face.getModZ() != 0) continue;
            final Block bend = from.getRelative(face).getRelative(BlockFace.UP);
            if (woodRoom(site, bend) && radialDistance(site, bend) > radialDistance(site, from)) options.add(bend);
        }
        final Block next = choose(options);
        return next != null ? new GrowthStep(branch, next, Kind.BRANCH_SHOOT, branch.remaining() - 1) : null;
    }

    private static int radialDistance(final Site site, final Block block) {
        final Block soil = site.root().block();
        return Math.abs(block.getX() - soil.getX()) + Math.abs(block.getZ() - soil.getZ());
    }

    private boolean woodRoom(final Site site, final Block block) {
        if (!site.allows(block)) return false;
        if (isFree(block)) return true;
        final Part leaf = parts.find(block);
        return leaf != null && leaf.kind() == Kind.LEAF && leaf.tree().equals(site.root().tree())
            && block.getType() == profile.leaves();
    }

    private void growShoot(final GrowthStep step, final Instant now) {
        final Part leaf = parts.find(step.block());
        if (leaf != null) removeSubtree(leaf, null);
        growLeaf(step, now);
    }

    private void growTipCrown(final Site site, final Part tip, final Instant now) {
        int added = 0;
        final List<List<Vec3i>> paths = switch (profile.shape()) {
        case PALM -> PalmCrown.fronds(profile.limbLength(), tip.tree());
        case BANANA -> BananaCrown.blades(profile.limbLength(), tip.tree());
        case BRANCHING, ARBOR -> throw new IllegalStateException("Branching trees grow foliage from their limbs");
        };
        for (List<Vec3i> path : paths) {
            Part parent = tip;
            for (Vec3i offset : path) {
                final Block target = tip.block().getRelative(offset.x, offset.y, offset.z);
                if (target.getY() <= site.root().block().getY() || !site.allows(target)) break;
                if (isFree(target)) {
                    growLeaf(new GrowthStep(parent, target, Kind.LEAF, 0), now);
                    added += 1;
                    if (added == 4) return;
                    break;
                }
                final Part existing = parts.find(target);
                if (existing == null || existing.kind() != Kind.LEAF || target.getType() != profile.leaves()
                    || !tip.tree().equals(existing.tree()) || !parent.block().equals(existing.parent())) break;
                parent = existing;
            }
        }
    }

    private void growCanopy(final Site site, final TreeState state, final int floor, final int top, final Instant now) {
        // Give each height its own share. Older, lower limbs cannot spend the
        // new leader's foliage allowance before that leader has grown.
        final int layers = top + 3 - floor;
        if (layers <= 0) return;
        final int[] room = new int[layers];
        final int budget = state.logs.size() * 5 + 6;
        for (int i = 0; i < layers; i += 1) {
            final double height = (i + 0.5) / layers;
            room[i] = Math.max(1, (int) Math.round(budget * 6 * height * (1 - height) / layers));
        }
        for (Part leaf : state.leaves) {
            final int i = leaf.block().getY() - floor;
            if (i >= 0 && i < layers) room[i] -= 1;
        }
        final List<GrowthStep> options = new ArrayList<>();
        for (Part log : state.logs) {
            if (log.block().getY() >= floor && (log.kind() == Kind.BRANCH || log.block().getY() >= top - 2)) {
                leafSteps(site, log, 2, options, floor, room);
            }
        }
        for (Part leaf : state.leaves) {
            if (leaf.remaining() > 0) leafSteps(site, leaf, leaf.remaining() - 1, options, floor, room);
        }
        Collections.shuffle(options);
        int added = 0;
        for (GrowthStep step : options) {
            final int i = step.block().getY() - floor;
            if (room[i] <= 0 || !isFree(step.block())) continue;
            growLeaf(step, now);
            room[i] -= 1;
            added += 1;
            if (added == 4) return;
        }
    }

    private void leafSteps(final Site site, final Part parent, final int remaining, final List<GrowthStep> options,
                           final int floor, final int[] room) {
        for (BlockFace face : FACES) {
            final Block block = parent.block().getRelative(face);
            final int i = block.getY() - floor;
            if (i < 0 || i >= room.length || room[i] <= 0 || !site.allows(block) || !isFree(block)) continue;
            final Block above = block.getRelative(BlockFace.UP);
            if (above.getType() == profile.leaves()) {
                final PersistentDataContainer tag = placements().getTag(above);
                if (tag != null && tag.has(FRUIT)) continue;
            }
            options.add(new GrowthStep(parent, block, Kind.LEAF, remaining));
        }
    }

    private void growLeaf(final GrowthStep step, final Instant now) {
        parts.add(step.block(), step.parent(), step.kind(), step.remaining());
        final Leaves data = (Leaves) profile.leaves().createBlockData();
        data.setPersistent(true);
        step.block().setBlockData(data, false);
        placements().editTag(step.block(), tag -> {
                tag.set(LEAF_GROWN_AT, PersistentDataType.LONG, now.toEpochMilli());
                return true;
            });
    }

    private void setLog(final Block block, final Block parent) {
        final Orientable data = (Orientable) profile.log().createBlockData();
        data.setAxis(block.getX() != parent.getX() ? Axis.X : block.getZ() != parent.getZ() ? Axis.Z : Axis.Y);
        block.setBlockData(data, false);
    }

    private static <T> T choose(final List<T> options) {
        return options.isEmpty() ? null : options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }

    private record FruitSite(Block block, Part support) { }

    private List<FruitSite> fruitSites(final Site site, final TreeState state) {
        final List<FruitSite> emptySites = new ArrayList<>();
        if (profile.shape() == Shape.ARBOR) {
            for (final Part vine : state.vines) {
                if (vine.kind() == Kind.VINE && vine.fruit() == 0 && vine.block().getChunk().isEntitiesLoaded()) {
                    emptySites.add(new FruitSite(vine.block(), null));
                }
            }
            return emptySites;
        }
        if (profile.fruitOnWood()) {
            final Set<Block> seen = new HashSet<>();
            for (Part wood : state.logs) {
                for (BlockFace face : HORIZONTAL) {
                    final Block target = wood.block().getRelative(face);
                    if (site.allows(target) && target.getChunk().isEntitiesLoaded() && isFree(target) && seen.add(target)) {
                        emptySites.add(new FruitSite(target, wood));
                    }
                }
            }
            return emptySites;
        }
        final Block soil = site.root().block();
        for (Part leaf : state.leaves) {
            final Block block = leaf.block();
            if (profile.shape() == Shape.PALM && (Math.abs(block.getX() - soil.getX()) > 1 || Math.abs(block.getZ() - soil.getZ()) > 1)) continue;
            if (block.getType() != profile.leaves() || !block.getChunk().isEntitiesLoaded()
                || !block.getRelative(BlockFace.DOWN).isEmpty()) continue;
            final Part current = parts.find(block);
            if (current == null || current.kind() != Kind.LEAF || !current.tree().equals(leaf.tree())) continue;
            if (profile.shape() == Shape.BANANA && (current.parent().getY() != block.getY()
                    || Math.abs(block.getX() - soil.getX()) + Math.abs(block.getZ() - soil.getZ()) != 1)) continue;
            if (current.fruit() == 0) emptySites.add(new FruitSite(block, null));
        }
        return emptySites;
    }

    private static int fruitChance(final int sites) {
        return sites == 0 ? 0 : Math.min(50, 10 + sites);
    }

    private boolean placeFruit(final FruitSite site, final int amount) {
        final Block block = site.block();
        if (site.support() != null) {
            final Cocoa pod = (Cocoa) Material.COCOA.createBlockData();
            pod.setFacing(block.getFace(site.support().block()));
            pod.setAge(pod.getMaximumAge());
            parts.add(block, site.support(), Kind.POD, 0);
            block.setBlockData(pod, false);
        }
        final PersistentDataContainer saved = placements().editTag(block, tag -> {
                tag.set(FRUIT, PersistentDataType.INTEGER, amount);
                return true;
            });
        if (saved == null) return false;
        if (profile.shape() == Shape.ARBOR) {
            renderVine(block);
        } else if (site.support() == null) {
            reconcileDisplay(placements().findAt(block), variety.getHarvestItem().createItemStack(), false);
        }
        block.getWorld().playSound(fruitLocation(block), Sound.ENTITY_ITEM_PICKUP, SoundCategory.MASTER, 0.4f, 1.4f);
        return true;
    }

    @Override
    public void onUnhandledRightClick(final PlayerInteractEvent event, final PlacedBlock placement) {
        final Block block = placement.block();
        final Material fruitBlock = profile.fruitOnWood() ? Material.COCOA : profile.leaves();
        if (block.getType() != fruitBlock || !block.getChunk().isEntitiesLoaded()) return;
        final int amount = fruitAmount(block);
        if (amount < 1 || GrowthLock.isLocked(placement) || !PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), block)) return;
        if (profile.fruitOnWood()) {
            final Part pod = parts.find(block);
            if (pod == null || pod.kind() != Kind.POD) return;
            removePart(pod, null);
        } else {
            placements().editTag(block, writable -> {
                    writable.remove(FRUIT);
                    return true;
                });
            reconcileDisplay(placement, null, false);
        }
        dropFruit(block, amount);
        event.setCancelled(true);
    }

    private static int fruitAmount(final Block block) {
        final PersistentDataContainer tag = placements().getTag(block);
        return tag != null ? tag.getOrDefault(FRUIT, PersistentDataType.INTEGER, 0) : 0;
    }

    private void dropFruit(final Block block, final int amount) {
        final Location drop = fruitLocation(block).subtract(0.0, 0.15, 0.0);
        block.getWorld().dropItem(drop, variety.getHarvestItem().createItemStack(amount),
                                  item -> item.setVelocity(new Vector()));
        block.getWorld().playSound(drop, Sound.ENTITY_SNIFFER_DROP_SEED, SoundCategory.MASTER, 0.8f, 1.1f);
        block.getWorld().playSound(drop, Sound.BLOCK_LEAF_LITTER_FALL, SoundCategory.MASTER, 0.35f, 1.0f);
    }

    @Override
    public void onBlockBreak(final BlockBreakEvent event, final PlacedBlock placement) {
        if (placement.getTag().has(PENDING_BREAK)
            || !PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), placement.block())) event.setCancelled(true);
    }

    @Override
    public void onBlockBreakAllowed(final BlockBreakEvent event, final PlacedBlock placement) {
        final Part cut = parts.find(placement.block());
        if (cut == null) return;
        final Block block = cut.block();
        final boolean locked = GrowthLock.suppressDrops(event, placement);
        int amount = 0;
        if (cut.kind() == Kind.POD) {
            if (block.getType() == Material.COCOA && event.isDropItems() && event.getPlayer().getGameMode() != GameMode.CREATIVE) {
                amount = fruitAmount(block);
            }
            event.setDropItems(false);
        }
        breakFrom(cut, locked);
        if (amount > 0) dropFruit(block, amount);
    }

    /** Detach the cut immediately. Keep descendants marked until their layer breaks. */
    private void breakFrom(final Part cut, final boolean noDrops) {
        if (cut.parent() != null && !loaded(cut.parent())) {
            final Block parent = cut.parent();
            parent.getWorld().loadChunk(parent.getX() >> 4, parent.getZ() >> 4, false);
        }
        List<Part> layer = List.of(cut);
        long delay = 0L;
        while (!layer.isEmpty()) {
            final List<Part> next = new ArrayList<>();
            final List<PlacedBlock> pending = new ArrayList<>();
            for (Part part : layer) {
                for (Part child : parts.children(part, true).parts()) {
                    // Cocoa must disappear before its support or vanilla will drop beans.
                    if (child.kind() == Kind.POD) {
                        if (delay == 0L) removePart(child, null);
                        else pending.add(markForBreak(child, noDrops));
                    } else {
                        next.add(child);
                    }
                }
                if (delay == 0L) removePart(part, cut.block());
                else pending.add(markForBreak(part, noDrops));
            }
            if (!pending.isEmpty()) {
                Bukkit.getScheduler().runTaskLater(plugin(), () -> pending.forEach(this::finishBreak), delay);
            }
            layer = next;
            delay += BREAK_LAYER_TICKS;
        }
    }

    private PlacedBlock markForBreak(final Part part, final boolean noDrops) {
        final PlacedBlock placement = PlacedBlock.at(part.block());
        placement.getTag().set(PENDING_BREAK, PersistentDataType.BOOLEAN, noDrops);
        placement.save();
        return placement;
    }

    @Override
    public void onLoad(final PlacedBlock placement) {
        // Resume interrupted breaks after the chunk registry has finished loading.
        if (placement.getTag().has(PENDING_BREAK)) {
            Bukkit.getScheduler().runTask(plugin(), () -> finishBreak(placement));
        }
    }

    private void finishBreak(final PlacedBlock placement) {
        if (PlacedBlock.at(placement.block()) != placement) return;
        final Part part = parts.find(placement.block());
        if (part != null) removePart(part, null, placement.getTag().get(PENDING_BREAK, PersistentDataType.BOOLEAN));
    }

    private void removeSubtree(final Part part, final Block brokenByPlayer) {
        for (Part child : parts.children(part, true).parts()) removeSubtree(child, brokenByPlayer);
        removePart(part, brokenByPlayer);
    }

    private void removePart(final Part part, final Block brokenByPlayer) {
        removePart(part, brokenByPlayer, false);
    }

    private void removePart(final Part part, final Block brokenByPlayer, final boolean noDrops) {
        final Block block = part.block();
        if (block.getChunk().isEntitiesLoaded() && (part.kind() == Kind.SOIL || part.kind() == Kind.LEAF)) {
            final PlacedBlock placement = placements().findAt(block);
            if (part.kind() == Kind.SOIL) {
                reconcileSapling(placement, 0);
            } else {
                reconcileDisplay(placement, null, false);
            }
        }
        if (part.kind().isVine()) {
            PlantSegments.render(placements().findAt(block), null);
            parts.remove(part);
            return;
        }
        parts.remove(part);
        // Detached roots remain in place after their tree markers are removed.
        if (part.kind() == Kind.ROOT || part.kind() == Kind.ROOT_LOG) return;
        if (!block.equals(brokenByPlayer) && part.kind() != Kind.SOIL && part.kind() != Kind.SAPLING
            && block.getType() == material(part.kind())) {
            block.getWorld().playEffect(block.getLocation(), Effect.DESTROY_BLOCK_WITH_SOUND, block.getBlockData());
            if (noDrops || part.kind() == Kind.POD || block.getType() == profile.leaves()) {
                block.setType(Material.AIR, false);
            } else {
                block.breakNaturally();
            }
        }
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        final Part part = parts.find(block);
        if (part == null) return;
        final PersistentDataContainer tag = placement.getTag();
        if (part.kind() == Kind.SOIL) {
            final int age = FarmingKeys.AGE.getInt(tag, 0);
            reconcileSapling(placement, age);
        } else if (part.kind().isVine()) {
            PlantSegments.render(placement, vineModel(part));
        } else if (block.getType() == profile.leaves()) {
            final Instant now = Instant.now();
            final Instant grown = Instant.ofEpochMilli(tag.getOrDefault(LEAF_GROWN_AT, PersistentDataType.LONG, 0L));
            final SeasonCycle.Window season = Farming.seasons().current(now);
            if (!profile.evergreen() && season != null && (season.season().getSeason() == Season.WINTER || missedWinter(grown, now))
                && !GrowthLock.isLocked(placement)) {
                removeSubtree(part, null);
            } else if (tag.has(FRUIT)) {
                reconcileDisplay(placement, variety.getHarvestItem().createItemStack(), false);
            }
        }
    }

    private void reconcileSapling(final PlacedBlock placement, final int age) {
        final boolean visible = age >= GERMINATION_DAY && age < FIRST_LOG_DAY;
        if (!variety.getSaplingModels().isEmpty()) {
            reconcileDisplay(placement, visible ? saplingItem(age) : null, true);
            return;
        }
        final Block soil = placement.block();
        final Location location = soil.getLocation().add(0.0, 15.0 / 16.0, 0.0);
        final BlockRenderers renderers = placements().getRenderers();
        final List<BlockDisplay> displays = renderers.findNearby(soil, location, BlockDisplay.class, ignored -> false);
        final int keep = visible ? 1 : 0;
        for (int i = keep; i < displays.size(); i += 1) displays.get(i).remove();
        if (visible && displays.isEmpty()) {
            soil.getWorld().spawn(location, BlockDisplay.class, display -> {
                    display.setBlock(profile.sapling().createBlockData());
                    renderers.bind(display, soil);
                });
        }
    }

    private void reconcileDisplay(final PlacedBlock placement, final ItemStack item, final boolean sapling) {
        final Block block = placement.block();
        final Location location = displayLocation(block, sapling);
        final List<ItemDisplay> displays = placements().getRenderers().findItemDisplays(block, location, ignored -> false);
        final boolean bunch = !sapling && profile.shape() == Shape.BANANA;
        final int keep = item == null ? 0 : bunch ? 3 : 1;
        for (int i = keep; i < displays.size(); i += 1) displays.get(i).remove();
        for (int i = 0; i < keep; i += 1) {
            final int index = i;
            if (i < displays.size()) {
                final ItemDisplay display = displays.get(i);
                if (!item.equals(display.getItemStack())) display.setItemStack(item);
                if (bunch) shapeFruitDisplay(display, true, index);
                continue;
            }
            block.getWorld().spawn(location, ItemDisplay.class, display -> {
                    display.setItemStack(item);
                    if (sapling) {
                        placements().getRenderers().bind(display, block);
                    } else {
                        shapeFruitDisplay(display, bunch, index);
                        placements().getRenderers().bindPart(display, placement);
                    }
                });
        }
    }

    private static void shapeFruitDisplay(final ItemDisplay display, final boolean bunch, final int index) {
        display.setBillboard(Display.Billboard.CENTER);
        final Transformation transformation = display.getTransformation();
        transformation.getScale().set(bunch ? 0.46f : 0.6f);
        if (bunch) {
            transformation.getTranslation().set((index - 1) * 0.11f, index == 1 ? -0.12f : -0.04f, index * 0.01f);
            transformation.getLeftRotation().rotationZ((index - 1) * 0.3f);
        }
        display.setTransformation(transformation);
    }

    private Location fruitLocation(final Block block) {
        if (profile.shape() == Shape.ARBOR) return block.getLocation().add(0.5, 0.5, 0.5);
        return profile.fruitOnWood() ? block.getLocation().add(0.5, 0.35, 0.5) : displayLocation(block, false);
    }

    private static Location displayLocation(final Block block, final boolean sapling) {
        return block.getLocation().add(0.5, sapling ? 1.5 - 0.0625 : -0.15, 0.5);
    }

    public List<String> inspect(final PlacedBlock part, final Instant now) {
        return inspect(part, now, true);
    }

    public List<String> inspect(final PlacedBlock part, final Instant now, final boolean detailed) {
        final Block soil = part.root();
        if (soil == null) return List.of("The tree's root is unavailable.");
        final PersistentDataContainer tag = placements().getTag(soil);
        final Part root = parts.find(soil);
        if (root == null || root.kind() != Kind.SOIL) return List.of("This tree uses the old growth system.");
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final String stage = age < GERMINATION_DAY ? "Seed" : age < FIRST_LOG_DAY ? "Sapling"
            : age < rules.tree().maturationDays() ? "Young tree" : "Mature tree";
        final List<String> lines = new ArrayList<>();
        lines.add(variety.getDisplayName() + " · " + stage + " · " + age + " growth days");
        if (variety == PlantVariety.BLUESHELL_BANANA) {
            lines.add(BlueshellBanana.points(tag) + "/" + BlueshellBanana.CAPACITY + " kill points · " + BlueshellBanana.COST + " per bunch");
            if (age >= rules.tree().maturationDays() && !hasFruitPoints(tag)) {
                lines.add("Kill hostile mobs within " + BlueshellBanana.RADIUS + " blocks of the root.");
            }
        }
        final SeasonCycle.Window current = Farming.seasons().current(now);
        if (current == null) {
            lines.add("Waiting for the authoritative farming season.");
            return lines;
        }
        final boolean inSeason = growingSeason(soil, now);
        lines.add(Climate.of(soil).getDisplayName() + " · " + current.season().getDisplayName()
                  + (inSeason ? " · Growing season" : " · Dormant"));
        if (age < FIRST_LOG_DAY) {
            final Block above = soil.getRelative(BlockFace.UP);
            final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag)
                && now.isBefore(FarmingKeys.LAST_DRINK.getInstant(tag).plus(WATERING.getDrinkInterval()));
            final boolean watered = soil.getBlockData() instanceof Farmland farmland && farmland.getMoisture() == farmland.getMaximumMoisture();
            lines.add((hydrated ? "Hydrated" : watered ? "Water available" : "Needs water") + " · Skylight "
                      + above.getLightFromSky() + " (needs " + MINIMUM_SKY_LIGHT + ")");
            if (!above.isEmpty()) lines.add("Clear the block above the farmland.");
            if (age == FIRST_LOG_DAY - 1) {
                if (!isFree(above.getRelative(BlockFace.UP))) lines.add("The first leaves need room above the trunk.");
                if (nextRoot(new Site(root, tag, profile), List.of(root)) == null) lines.add("The first root needs adjacent dirt.");
            }
        } else {
            final TreeState state = survey(root);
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
            if (!detailed && state.daylitLeaves < state.requiredLeaves()) {
                lines.add("Needs more daylit leaves (" + state.daylitLeaves + "/" + state.requiredLeaves() + ").");
            }
            final Site site = new Site(root, tag, profile);
            lines.add("Lifetime log growth remaining " + logsRemaining(site, state, tag) + "/" + site.growth().lifetimeLogLimit());
            if (state.roots.size() < state.requiredRoots() && rootSteps(site, rootParents(root, state)).isEmpty()) {
                lines.add("The roots need more connected dirt.");
            }
            if (profile.shape() == Shape.ARBOR) lines.add(state.vines.size() + " hanging vine segments");
            if (age >= rules.tree().maturationDays()) {
                final SeasonWindow season = current.season();
                final int capacity = rules.fruit().capacity(state.sunlitLeaves);
                final String count = state.fruit + "/" + capacity + (profile.shape() == Shape.BANANA ? " bunches" : " fruit");
                final boolean canFruit = inSeason && state.healthy() && state.fruit < capacity
                    && rules.fruit().ripening().allows(Climate.of(soil), season);
                final int sites = fruitSites(site, state).size();
                if (!detailed) {
                    lines.add(count);
                    if (inSeason && state.healthy() && state.fruit < capacity) {
                        if (!canFruit) lines.add("Outside the fruiting season.");
                        else if (sites == 0) lines.add("No room for new fruit.");
                    }
                    return lines;
                }
                lines.add(count + " · " + state.sunlitLeaves + " full-sun leaves · " + sites + " available sites · "
                          + (canFruit && hasFruitPoints(tag) ? fruitChance(sites) : 0) + "% hourly fruit chance");
            }
        }
        return lines;
    }

    private static void saveGrowth(final Block root, final int age, final Instant now) {
        placements().editTag(root, tag -> {
                FarmingKeys.AGE.setInt(tag, age);
                FarmingKeys.GROWTH_START.setInstant(tag, now);
                FarmingKeys.HIBERNATING.remove(tag);
                return true;
            });
    }

    private static boolean isFree(final Block block) {
        return block.isEmpty() && !placements().isMarked(block);
    }

    private static BlockPlacements placements() {
        return blockRegistry().getPlacements();
    }
}
