package com.cavetale.mytems.block;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.worldmarker.block.BlockMarker;
import com.destroystokyo.paper.event.block.BlockDestroyEvent;
import io.papermc.paper.event.block.DragonEggFormEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.block.FluidLevelChangeEvent;
import org.bukkit.event.block.MoistureChangeEvent;
import org.bukkit.event.block.SpongeAbsorbEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.plugin.Plugin;
import static com.cavetale.mytems.MytemsPlugin.plugin;

/**
 * Register block types in the world.
 */
public final class BlockRegistry implements Listener {
    private final Map<String, BlockType> types = new HashMap<>();
    private final Map<String, BlockType> unhandledTypes = new HashMap<>();
    private final Map<String, Plugin> owners = new HashMap<>();
    @Getter private final BlockPlacements placements = new BlockPlacements(this);

    public void enable() {
        Bukkit.getPluginManager().registerEvents(this, plugin());
        placements.enable();
    }

    public void disable() {
        placements.disable();
        types.clear();
        unhandledTypes.clear();
        owners.clear();
    }

    public static BlockRegistry blockRegistry() {
        return plugin().getBlockRegistry();
    }

    public BlockType register(final String id, final BlockBehavior behavior, final BlockType.EditPolicy editPolicy) {
        final BlockType type = new BlockType(id, behavior, editPolicy);
        if (types.putIfAbsent(id, type) != null) {
            throw new IllegalArgumentException("Block type already registered: " + id);
        }
        placements.scheduleUpdate();
        return type;
    }

    /**
     * Register a type owned by another plugin. Blocks in loaded chunks are handed
     * over on the next tick, and locked again once the plugin is disabled.
     */
    public BlockType register(final Plugin owner, final String id, final BlockBehavior behavior,
                              final BlockType.EditPolicy editPolicy) {
        final BlockType type = register(id, behavior, editPolicy);
        owners.put(id, owner);
        return type;
    }

    void unregisterAll(final Plugin owner) {
        final Set<BlockType> removed = new HashSet<>();
        for (final String id : List.copyOf(owners.keySet())) {
            if (owners.get(id) != owner) continue;
            owners.remove(id);
            removed.add(types.remove(id));
        }
        if (!removed.isEmpty()) placements.release(removed);
    }

    /** Return the registered type or null. */
    BlockType getType(final String id) {
        return types.get(id);
    }

    /** Return the registered type or a locked placeholder. */
    BlockType typeOf(final String id) {
        final BlockType type = types.get(id);
        return type != null ? type : unhandledTypes.computeIfAbsent(id, UnhandledBlock::type);
    }

    // The behavior must still be usable, so this runs before the plugin's own onDisable.
    @EventHandler(priority = EventPriority.LOWEST)
    private void onPluginDisable(final PluginDisableEvent event) {
        if (event.getPlugin() != plugin()) unregisterAll(event.getPlugin());
    }

    /** Custom tools ask for permission instead of calling the vanilla events. */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerBlockAbility(final PlayerBlockAbilityQuery query) {
        if (query.getAction() != PlayerBlockAbilityQuery.Action.BUILD) return;
        final PlacedBlock placement = findCurrent(query.getBlock());
        if (placement != null && !placement.type().isHandled()) query.setCancelled(true);
    }

    /** Drop a locked placement if its marker was cleared by an admin. */
    private PlacedBlock findCurrent(final Block block) {
        final PlacedBlock placement = placements.findAt(block);
        if (placement == null || placement.type().isHandled() || BlockMarker.hasId(block, placement.type().id())) return placement;
        placements.forget(placement);
        return null;
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onPlayerInteract(final PlayerInteractEvent event) {
        if (!event.hasBlock()) return;
        final Block block = event.getClickedBlock();
        if (block == null) return;
        handle(block, null, (behavior, placement) -> behavior.onPlayerInteract(event, placement));
    }

    @EventHandler(priority = EventPriority.HIGH)
    private void onUnhandledRightClick(final PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.useInteractedBlock() == Event.Result.DENY) return;
        // Some tools consume only the item action, leaving the clicked block untouched.
        if (event.hasItem() && event.useItemInHand() != Event.Result.DEFAULT) return;
        final Block block = event.getClickedBlock();
        if (block == null) return;
        handle(block, null, (behavior, placement) -> behavior.onUnhandledRightClick(event, placement));
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onBlockBreak(final BlockBreakEvent event) {
        if (event.isCancelled()) return;
        final PlacedBlock placement = findCurrent(event.getBlock());
        if (placement == null) return;
        placement.type().behavior().onBlockBreak(event, placement);
        if (placement.type().editPolicy() == BlockType.EditPolicy.PROTECT) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onBlockBreakAllowed(final BlockBreakEvent event) {
        handle(event.getBlock(), null, (behavior, placement) -> behavior.onBlockBreakAllowed(event, placement));
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onBlockDamage(final BlockDamageEvent event) {
        final Block block = event.getBlock();
        handle(block, null, (behavior, placement) -> behavior.onBlockDamage(event, placement));
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onBlockPlace(final BlockPlaceEvent event) {
        final Block block = event.getBlock();
        handle(block, event, (behavior, placement) -> behavior.onBlockPlace(event, placement));
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onBlockMultiPlace(final BlockMultiPlaceEvent event) {
        protectChanges(event.getReplacedBlockStates(), event);
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onBlockExplode(final BlockExplodeEvent event) {
        for (Block block : event.blockList()) {
            handle(block, event, (behavior, placement) -> behavior.onBlockExplode(event, placement));
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onEntityExplode(final EntityExplodeEvent event) {
        for (Block block : event.blockList()) {
            handle(block, event, (behavior, placement) -> behavior.onEntityExplode(event, placement));
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onBlockPistonExtend(final BlockPistonExtendEvent event) {
        final Set<Block> blocks = new LinkedHashSet<>();
        for (Block block : event.getBlocks()) {
            blocks.add(block);
            blocks.add(block.getRelative(event.getDirection()));
        }
        for (Block block : blocks) {
            handle(block, event, null);
            if (event.isCancelled()) return;
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onBlockPistonRetract(final BlockPistonRetractEvent event) {
        final Set<Block> blocks = new LinkedHashSet<>();
        for (Block block : event.getBlocks()) {
            blocks.add(block);
            blocks.add(block.getRelative(event.getDirection()));
        }
        for (Block block : blocks) {
            handle(block, event, null);
            if (event.isCancelled()) return;
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onEntityChangeBlock(final EntityChangeBlockEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onMoistureChange(final MoistureChangeEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockFromTo(final BlockFromToEvent event) {
        handle(event.getToBlock(), event, null);
        // A teleport moves the egg itself. Liquid spread leaves its source alone.
        if (!event.isCancelled() && event.getBlock().getType() == Material.DRAGON_EGG) {
            handle(event.getBlock(), event, null);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerBucketEmpty(final PlayerBucketEmptyEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerBucketFill(final PlayerBucketFillEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onFluidLevelChange(final FluidLevelChangeEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onSpongeAbsorb(final SpongeAbsorbEvent event) {
        protectChanges(event.getBlocks(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockFade(final BlockFadeEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockIgnite(final BlockIgniteEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockBurn(final BlockBurnEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockDestroy(final BlockDestroyEvent event) {
        handle(event.getBlock(), event, null);
    }

    // Grow, form, spread, and dragon egg formation have separate handler lists.
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockGrow(final BlockGrowEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockForm(final BlockFormEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockSpread(final BlockSpreadEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onDragonEggForm(final DragonEggFormEvent event) {
        handle(event.getBlock(), event, null);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onStructureGrow(final StructureGrowEvent event) {
        protectChanges(event.getBlocks(), event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBlockFertilize(final BlockFertilizeEvent event) {
        protectChanges(event.getBlocks(), event);
    }

    private void protectChanges(final List<BlockState> changes, final Cancellable event) {
        for (BlockState state : changes) {
            if (event.isCancelled()) return;
            handle(state.getBlock(), event, null);
        }
    }

    private void handle(final Block block, final Cancellable edit,
                        final BiConsumer<BlockBehavior, PlacedBlock> callback) {
        final PlacedBlock placement = findCurrent(block);
        if (placement == null) return;
        if (edit != null && placement.type().editPolicy() != BlockType.EditPolicy.ALLOW) {
            edit.setCancelled(true);
        }
        if (callback != null) {
            callback.accept(placement.type().behavior(), placement);
        }
    }
}
