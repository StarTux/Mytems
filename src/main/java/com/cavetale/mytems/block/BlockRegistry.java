package com.cavetale.mytems.block;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.MoistureChangeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import static com.cavetale.mytems.MytemsPlugin.plugin;

/**
 * Register block types in the world.
 */
public final class BlockRegistry implements Listener {
    private final Map<String, BlockType> types = new HashMap<>();
    @Getter private final BlockPlacements placements = new BlockPlacements(this);

    public void enable() {
        Bukkit.getPluginManager().registerEvents(this, plugin());
        placements.enable();
    }

    public void disable() {
        placements.disable();
        types.clear();
    }

    public static BlockRegistry blockRegistry() {
        return plugin().getBlockRegistry();
    }

    public BlockType register(final String id, final BlockBehavior behavior, final BlockType.EditPolicy editPolicy) {
        final BlockType type = new BlockType(id, behavior, editPolicy);
        if (types.putIfAbsent(id, type) != null) {
            throw new IllegalArgumentException("Block type already registered: " + id);
        }
        return type;
    }

    BlockType getType(final String id) {
        return types.get(id);
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onPlayerInteract(final PlayerInteractEvent event) {
        if (!event.hasBlock()) return;
        final Block block = event.getClickedBlock();
        if (block == null) return;
        handle(block, null, (behavior, placement) -> behavior.onPlayerInteract(event, placement));
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onBlockBreak(final BlockBreakEvent event) {
        if (event.isCancelled()) return;
        final PlacedBlock placement = placements.findAt(event.getBlock());
        if (placement == null) return;
        placement.type().behavior().onBlockBreak(event, placement);
        if (placement.type().editPolicy() == BlockType.EditPolicy.PROTECT) {
            event.setCancelled(true);
        }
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
        for (BlockState blockState : event.getReplacedBlockStates()) {
            final Block block = blockState.getBlock();
            handle(block, event, null);
        }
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

    private void handle(final Block block, final Cancellable edit,
                        final BiConsumer<BlockBehavior, PlacedBlock> callback) {
        final PlacedBlock placement = placements.findAt(block);
        if (placement == null) return;
        if (edit != null && placement.type().editPolicy() != BlockType.EditPolicy.ALLOW) {
            edit.setCancelled(true);
        }
        if (callback != null) {
            callback.accept(placement.type().behavior(), placement);
        }
    }
}
