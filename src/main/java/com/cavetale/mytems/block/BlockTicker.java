package com.cavetale.mytems.block;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.SequencedMap;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitTask;
import static com.cavetale.mytems.MytemsPlugin.plugin;

/** Samples occupied chunks and rotates through them and their tickable roots. */
@RequiredArgsConstructor
final class BlockTicker {
    private static final int MAX_CHUNKS_PER_TICK = 256;
    private static final int MAX_BLOCKS_PER_TICK = 64;

    private final Predicate<PlacedBlock> isMarked;
    private final SequencedMap<ChunkKey, TickChunk> chunks = new LinkedHashMap<>();
    private final Random random = new Random();
    private BukkitTask task;
    private long turn;

    void enable() {
        task = Bukkit.getScheduler().runTaskTimer(plugin(), () -> tick(world -> world.getGameRuleValue(GameRule.RANDOM_TICK_SPEED)), 1L, 1L);
    }

    void disable() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        chunks.clear();
    }

    void track(final PlacedBlock placement) {
        if (!(placement.type().behavior() instanceof BlockBehavior.RandomTicking)) return;
        final Block block = placement.block();
        final ChunkKey key = ChunkKey.of(block);
        chunks.computeIfAbsent(key, ignored -> new TickChunk(block.getChunk())).roots.put(block, placement);
    }

    void untrack(final Block block) {
        final ChunkKey key = ChunkKey.of(block);
        final TickChunk entry = chunks.get(key);
        if (entry == null) return;
        entry.roots.remove(block);
        if (entry.roots.isEmpty()) chunks.remove(key);
    }

    void untrack(final Chunk chunk) {
        chunks.remove(new ChunkKey(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ()));
    }

    void untrackWorld(final UUID worldId) {
        chunks.keySet().removeIf(key -> key.worldId().equals(worldId));
    }

    void tick(final ToIntFunction<World> randomTickSpeed) {
        if (chunks.isEmpty()) return;
        final Instant now = Instant.now();
        turn += 1;
        final int chunkBudget = Math.min(chunks.size(), MAX_CHUNKS_PER_TICK);
        int blockBudget = MAX_BLOCKS_PER_TICK;
        for (int i = 0; i < chunkBudget && blockBudget > 0 && !chunks.isEmpty(); i += 1) {
            final Map.Entry<ChunkKey, TickChunk> next = chunks.firstEntry();
            final TickChunk entry = next.getValue();
            if (entry.lastTurn == turn) break;
            if (!entry.chunk.isLoaded()) {
                chunks.remove(next.getKey());
                continue;
            }
            // Rotate before dispatch so callbacks can update or remove this chunk.
            chunks.putLast(next.getKey(), entry);
            entry.lastTurn = turn;
            if (entry.chunk.getLoadLevel() != Chunk.LoadLevel.ENTITY_TICKING) continue;
            final int speed = randomTickSpeed.applyAsInt(entry.chunk.getWorld());
            if (speed < 1) continue;
            final int roots = entry.roots.size();
            final int draws = countHits(speed, roots, entry.volume, Math.min(blockBudget, roots));
            for (int j = 0; j < draws && chunks.get(next.getKey()) == entry; j += 1) {
                final Map.Entry<Block, PlacedBlock> root = entry.roots.pollFirstEntry();
                final PlacedBlock placement = root.getValue();
                entry.roots.putLast(root.getKey(), placement);
                blockBudget -= 1;
                if (!isMarked.test(placement)) {
                    untrack(root.getKey());
                    continue;
                }
                final BlockBehavior.RandomTicking behavior = (BlockBehavior.RandomTicking) placement.type().behavior();
                behavior.randomTick(placement, now);
            }
        }
    }

    /** Sample hits by skipping failed draws, with work bounded even at a high random tick speed. */
    private int countHits(final int draws, final int roots, final int volume, final int budget) {
        final double logMiss = Math.log1p(-(double) roots / volume);
        int remaining = draws;
        int hits = 0;
        while (hits < budget && remaining > 0) {
            final long misses = (long) (Math.log1p(-random.nextDouble()) / logMiss);
            if (misses >= remaining) break;
            remaining -= (int) misses + 1;
            hits += 1;
        }
        return hits;
    }

    private record ChunkKey(UUID worldId, int x, int z) {
        static ChunkKey of(final Block block) {
            return new ChunkKey(block.getWorld().getUID(), block.getX() >> 4, block.getZ() >> 4);
        }
    }

    private static final class TickChunk {
        private final Chunk chunk;
        private final int volume;
        private final SequencedMap<Block, PlacedBlock> roots = new LinkedHashMap<>();
        private long lastTurn;

        TickChunk(final Chunk chunk) {
            this.chunk = chunk;
            this.volume = (chunk.getWorld().getMaxHeight() - chunk.getWorld().getMinHeight()) * 16 * 16;
        }
    }
}
