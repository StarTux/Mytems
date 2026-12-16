package com.cavetale.mytems.block;

import java.time.Duration;
import java.time.Instant;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

/** Behavior shared by placements of one block type. */
public interface BlockBehavior {
    /** Called after a new marker and its root link are written. */
    default void onPlaced(PlacedBlock placement) { }

    /** Called after a marker is removed. Its location and type are still available. */
    default void onRemoved(PlacedBlock placement) { }

    /** Called for each marker discovered at startup or on chunk load. */
    default void onLoad(PlacedBlock placement) { }

    /** Called for each marker leaving loaded chunks or when the framework shuts down. */
    default void onUnload(PlacedBlock placement) { }

    default void onPlayerInteract(PlayerInteractEvent event, PlacedBlock placement) { }
    /** Right-click fallback after held items have had a chance to use the interaction. */
    default void onUnhandledRightClick(PlayerInteractEvent event, PlacedBlock placement) { }
    default void onBlockBreak(BlockBreakEvent event, PlacedBlock placement) { }
    /** Observe a break after protection handlers have allowed it. */
    default void onBlockBreakAllowed(BlockBreakEvent event, PlacedBlock placement) { }
    default void onBlockDamage(BlockDamageEvent event, PlacedBlock placement) { }

    /** Called when Bukkit attempts to place a block at a marked position. */
    default void onBlockPlace(BlockPlaceEvent event, PlacedBlock placement) { }

    default void onBlockExplode(BlockExplodeEvent event, PlacedBlock placement) { }
    default void onEntityExplode(EntityExplodeEvent event, PlacedBlock placement) { }
    default void onCustomBlockDamage(Player player, PlacedBlock placement, ItemStack item, int ticks) { }

    /** Return true after using up one charge of a watering can. The player may build here. */
    default boolean onWater(PlacedBlock placement) {
        return false;
    }

    /** Opt in to scheduled ticks for root blocks of this type. */
    interface Ticking extends BlockBehavior {
        /** Return the minimum delay before another scheduled tick, or zero for every rotation. */
        Duration tick(PlacedBlock placement, Instant now);
    }

    /** A root with persistent renderers that can be reconciled once entities load. */
    interface Rendered extends BlockBehavior {
        void onRenderersLoad(PlacedBlock placement);
    }

    /** Parts as well as roots own renderers and receive renderer load callbacks. */
    interface RenderedParts extends Rendered { }
}
