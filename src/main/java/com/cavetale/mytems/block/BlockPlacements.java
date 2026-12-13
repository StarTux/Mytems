package com.cavetale.mytems.block;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.worldmarker.block.BlockMarker;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.MytemsPlugin.plugin;

@RequiredArgsConstructor
public final class BlockPlacements implements Listener {
    private final BlockRegistry registry;
    private final Map<ChunkKey, Map<Block, PlacedBlock>> chunks = new HashMap<>();
    private final BlockTicker ticker = new BlockTicker(this::isCurrent);
    @Getter private final BlockRenderers renderers = new BlockRenderers(this);

    void enable() {
        Bukkit.getPluginManager().registerEvents(this, plugin());
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                onChunkLoad(chunk);
            }
        }
        renderers.enable();
        ticker.enable();
    }

    void disable() {
        ticker.disable();
        renderers.disable();
        for (ChunkKey key : List.copyOf(chunks.keySet())) unload(key);
    }

    private record ChunkKey(UUID world, int x, int z) {
        static ChunkKey of(final Chunk chunk) {
            return new ChunkKey(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ());
        }

        static ChunkKey of(final Block block) {
            return new ChunkKey(block.getWorld().getUID(), block.getX() >> 4, block.getZ() >> 4);
        }
    }

    private boolean isCurrent(final PlacedBlock placement) {
        return findAt(placement.block()) == placement;
    }

    /** Find loaded tickable roots within a sphere without loading more chunks. */
    public List<Block> nearbyRoots(final BlockBehavior behavior, final Location center, final int radius) {
        return ticker.nearbyRoots(behavior, center, radius);
    }

    /** Return the shared placement, or null without loading its chunk. */
    public PlacedBlock findAt(final Block block) {
        final Map<Block, PlacedBlock> entries = chunks.get(ChunkKey.of(block));
        return entries != null ? entries.get(block) : null;
    }

    public PersistentDataContainer getTag(final Block block) {
        final PlacedBlock placement = findAt(block);
        return placement != null ? placement.getTag() : null;
    }

    public PersistentDataContainer editTag(final Block block, final Predicate<PersistentDataContainer> editor) {
        final PlacedBlock placement = findAt(block);
        return placement != null ? placement.editTag(editor) : null;
    }

    /** Check whether this block is marked with the given registered type. */
    public boolean isAt(final Block block, final BlockType type) {
        final PlacedBlock placement = findAt(block);
        return placement != null && placement.type() == type;
    }

    /** Check for any marker ID, including one owned by another plugin. */
    public boolean isMarked(final Block block) {
        return findAt(block) != null || BlockMarker.hasId(block);
    }

    /** Mark a root or a standalone block. */
    public void place(final Block block, final BlockType type) {
        place(block, block, type);
    }

    /** Mark a part and save its root link before announcing placement. */
    public void place(final Block block, final Block root, final BlockType type) {
        if (isAt(block, type) && root.equals(findAt(block).root())) return;
        if (!block.equals(root) && (!isAt(root, type) || !root.equals(findAt(root).root()))) {
            throw new IllegalArgumentException("Invalid root for " + type.id() + ": " + root);
        }
        placeWithParent(block, root, type);
    }

    /** Mark a part and link it to an existing part of the same placement. */
    public void placeWithParent(final Block block, final Block parent, final BlockType type) {
        if (registry.getType(type.id()) != type) {
            throw new IllegalArgumentException("Unregistered block type: " + type.id());
        }
        if (!block.getWorld().equals(parent.getWorld())) {
            throw new IllegalArgumentException("Block and parent are in different worlds");
        }
        final PlacedBlock existing = findAt(block);
        if (existing != null && existing.type() == type && (block.equals(parent)
                                                           ? block.equals(existing.root())
                                                           : parent.equals(existing.parent()))) return;
        final String existingId = BlockMarker.getId(block);
        if (existingId != null) {
            throw new IllegalStateException("Block already marked: " + block + " (" + existingId + ")");
        }
        final boolean part = !block.equals(parent);
        if (part && (!isAt(parent, type) || findAt(parent).root() == null)) {
            throw new IllegalArgumentException("Unlinked parent for " + type.id() + ": " + parent);
        }
        BlockMarker.getTag(block, part, tag -> {
                if (part) {
                    final Vec3i offset = Vec3i.of(parent).subtract(Vec3i.of(block));
                    tag.set(plugin().namespacedKey("parent"), PersistentDataType.INTEGER_ARRAY, offset.toArray());
                } else {
                    tag.remove(plugin().namespacedKey("parent"));
                }
                tag.remove(plugin().namespacedKey("origin"));
                return true;
            });
        BlockMarker.setId(block, type.id());
        final PlacedBlock placement = new PlacedBlock(this, block, type, BlockMarker.getTag(block));
        chunks.computeIfAbsent(ChunkKey.of(block), ignored -> new HashMap<>()).put(block, placement);
        if (!part && type.behavior() instanceof BlockBehavior.Rendered) renderers.prepare(placement);
        if (!part) ticker.track(placement);
        type.behavior().onPlaced(placement);
    }

    /** Clear the placement's marker and metadata if its type still matches. */
    public boolean remove(final Block block, final BlockType type) {
        if (!isAt(block, type)) return false;
        if (!BlockMarker.clearTag(block)) return false;
        ticker.untrack(block);
        final ChunkKey key = ChunkKey.of(block);
        final Map<Block, PlacedBlock> entries = chunks.get(key);
        final PlacedBlock placement = entries.remove(block);
        if (entries.isEmpty()) chunks.remove(key);
        type.behavior().onRemoved(placement);
        return true;
    }

    static Block findParent(final Block block, final PersistentDataContainer tag) {
        final int[] parent = tag.get(plugin().namespacedKey("parent"), PersistentDataType.INTEGER_ARRAY);
        final int[] link = parent != null ? parent : tag.get(plugin().namespacedKey("origin"), PersistentDataType.INTEGER_ARRAY);
        if (link == null) return block;
        if (link.length != 3) return null;
        final Vec3i vector = Vec3i.of(link);
        final Vec3i target = parent != null ? Vec3i.of(block).add(vector) : vector;
        final World world = block.getWorld();
        if (target.y < world.getMinHeight() || target.y >= world.getMaxHeight()) return null;
        final Block result = target.toBlock(world);
        return result.equals(block) ? null : result;
    }

    Block findRoot(final PlacedBlock placement) {
        if (!isCurrent(placement)) return null;
        final Set<Block> visited = new HashSet<>();
        PlacedBlock current = placement;
        while (visited.add(current.block())) {
            final Block next = findParent(current.block(), current.getTag());
            if (next == null) return null;
            if (next.equals(current.block())) return next;
            current = findAt(next);
            if (current == null || current.type() != placement.type()) return null;
        }
        return null;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onChunkLoad(final ChunkLoadEvent event) {
        onChunkLoad(event.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onChunkUnload(final ChunkUnloadEvent event) {
        ticker.untrack(event.getChunk());
        unload(ChunkKey.of(event.getChunk()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onWorldUnload(final WorldUnloadEvent event) {
        final UUID world = event.getWorld().getUID();
        ticker.untrackWorld(world);
        for (ChunkKey key : List.copyOf(chunks.keySet())) {
            if (key.world().equals(world)) unload(key);
        }
    }

    private void onChunkLoad(final Chunk chunk) {
        // Publish the whole chunk before resolving links or invoking callbacks.
        final ChunkKey key = ChunkKey.of(chunk);
        final List<PlacedBlock> added = new ArrayList<>();
        for (Map.Entry<Block, String> entry : BlockMarker.getAllBlockIds(chunk).entrySet()) {
            final BlockType type = registry.getType(entry.getValue());
            final Block block = entry.getKey();
            if (type == null || findAt(block) != null) continue;
            final PlacedBlock placement = new PlacedBlock(this, block, type, BlockMarker.getTag(block));
            chunks.computeIfAbsent(key, ignored -> new HashMap<>()).put(block, placement);
            added.add(placement);
        }
        for (PlacedBlock placement : added) {
            if (!isCurrent(placement)) continue;
            final BlockBehavior behavior = placement.type().behavior();
            if (placement.block().equals(findParent(placement.block(), placement.getTag()))) {
                if (behavior instanceof BlockBehavior.Rendered) renderers.prepare(placement);
                ticker.track(placement);
            }
            behavior.onLoad(placement);
        }
    }

    private void unload(final ChunkKey key) {
        final Map<Block, PlacedBlock> entries = chunks.remove(key);
        if (entries == null) return;
        for (PlacedBlock placement : entries.values()) placement.type().behavior().onUnload(placement);
    }

    public void forEachPlacement(final Chunk chunk, final Consumer<PlacedBlock> callback) {
        final Map<Block, PlacedBlock> entries = chunks.get(ChunkKey.of(chunk));
        if (entries == null) return;
        for (PlacedBlock placement : List.copyOf(entries.values())) {
            if (isCurrent(placement)) callback.accept(placement);
        }
    }
}
