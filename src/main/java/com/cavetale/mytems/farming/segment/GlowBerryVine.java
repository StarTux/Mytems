package com.cavetale.mytems.farming.segment;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.GrowthClock;
import com.cavetale.mytems.farming.GrowthLock;
import com.cavetale.mytems.farming.PlantBehavior;
import com.cavetale.mytems.farming.PlantModel;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.fruiting.FruitTimer;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import com.cavetale.mytems.farming.inspection.PlantOverview;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockSupport;
import org.bukkit.block.data.type.Light;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.plugin.Plugin;
import static com.cavetale.mytems.farming.FarmingKeys.*;
import static com.cavetale.mytems.farming.inspection.PlantDebug.field;

public final class GlowBerryVine implements PlantBehavior, PlantSegments.Grower {
    private final BlockPlacements placements;
    private final PlantVariety variety;
    private final GlowBerryRules rules;
    private final BlockType type;

    public GlowBerryVine(final Plugin owner, final BlockRegistry registry, final PlantVariety variety, final GlowBerryRules rules) {
        this.placements = registry.getPlacements();
        this.variety = variety;
        this.rules = rules;
        this.type = registry.register(owner, variety.getHarvestItem().getId(), this, BlockType.EditPolicy.PROTECT_EXCEPT_BREAK);
    }

    @Override
    public BlockFace plantingFace() {
        return BlockFace.DOWN;
    }

    private static boolean supportsVine(final Block block) {
        return block.getBlockData().isFaceSturdy(BlockFace.DOWN, BlockSupport.FULL);
    }

    @Override
    public String plant(final Player player, final Block support, final Instant now) {
        if (!supportsVine(support)) return "Plant under a solid block.";
        if (!support.getChunk().isEntitiesLoaded() || placements.isMarked(support)) return "This support is unavailable.";
        int limit = 0;
        for (int i = 1; i <= rules.length() && support.getY() - i >= support.getWorld().getMinHeight(); i += 1) {
            if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, support.getRelative(0, -i, 0))) break;
            limit = i;
        }
        if (limit < 2) return "The vine needs two blocks of unprotected space.";
        final Block first = support.getRelative(BlockFace.DOWN);
        if (!first.isEmpty() || placements.isMarked(first)) return "Leave air below the support.";
        placements.place(support, type);
        final int allowed = limit;
        placements.editTag(support, tag -> {
                VINE_LIMIT.setInt(tag, allowed);
                FruitTimer.reset(tag, now);
                return true;
            });
        placements.place(first, support, type);
        save(support, 1, 0, now);
        render(first, 1, 1, 0);
        return null;
    }

    private void save(final Block support, final int size, final int berry, final Instant now) {
        placements.editTag(support, tag -> {
                GROWTH_STAGE.setInt(tag, size);
                BERRY_DEPTH.setInt(tag, berry);
                GROWTH_START.setInstant(tag, now);
                return true;
            });
    }

    private boolean owns(final Block support, final Block block) {
        return placements.isAt(block, type) && support.equals(placements.findAt(block).root());
    }

    private int brightest(final Block support, final int size) {
        int light = 0;
        for (int i = 1; i <= size; i += 1) {
            final Block block = support.getRelative(0, -i, 0);
            light = Math.max(light, Math.max(block.getLightFromSky(), block.getLightFromBlocks()));
        }
        return light;
    }

    private boolean canExtend(final Block support, final int size, final PersistentDataContainer tag) {
        if (size >= VINE_LIMIT.getInt(tag, 0)) return false;
        final Block next = support.getRelative(0, -size - 1, 0);
        return next.isEmpty() && !placements.isMarked(next)
            && Math.max(next.getLightFromSky(), next.getLightFromBlocks()) <= rules.maxLight();
    }

    @Override
    public Duration tick(final PlacedBlock placement, final Instant now) {
        final PersistentDataContainer tag = placement.getTag();
        final Instant before = GROWTH_START.getInstant(tag);
        advance(placement, now, false);
        return GrowthClock.cooldown(tag, before, now, Duration.ofMinutes(1));
    }

    @Override
    public void cheatGrowth(final PlacedBlock placement, final Instant now) {
        advance(placement, now, true);
    }

    private void advance(final PlacedBlock placement, final Instant now, final boolean forced) {
        final Block support = placement.block();
        if (!support.equals(placement.root()) || !support.getChunk().isEntitiesLoaded()) return;
        final PersistentDataContainer tag = placement.getTag();
        final int size = GROWTH_STAGE.getInt(tag, 0);
        final int berry = BERRY_DEPTH.getInt(tag, 0);
        if (!supportsVine(support)) {
            trim(support, 0, now);
            return;
        }
        for (int i = 1; i <= size; i += 1) {
            final Block block = support.getRelative(0, -i, 0);
            if (!owns(support, block) || !(block.isEmpty() || (i == berry && block.getType() == Material.LIGHT))) {
                trim(support, i - 1, now);
                return;
            }
            if (i == berry && block.isEmpty()) illuminate(block);
        }
        // Light propagation may lag a tick, especially during cheatgrowth.
        if (berry != 0 || LOCKED.getBoolean(tag)) return;
        if (!forced && !GrowthClock.due(tag, now)) return;
        if (brightest(support, size) > rules.maxLight()) {
            save(support, size, 0, now);
            return;
        }
        final ThreadLocalRandom random = ThreadLocalRandom.current();
        if (FruitTimer.tryAttempt(tag, now, forced) && random.nextInt(100) < rules.fruitChance(size)) {
            final int depth = random.nextInt(1, size);
            final Block block = support.getRelative(0, -depth, 0);
            save(support, size, depth, now);
            illuminate(block);
            render(block, depth, size, depth);
            block.getWorld().playSound(block.getLocation(), Sound.ENTITY_ITEM_PICKUP, SoundCategory.MASTER, 0.4f, 1.4f);
        } else if (canExtend(support, size, tag)) {
            final Block next = support.getRelative(0, -size - 1, 0);
            placements.place(next, support, type);
            save(support, size + 1, 0, forced ? now : GrowthClock.advance(tag, now));
            render(support.getRelative(0, -size, 0), size, size + 1, 0);
            render(next, size + 1, size + 1, 0);
        } else {
            save(support, size, 0, now);
        }
    }

    private void illuminate(final Block block) {
        final Light light = (Light) Material.LIGHT.createBlockData();
        light.setLevel(rules.glow());
        block.setBlockData(light, false);
    }

    private void render(final Block block, final int depth, final int size, final int berry) {
        final PlantModel model = depth == berry ? PlantModel.BRIGHT_GLOW_BERRY_2
            : depth == size ? PlantModel.BRIGHT_GLOW_BERRY_0 : PlantModel.BRIGHT_GLOW_BERRY_1;
        PlantSegments.render(placements.findAt(block), model);
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block support = placement.root();
        if (support == null || support.equals(placement.block())) return;
        final PersistentDataContainer tag = placements.getTag(support);
        final int depth = support.getY() - placement.block().getY();
        final int berry = BERRY_DEPTH.getInt(tag, 0);
        if (depth == berry && placement.block().isEmpty()) illuminate(placement.block());
        render(placement.block(), depth, GROWTH_STAGE.getInt(tag, 0), berry);
    }

    private void trim(final Block support, final int keep, final Instant now) {
        final PersistentDataContainer tag = placements.getTag(support);
        final int berry = BERRY_DEPTH.getInt(tag, 0);
        for (int i = GROWTH_STAGE.getInt(tag, 0); i > keep; i -= 1) {
            final Block block = support.getRelative(0, -i, 0);
            if (!owns(support, block)) continue;
            PlantSegments.render(placements.findAt(block), null);
            if (i == berry && block.getType() == Material.LIGHT) block.setType(Material.AIR, false);
            placements.remove(block, type);
        }
        if (keep == 0) {
            placements.remove(support, type);
        } else {
            final int remaining = berry <= keep ? berry : 0;
            save(support, keep, remaining, now);
            render(support.getRelative(0, -keep, 0), keep, keep, remaining);
        }
    }

    @Override
    public void useSegment(final Player player, final PlacedBlock part, final boolean attack) {
        final Block support = part.root();
        final Block block = part.block();
        if (support == null || !block.getChunk().isEntitiesLoaded() || !PlayerBlockAbilityQuery.Action.BUILD.query(player, support)) return;
        final PersistentDataContainer tag = placements.getTag(support);
        final int size = GROWTH_STAGE.getInt(tag, 0);
        final int depth = support.getY() - block.getY();
        if (depth < 1 || depth > size) return;
        if (attack) {
            for (int i = depth; i <= size; i += 1) {
                if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, support.getRelative(0, -i, 0))) return;
            }
            trim(support, depth - 1, Instant.now());
            return;
        }
        if (LOCKED.getBoolean(tag) || depth != BERRY_DEPTH.getInt(tag, 0) || !PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) return;
        if (block.getType() != Material.LIGHT) return;
        block.setType(Material.AIR, false);
        final Instant now = Instant.now();
        FruitTimer.reset(tag, now);
        save(support, size, 0, now);
        render(block, depth, size, 0);
        if (player.getGameMode() != GameMode.CREATIVE) {
            block.getWorld().dropItem(block.getLocation().add(0.5, 0.4, 0.5), variety.getHarvestItem().createItemStack());
        }
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_CAVE_VINES_PICK_BERRIES, SoundCategory.MASTER, 1f, 1f);
    }

    @Override
    public void onBlockBreak(final BlockBreakEvent event, final PlacedBlock placement) {
        if (!placement.block().equals(placement.root()) || !placement.block().getChunk().isEntitiesLoaded()
            || !PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), placement.block())) event.setCancelled(true);
    }

    @Override
    public void onBlockBreakAllowed(final BlockBreakEvent event, final PlacedBlock placement) {
        GrowthLock.suppressDrops(event, placement);
        trim(placement.block(), 0, Instant.now());
    }

    @Override
    public PlantOverview overview(final PlacedBlock part, final Instant now) {
        final PlantOverview overview = new PlantOverview(variety);
        final Block support = part.root();
        if (support == null) return overview.problem("The support is out of reach");
        final PersistentDataContainer tag = placements.getTag(support);
        final int size = GROWTH_STAGE.getInt(tag, 0);
        if (BERRY_DEPTH.getInt(tag, 0) > 0) return overview.ready();
        if (brightest(support, size) > rules.maxLight()) return overview.problem("Too much light");
        if (size == 1 && !canExtend(support, size, tag)) return overview.problem("Needs dark, empty space below");
        return overview;
    }

    @Override
    public PlantDebug debug(final PlacedBlock part, final Instant now) {
        final PlantDebug debug = new PlantDebug(variety.getDisplayName());
        final Block support = part.root();
        if (support == null) return debug.note("The vine support is unavailable.");
        final PersistentDataContainer tag = placements.getTag(support);
        final int size = GROWTH_STAGE.getInt(tag, 0);
        final int light = brightest(support, size);
        final int berry = BERRY_DEPTH.getInt(tag, 0);
        debug.row(field("Length", size + "/" + rules.length()), field("Planting limit", VINE_LIMIT.getInt(tag, 0)),
                  field("Can extend", canExtend(support, size, tag)));
        debug.row(field("Brightest light", light), field("Maximum", rules.maxLight()));
        debug.row(field("Berry depth", berry == 0 ? "none" : berry), field("Hourly fruit chance", rules.fruitChance(size) + "%"));
        if (berry > 0) debug.note("Waiting for the berry to be picked.");
        else if (light > rules.maxLight()) debug.note("Too bright.");
        else if (size == 1 && !canExtend(support, size, tag)) debug.note("Needs dark, empty space below.");
        return debug;
    }
}
