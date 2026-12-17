package com.cavetale.mytems.block;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitTask;
import static com.cavetale.mytems.MytemsPlugin.plugin;

/** Spread one rotation of all tracked roots over ten seconds at normal TPS. */
@RequiredArgsConstructor
final class BlockTicker {
    private static final int ROTATION_TICKS = 200;
    private static final int MAX_BLOCKS_PER_TICK = 64;

    private final Predicate<PlacedBlock> isCurrent;
    private final SequencedMap<Block, Entry> roots = new LinkedHashMap<>();
    private final Map<ChunkKey, Set<Block>> chunks = new HashMap<>();
    private BukkitTask task;
    private int remainder;

    void enable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin(), () -> tick(Instant.now()), 1L, 1L);
    }

    void disable() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        chunks.clear();
        roots.clear();
        remainder = 0;
    }

    void track(final PlacedBlock placement) {
        if (!(placement.type().behavior() instanceof BlockBehavior.Ticking behavior)) return;
        final Block block = placement.block();
        final Chunk chunk = block.getChunk();
        chunks.computeIfAbsent(ChunkKey.of(chunk), ignored -> new HashSet<>()).add(block);
        roots.put(block, new Entry(placement, behavior, chunk));
    }

    void untrack(final Block block) {
        final Entry entry = roots.remove(block);
        if (entry == null) return;
        final ChunkKey key = ChunkKey.of(entry.chunk);
        final Set<Block> blocks = chunks.get(key);
        blocks.remove(block);
        if (blocks.isEmpty()) chunks.remove(key);
    }

    void untrack(final Chunk chunk) {
        final Set<Block> blocks = chunks.remove(ChunkKey.of(chunk));
        if (blocks != null) blocks.forEach(roots::remove);
    }

    void untrackWorld(final UUID worldId) {
        chunks.entrySet().removeIf(entry -> {
                if (!entry.getKey().worldId().equals(worldId)) return false;
                entry.getValue().forEach(roots::remove);
                return true;
            });
    }

    List<Block> nearbyRoots(final BlockBehavior behavior, final Location center, final int radius) {
        final UUID world = center.getWorld().getUID();
        final List<Block> result = new ArrayList<>();
        final int maxX = (center.getBlockX() + radius) >> 4;
        final int maxZ = (center.getBlockZ() + radius) >> 4;
        for (int x = (center.getBlockX() - radius) >> 4; x <= maxX; x += 1) {
            for (int z = (center.getBlockZ() - radius) >> 4; z <= maxZ; z += 1) {
                final Set<Block> blocks = chunks.get(new ChunkKey(world, x, z));
                if (blocks == null) continue;
                for (Block block : blocks) {
                    final Entry entry = roots.get(block);
                    if (entry.behavior != behavior || !entry.chunk.isLoaded()) continue;
                    if (block.getLocation().add(0.5, 0.5, 0.5).distanceSquared(center) <= radius * radius
                        && isCurrent.test(entry.placement)) {
                        result.add(block);
                    }
                }
            }
        }
        return result;
    }

    void tick(final Instant now) {
        // Carry fractional visits so even a single root gets one turn per rotation.
        remainder += roots.size();
        final int budget = Math.min(MAX_BLOCKS_PER_TICK, remainder / ROTATION_TICKS);
        remainder %= ROTATION_TICKS;
        for (int i = 0; i < budget && !roots.isEmpty(); i += 1) {
            final Map.Entry<Block, Entry> first = roots.firstEntry();
            final Entry entry = first.getValue();
            // Rotate before dispatch so callbacks can remove or replace their own placement.
            roots.putLast(first.getKey(), entry);
            if (now.isBefore(entry.eligibleAt)) continue;
            if (!entry.chunk.isLoaded()) {
                untrack(entry.chunk);
                continue;
            }
            if (entry.chunk.getLoadLevel() != Chunk.LoadLevel.ENTITY_TICKING) continue;
            if (!isCurrent.test(entry.placement)) {
                untrack(first.getKey());
                continue;
            }
            entry.eligibleAt = now.plus(entry.behavior.tick(entry.placement, now));
        }
    }

    private record ChunkKey(UUID worldId, int x, int z) {
        static ChunkKey of(final Chunk chunk) {
            return new ChunkKey(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ());
        }
    }

    @RequiredArgsConstructor
    private static final class Entry {
        private final PlacedBlock placement;
        private final BlockBehavior.Ticking behavior;
        private final Chunk chunk;
        private Instant eligibleAt = Instant.MIN;
    }
}
