package com.cavetale.mytems.farming.tree;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.CropTick;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.FarmlandWater;
import com.cavetale.mytems.farming.GrowthLock;
import com.cavetale.mytems.farming.PlantBehavior;
import com.cavetale.mytems.farming.PlantSegments;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.WateringNeed;
import com.cavetale.mytems.farming.season.Season;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import com.cavetale.mytems.farming.tree.FruitTreeProfile.Shape;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Axis;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.CropTick.MINIMUM_SKY_LIGHT;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.FRUIT;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.key;
import static com.cavetale.mytems.farming.tree.TreeGrowthRules.FIRST_LOG_DAY;

/** An orchard tree with independently owned roots, wood, foliage, and fruit. */
public final class FruitTree implements PlantBehavior, PlantSegments.Grower {
    static final int GERMINATION_DAY = 3;
    private static final Duration LEAF_DROP_INTERVAL = Duration.ofHours(1);
    private static final int FALL_LEAVES_PER_TICK = 8;
    private static final WateringNeed WATERING = WateringNeed.MODERATE;
    private static final List<BlockFace> FACES = List.of(BlockFace.DOWN, BlockFace.UP, BlockFace.NORTH,
                                                        BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST);
    static final List<BlockFace> HORIZONTAL = FACES.subList(2, 6);
    private static final NamespacedKey LOGS_GROWN = key("orchard_logs_grown");
    private static final NamespacedKey BRANCH_MISSES = key("orchard_branch_misses");
    private static final NamespacedKey BRANCH_TRIED = key("orchard_branch_tried");
    private static final NamespacedKey LAST_LEAF_DROP = key("last_leaf_drop");

    private final PlantVariety variety;
    private final FruitTreeRules rules;
    private final FruitTreeProfile profile;
    private final FruitTreeParts parts;
    private final TreeRenderers displays;
    private final TreeDestruction destruction;
    private final TreeFruit fruit;

    public FruitTree(final BlockRegistry registry, final PlantVariety variety, final FruitTreeRules rules) {
        this.variety = variety;
        this.rules = rules;
        this.profile = rules.profile();
        final BlockType blockType = registry.register(variety.getHarvestItem().getId(), this, BlockType.EditPolicy.PROTECT_EXCEPT_BREAK);
        parts = new FruitTreeParts(registry.getPlacements(), blockType);
        displays = new TreeRenderers(parts, profile, variety);
        destruction = new TreeDestruction(parts, profile, displays);
        fruit = new TreeFruit(parts, profile, variety, rules.fruit(), displays, destruction);
    }

    @Override
    public boolean needsSeason() {
        return true;
    }

    @Override
    public String plant(final Player player, final Block soil, final Instant now) {
        if (soil.getType() != Material.FARMLAND || placements().isMarked(soil)) return "Plant on empty farmland.";
        final String problem = rules.tree().planting().plantingProblem(soil, now);
        if (problem != null) return problem;
        if (!soil.getChunk().isEntitiesLoaded() || !isFree(soil.getRelative(BlockFace.UP))) return "Leave space above the farmland.";
        if (soil.getRelative(BlockFace.UP).getLightFromSky() < MINIMUM_SKY_LIGHT) return "Tree seeds need daylight.";
        if (soil.getY() + 2 >= soil.getWorld().getMaxHeight()) return "The sapling needs more vertical room.";
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, soil)
            || !PlayerBlockAbilityQuery.Action.BUILD.query(player, soil.getRelative(0, 1, 0))
            || !PlayerBlockAbilityQuery.Action.BUILD.query(player, soil.getRelative(0, 2, 0))) {
            return "The sapling would grow into a protected plot.";
        }
        final String tree = UUID.randomUUID().toString();
        final TreeSite site = TreeSite.prepare(soil, player, tree, profile);
        parts.plant(soil, tree);
        site.save(PlacedBlock.at(soil));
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
        } else if (age >= FIRST_LOG_DAY && soil.getType() == profile.log()) {
            final SeasonWindow season = Farming.seasons().current(now).season();
            if (!leafySeason(season)) {
                if (!profile.evergreen()) advanceLeafDrop(root, tag, now, forced);
            } else if (rules.tree().planting().allows(Climate.of(soil), season)
                       && (forced || !now.isBefore(FarmingKeys.GROWTH_START.getInstant(tag).plus(CropTick.GROWTH_DAY)))) {
                advanceWood(root, tag, age, now);
            }
        } else {
            destruction.removeSubtree(root, soil);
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
        final boolean completed = FarmingKeys.GROWTH_START.has(tag) && suitable && continuousSeason && FarmingKeys.HYDRATED.getBoolean(tag)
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
            final TreeSite site = TreeSite.of(root, profile);
            final Block shoot = above.getRelative(BlockFace.UP);
            final GrowthStep firstRoot = nextRoot(site, List.of(root));
            if (!site.allows(shoot) || !isFree(shoot) || firstRoot == null) return;
            displays.reconcileSapling(placement, nextAge);
            setLog(soil, soil);
            if (sapling != null) parts.replace(sapling, Kind.TRUNK);
            else parts.add(above, root, Kind.TRUNK, 0);
            setLog(above, soil);
            growLeaf(new GrowthStep(parts.find(above), shoot, Kind.TRUNK_SHOOT, 0));
            growRoot(firstRoot);
        } else if (nextAge >= GERMINATION_DAY) {
            if (sapling == null) parts.add(above, root, Kind.SAPLING, 0);
            displays.reconcileSapling(placement, nextAge);
        }
        placement.editTag(writable -> {
                FarmingKeys.AGE.setInt(writable, nextAge);
                if (nextAge == FIRST_LOG_DAY) writable.set(LOGS_GROWN, PersistentDataType.INTEGER, 1);
                if (hydrated || nextAge == FIRST_LOG_DAY) FarmingKeys.GROWTH_START.setInstant(writable, now);
                return true;
            });
    }

    private record GrowthStep(Part parent, Block block, Kind kind, int remaining) { }

    private static List<Part> rootParents(final Part root, final TreeSurvey state) {
        final List<Part> parents = new ArrayList<>(state.roots);
        parents.add(root);
        return parents;
    }

    private List<GrowthStep> rootSteps(final TreeSite site, final List<Part> parents) {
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

    private GrowthStep nextRoot(final TreeSite site, final List<Part> parents) {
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
        final TreeSurvey state = new TreeSurvey(parts, profile, root);
        if (state.incomplete) return;
        if (gradual) {
            int removed = 0;
            for (final Part vine : state.vines.reversed()) {
                destruction.removePart(vine, null);
                if (++removed == FALL_LEAVES_PER_TICK) break;
            }
            for (Part leaf : state.leaves.reversed()) {
                if (removed >= FALL_LEAVES_PER_TICK) break;
                final FruitTreeParts.Children children = parts.children(leaf, false);
                if (children.incomplete() || !children.parts().isEmpty()) continue;
                destruction.removePart(leaf, null);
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

    private void shedCanopy(final TreeSurvey state) {
        for (final Part vine : state.vines.reversed()) destruction.removePart(vine, null);
        for (Part leaf : state.leaves.reversed()) destruction.removePart(leaf, null);
        for (Part shoot : state.shoots) destruction.removePart(shoot, null);
    }

    boolean isMature(final Block soil, final PersistentDataContainer tag) {
        return soil.getType() == profile.log() && FarmingKeys.AGE.getInt(tag, 0) >= rules.tree().maturationDays();
    }

    private void advanceWood(final Part root, final PersistentDataContainer tag, final int age, final Instant now) {
        final Block soil = root.block();
        final boolean missedDormancy = !profile.evergreen() && missedWinter(FarmingKeys.GROWTH_START.getInstant(tag), now);
        TreeSurvey state = new TreeSurvey(parts, profile, root);
        if (state.incomplete) return;
        if (missedDormancy) {
            shedCanopy(state);
            state = new TreeSurvey(parts, profile, parts.find(soil));
        }

        final int top = state.logs.stream().mapToInt(log -> log.block().getY()).max().orElse(soil.getY());
        final int crownFloor = soil.getY() + Math.max(1, (top - soil.getY() + 1) / 2);
        // Temporary foliage supports a young trunk. Shed it as the living crown rises.
        if (profile.shape() == Shape.BRANCHING) {
            boolean shed = false;
            for (Part leaf : state.leaves) {
                if (leaf.block().getY() >= crownFloor || parts.find(leaf.block()) == null) continue;
                destruction.removeSubtree(leaf, null);
                shed = true;
            }
            if (shed) state = new TreeSurvey(parts, profile, parts.find(soil));
        }
        final TreeSite site = TreeSite.of(root, profile);
        if (state.roots.size() < site.growth().roots()) {
            final GrowthStep step = nextRoot(site, rootParents(parts.find(soil), state));
            if (step != null) growRoot(step);
        }
        if (profile.shape() == Shape.ARBOR) {
            growArbor(site, state);
        } else if (profile.shape() != Shape.BRANCHING) {
            final Part tip = trunkTip(state);
            if (tip != null) growTipCrown(site, tip);
        } else {
            growCanopy(site, state, crownFloor, top);
        }

        int nextAge = age;
        if (state.healthy()) {
            final int maturity = rules.tree().maturationDays();
            nextAge = Math.min(age + 1, maturity);
            final int target = 1 + (nextAge - FIRST_LOG_DAY) * (site.growth().logs() - 1) / (maturity - FIRST_LOG_DAY);
            if (state.logs.size() < target && logsRemaining(site, tag) > 0) growWood(site, state, tag);
            if (profile.shape() == Shape.ARBOR && top == soil.getY() + site.growth().height()) {
                growVines(site, state);
            }
            if (age >= maturity) fruit.produce(site, state, tag, Farming.seasons().current(now).season());
        }
        saveGrowth(soil, nextAge, now);
    }

    private static int logsRemaining(final TreeSite site, final PersistentDataContainer tag) {
        final int grown = tag.getOrDefault(LOGS_GROWN, PersistentDataType.INTEGER, 1);
        return Math.max(0, site.growth().lifetimeLogLimit() - grown);
    }

    private void growWood(final TreeSite site, final TreeSurvey state, final PersistentDataContainer tag) {
        if (!state.shoots.isEmpty()) {
            final Part shoot = state.shoots.getFirst();
            parts.replace(shoot, shoot.kind() == Kind.TRUNK_SHOOT ? Kind.TRUNK : Kind.BRANCH);
            if (shoot.kind() == Kind.BRANCH_SHOOT) {
                final Part parent = parts.find(shoot.parent());
                if (parent.kind() == Kind.TRUNK) saveBranchRoll(site.soil(), parent.block(), 0);
            }
            setLog(shoot.block(), shoot.parent());
            tag.set(LOGS_GROWN, PersistentDataType.INTEGER, tag.getOrDefault(LOGS_GROWN, PersistentDataType.INTEGER, 1) + 1);
            if (profile.shape() == Shape.ARBOR && shoot.kind() == Kind.TRUNK_SHOOT) {
                for (final Part child : parts.children(parts.find(shoot.parent()), false).parts()) {
                    if (child.kind() == Kind.LEAF) destruction.removeSubtree(child, null);
                }
            } else if (profile.shape() == Shape.PALM || profile.shape() == Shape.BANANA) {
                // A taller trunk carries its crown up with it.
                final Part previousTip = parts.find(shoot.parent());
                for (Part child : parts.children(previousTip, false).parts()) {
                    if (child.kind() == Kind.LEAF) destruction.removeSubtree(child, null);
                }
                growTipCrown(site, parts.find(shoot.block()));
            }
            return;
        }

        final Block soil = site.soil();
        final Part tip = trunkTip(state);
        if (tip == null) {
            final Block base = soil.getRelative(BlockFace.UP);
            if (woodRoom(site, base)) growShoot(new GrowthStep(parts.find(soil), base, Kind.TRUNK_SHOOT, 0));
            return;
        }

        final Block above = tip.block().getRelative(BlockFace.UP);
        final boolean canRise = above.getY() - soil.getY() <= site.growth().height() && woodRoom(site, above);
        if (profile.shape() != Shape.BRANCHING) {
            if (canRise) {
                growShoot(new GrowthStep(tip, above, Kind.TRUNK_SHOOT, 0));
            } else if (profile.shape() == Shape.ARBOR && tip.block().getY() == soil.getY() + site.growth().height()) {
                growArborBranch(site, state, tip);
            }
            return;
        }

        final GrowthStep newBranch = tryBranch(site, tip);
        if (newBranch != null) {
            growShoot(newBranch);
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
            growShoot(new GrowthStep(tip, above, Kind.TRUNK_SHOOT, 0));
        } else if (!limbs.isEmpty()) {
            growShoot(choose(limbs));
        }
    }

    private void growArbor(final TreeSite site, final TreeSurvey state) {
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
            growLeaf(leaf);
            if (++added == 4) break;
        }
    }

    private void growArborBranch(final TreeSite site, final TreeSurvey state, final Part tip) {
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
        if (!steps.isEmpty()) growShoot(choose(steps));
    }

    private void growVines(final TreeSite site, final TreeSurvey state) {
        final Block soil = site.soil();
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
                displays.renderVine(below);
            }
            displays.renderVine(tip.block());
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
        displays.renderVine(below);
    }

    private boolean vineRoom(final TreeSite site, final Block parent) {
        final Block below = parent.getRelative(BlockFace.DOWN);
        final Block gap = below.getRelative(BlockFace.DOWN);
        return gap.getY() > site.soil().getY() && site.allows(below)
            && below.getChunk().isEntitiesLoaded() && isFree(below) && isFree(gap);
    }

    private static Part trunkTip(final TreeSurvey state) {
        return state.logs.stream().filter(part -> part.kind() == Kind.TRUNK)
            .max(Comparator.comparingInt(part -> part.block().getY())).orElse(null);
    }

    private GrowthStep tryBranch(final TreeSite site, final Part tip) {
        if (tip.block().getY() - site.soil().getY() < 3 || placements().getTag(tip.block()).has(BRANCH_TRIED)) return null;
        final List<Block> options = new ArrayList<>();
        for (BlockFace face : HORIZONTAL) {
            final Block side = tip.block().getRelative(face);
            if (woodRoom(site, side)) options.add(side);
            final Block aboveSide = side.getRelative(BlockFace.UP);
            if (woodRoom(site, aboveSide)) options.add(aboveSide);
        }
        if (options.isEmpty()) return null;

        final Block soil = site.soil();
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

    private GrowthStep extendBranch(final TreeSite site, final Part branch) {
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

    private static int radialDistance(final TreeSite site, final Block block) {
        final Block soil = site.soil();
        return Math.abs(block.getX() - soil.getX()) + Math.abs(block.getZ() - soil.getZ());
    }

    private boolean woodRoom(final TreeSite site, final Block block) {
        if (!site.allows(block)) return false;
        if (isFree(block)) return true;
        final Part leaf = parts.find(block);
        return leaf != null && leaf.kind() == Kind.LEAF && leaf.tree().equals(site.tree())
            && block.getType() == profile.leaves();
    }

    private void growShoot(final GrowthStep step) {
        final Part leaf = parts.find(step.block());
        if (leaf != null) destruction.removeSubtree(leaf, null);
        growLeaf(step);
    }

    private void growTipCrown(final TreeSite site, final Part tip) {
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
                if (target.getY() <= site.soil().getY() || !site.allows(target)) break;
                if (isFree(target)) {
                    growLeaf(new GrowthStep(parent, target, Kind.LEAF, 0));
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

    private void growCanopy(final TreeSite site, final TreeSurvey state, final int floor, final int top) {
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
            growLeaf(step);
            room[i] -= 1;
            added += 1;
            if (added == 4) return;
        }
    }

    private void leafSteps(final TreeSite site, final Part parent, final int remaining, final List<GrowthStep> options,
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

    private void growLeaf(final GrowthStep step) {
        parts.add(step.block(), step.parent(), step.kind(), step.remaining());
        final Leaves data = (Leaves) profile.leaves().createBlockData();
        data.setPersistent(true);
        step.block().setBlockData(data, false);
    }

    private void setLog(final Block block, final Block parent) {
        final Orientable data = (Orientable) profile.log().createBlockData();
        data.setAxis(block.getX() != parent.getX() ? Axis.X : block.getZ() != parent.getZ() ? Axis.Z : Axis.Y);
        block.setBlockData(data, false);
    }

    static <T> T choose(final List<T> options) {
        return options.isEmpty() ? null : options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }

    @Override
    public void onLoad(final PlacedBlock placement) {
        destruction.onLoad(placement);
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        if (!destruction.pending(placement)) displays.onLoad(placement);
    }

    @Override
    public void onUnhandledRightClick(final PlayerInteractEvent event, final PlacedBlock placement) {
        if (!destruction.pending(placement)) fruit.onUnhandledRightClick(event, placement);
    }

    @Override
    public void useSegment(final Player player, final PlacedBlock placement, final boolean prune) {
        if (!destruction.pending(placement)) fruit.useSegment(player, placement, prune);
    }

    @Override
    public void onBlockBreak(final BlockBreakEvent event, final PlacedBlock placement) {
        if (destruction.pending(placement)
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
                amount = cut.fruit();
            }
            event.setDropItems(false);
        }
        destruction.breakFrom(cut, locked);
        if (amount > 0) fruit.dropFruit(block, amount);
    }

    @Override
    public List<String> inspect(final PlacedBlock part, final Instant now, final boolean detailed) {
        final Block soil = part.root();
        if (soil == null) return List.of("The tree's root is unavailable.");
        final PersistentDataContainer tag = placements().getTag(soil);
        final Part root = parts.find(soil);
        if (root == null || root.kind() != Kind.SOIL) return List.of("The tree marker is unavailable.");
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final String stage = age < GERMINATION_DAY ? "Seed" : age < FIRST_LOG_DAY ? "Sapling"
            : age < rules.tree().maturationDays() ? "Young tree" : "Mature tree";
        final List<String> lines = new ArrayList<>();
        lines.add(variety.getDisplayName() + " · " + stage + " · " + age + " growth days");
        variety.getFruiting().inspect(tag, age >= rules.tree().maturationDays(), lines);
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
                if (nextRoot(TreeSite.of(root, profile), List.of(root)) == null) lines.add("The first root needs adjacent dirt.");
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
            if (!detailed && state.daylitLeaves < state.requiredLeaves()) {
                lines.add("Needs more daylit leaves (" + state.daylitLeaves + "/" + state.requiredLeaves() + ").");
            }
            final TreeSite site = TreeSite.of(root, profile);
            lines.add("Lifetime log growth remaining " + logsRemaining(site, tag) + "/" + site.growth().lifetimeLogLimit());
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
                final int sites = fruit.availableSites(site, state);
                if (!detailed) {
                    lines.add(count);
                    if (inSeason && state.healthy() && state.fruit < capacity) {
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

    private static void saveGrowth(final Block root, final int age, final Instant now) {
        placements().editTag(root, tag -> {
                FarmingKeys.AGE.setInt(tag, age);
                FarmingKeys.GROWTH_START.setInstant(tag, now);
                FarmingKeys.HIBERNATING.remove(tag);
                return true;
            });
    }

    static boolean isFree(final Block block) {
        return block.isEmpty() && !placements().isMarked(block);
    }

    static BlockPlacements placements() {
        return blockRegistry().getPlacements();
    }
}
