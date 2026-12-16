package com.cavetale.mytems.farming.tree;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthClock;
import com.cavetale.mytems.farming.GrowthLock;
import com.cavetale.mytems.farming.PlantBehavior;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.fruiting.FruitTimer;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import com.cavetale.mytems.farming.inspection.PlantOverview;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.segment.PlantSegments;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import com.cavetale.mytems.farming.tree.FruitTreeProfile.Shape;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.plugin.Plugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.crop.CropTick.MINIMUM_SKY_LIGHT;
import static com.cavetale.mytems.farming.tree.TreeGrowthRules.FIRST_LOG_DAY;

/** An orchard tree with independently owned roots, wood, foliage, and fruit. */
public final class FruitTree implements PlantBehavior, PlantSegments.Grower {
    static final int GERMINATION_DAY = 3;
    static final int WATERING_DAYS = 3;
    static final List<BlockFace> FACES = List.of(BlockFace.DOWN, BlockFace.UP, BlockFace.NORTH,
                                                BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST);
    static final List<BlockFace> HORIZONTAL = FACES.subList(2, 6);

    private final FruitTreeRules rules;
    private final FruitTreeProfile profile;
    private final FruitTreeParts parts;
    private final TreeRenderers displays;
    private final TreeDestruction destruction;
    private final TreeFruit fruit;
    private final TreeCanopy canopy;
    private final TreeWood wood;
    private final TreeSapling sapling;
    private final TreeInspection inspection;

    public FruitTree(final Plugin owner, final BlockRegistry registry, final PlantVariety variety, final FruitTreeRules rules) {
        this.rules = rules;
        this.profile = rules.profile();
        final BlockType blockType = registry.register(owner, variety.getHarvestItem().getId(), this, BlockType.EditPolicy.PROTECT_EXCEPT_BREAK);
        parts = new FruitTreeParts(registry.getPlacements(), blockType);
        displays = new TreeRenderers(parts, profile, variety);
        destruction = new TreeDestruction(parts, profile, displays);
        fruit = new TreeFruit(parts, profile, variety, rules.fruit(), displays, destruction);
        canopy = new TreeCanopy(parts, profile, displays, destruction);
        wood = new TreeWood(parts, profile, destruction, canopy);
        sapling = new TreeSapling(parts, profile, rules.tree(), displays, wood, canopy);
        inspection = new TreeInspection(parts, profile, rules, variety, wood, fruit);
    }

    @Override
    public boolean needsSeason() {
        return true;
    }

    @Override
    public String plant(final Player player, final Block soil, final Instant now) {
        if (soil.getType() != Material.FARMLAND || placements().isMarked(soil)) return "Plant on empty farmland.";
        final String problem = rules.tree().growingSeason().plantingProblem(soil, now, rules.tree()::leafySeason);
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
        final PersistentDataContainer tag = placement.getTag();
        final Instant before = FarmingKeys.GROWTH_START.getInstant(tag);
        advance(placement, now, false);
        return GrowthClock.cooldown(tag, before, now, Duration.ofMinutes(5));
    }

    @Override
    public void cheatGrowth(final PlacedBlock placement, final Instant now) {
        advance(placement, now, true);
    }

    private void advance(final PlacedBlock placement, final Instant now, final boolean forced) {
        final Block soil = placement.block();
        if (!soil.getChunk().isEntitiesLoaded()) return;
        final SeasonCycle.Window current = Farming.seasons().current(now);
        if (current == null) return;
        final PersistentDataContainer tag = placement.getTag();
        final Part root = parts.find(soil);
        if (root == null || root.kind() != Kind.SOIL || FarmingKeys.LOCKED.getBoolean(tag)) return;
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        if (age < FIRST_LOG_DAY && soil.getBlockData() instanceof Farmland farmland) {
            sapling.advance(placement, root, farmland, age, now, forced);
        } else if (age >= FIRST_LOG_DAY && soil.getType() == profile.log()) {
            final LeafShedding shedding = rules.tree().shedding();
            if (shedding != null && shedding.active(current.season())) {
                canopy.advanceLeafDrop(root, tag, now, forced, current, !shedding.isBare(current.season()));
            } else {
                advanceTree(placement, root, age, current.season(), now, forced);
            }
        } else {
            destruction.removeSubtree(root, soil);
        }
    }

    public boolean isMature(final Block soil, final PersistentDataContainer tag) {
        return soil.getType() == profile.log() && FarmingKeys.AGE.getInt(tag, 0) >= rules.tree().bearingAgeDays();
    }

    private void advanceTree(final PlacedBlock placement, final Part root, final int age, final SeasonWindow season,
                             final Instant now, final boolean forced) {
        final Block soil = root.block();
        final PersistentDataContainer tag = placement.getTag();
        final Climate climate = Climate.of(soil);
        final boolean grow = rules.tree().canGrow(climate, season) && (forced || GrowthClock.due(tag, now));
        final boolean ripen = age >= rules.tree().bearingAgeDays() && rules.canRipen(climate, season)
            && (forced || FruitTimer.due(tag, now));
        if (!grow && !ripen) return;

        TreeSurvey state = new TreeSurvey(parts, profile, root);
        if (state.incomplete) return;
        final Instant since = FarmingKeys.GROWTH_START.getInstant(tag);
        final LeafShedding shedding = rules.tree().shedding();
        if (shedding != null && Farming.seasons().endedAfter(since, now, shedding::isBare)) {
            canopy.shedCanopy(state);
            state = new TreeSurvey(parts, profile, parts.find(soil));
            FarmingKeys.GROWTH_START.setInstant(tag, now);
            placement.save();
            if (!forced || !grow || state.incomplete) return;
        }

        final TreeSite site = TreeSite.of(root, profile);
        if (grow) {
            if (!forced && Farming.seasons().endedAfter(since, now, window -> !rules.tree().canGrow(climate, window))) {
                FarmingKeys.GROWTH_START.setInstant(tag, now);
            } else {
                state = advanceWood(site, state, tag, age, now, forced);
            }
        }
        if (ripen && state.healthy()) {
            FruitTimer.reset(tag, now);
            fruit.produce(site, state, tag);
        } else if (!grow) {
            return;
        }
        placement.save();
    }

    private TreeSurvey advanceWood(final TreeSite site, TreeSurvey state, final PersistentDataContainer tag,
                                   final int age, final Instant now, final boolean forced) {
        final Block soil = site.soil();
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
        if (state.roots.size() < site.growth().roots()) {
            final GrowthStep step = wood.nextRoot(site, TreeWood.rootParents(parts.find(soil), state));
            if (step != null) wood.growRoot(step);
        }
        if (profile.shape() == Shape.ARBOR) {
            canopy.growArbor(site, state);
        } else if (profile.shape() != Shape.BRANCHING) {
            final Part tip = state.trunkTip();
            if (tip != null) canopy.growTipCrown(site, tip);
        } else {
            canopy.growCanopy(site, state, crownFloor, top);
        }

        int nextAge = age;
        if (state.healthy()) {
            final int maturity = rules.tree().bearingAgeDays();
            nextAge = Math.min(age + 1, maturity);
            final int target = rules.tree().targetLogs(nextAge, site.growth().logs());
            if (state.logs.size() < target && TreeWood.logsRemaining(site, tag) > 0) wood.growWood(site, state, tag);
            if (profile.shape() == Shape.ARBOR && top == soil.getY() + site.growth().height()) {
                canopy.growVines(site, state);
            }
            if (age < maturity && nextAge == maturity) FruitTimer.reset(tag, now);
        }
        FarmingKeys.AGE.setInt(tag, nextAge);
        FarmingKeys.GROWTH_START.setInstant(tag, forced ? now : GrowthClock.advance(tag, now));
        FarmingKeys.HIBERNATING.remove(tag);
        return state;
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
    public PlantOverview overview(final PlacedBlock part, final Instant now) {
        return inspection.overview(part, now);
    }

    @Override
    public PlantDebug debug(final PlacedBlock part, final Instant now) {
        return inspection.debug(part, now);
    }

    static boolean isFree(final Block block) {
        return block.isEmpty() && !placements().isMarked(block);
    }

    static BlockPlacements placements() {
        return blockRegistry().getPlacements();
    }
}
