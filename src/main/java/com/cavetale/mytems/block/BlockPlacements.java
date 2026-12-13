package com.cavetale.mytems.block;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.worldmarker.block.BlockMarker;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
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
    private final BlockTicker ticker = new BlockTicker(placement -> BlockMarker.hasId(placement.block(), placement.type().id()));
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
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                onChunkUnload(chunk);
            }
        }
    }

    /** Find loaded tickable roots within a sphere without loading more chunks. */
    public List<Block> nearbyRoots(final BlockBehavior behavior, final Location center, final int radius) {
        return ticker.nearbyRoots(behavior, center, radius);
    }

    public PlacedBlock findAt(final Block block) {
        final BlockType type = registry.getType(BlockMarker.getId(block));
        return type != null ? new PlacedBlock(block, type) : null;
    }

    /** Check whether this block is marked with the given registered type. */
    public boolean isAt(final Block block, final BlockType type) {
        return registry.getType(type.id()) == type && BlockMarker.hasId(block, type.id());
    }

    /** Check for any marker ID, including one owned by another plugin. */
    public boolean isMarked(final Block block) {
        return BlockMarker.hasId(block);
    }

    /** Mark a root or a standalone block. */
    public void place(final Block block, final BlockType type) {
        place(block, block, type);
    }

    /** Mark a part and save its root link before announcing placement. */
    public void place(final Block block, final Block root, final BlockType type) {
        if (isAt(block, type) && root.equals(new PlacedBlock(block, type).root())) return;
        if (!block.equals(root) && !root.equals(new PlacedBlock(root, type).root())) {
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
        final String existingId = BlockMarker.getId(block);
        if (existingId != null) {
            if (type.id().equals(existingId) && (block.equals(parent)
                                                ? block.equals(new PlacedBlock(block, type).root())
                                                : parent.equals(new PlacedBlock(block, type).parent()))) return;
            throw new IllegalStateException("Block already marked: " + block + " (" + existingId + ")");
        }
        final boolean part = !block.equals(parent);
        if (part && (!isAt(parent, type) || new PlacedBlock(parent, type).root() == null)) {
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
        final PlacedBlock placement = new PlacedBlock(block, type);
        if (!part && type.behavior() instanceof BlockBehavior.Rendered) renderers.prepare(placement);
        if (!part) ticker.track(placement);
        type.behavior().onPlaced(placement);
    }

    /** Clear the placement's marker and metadata if its type still matches. */
    public boolean remove(final Block block, final BlockType type) {
        if (!isAt(block, type)) return false;
        if (!BlockMarker.clearTag(block)) return false;
        ticker.untrack(block);
        type.behavior().onRemoved(new PlacedBlock(block, type));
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

    static Block findRoot(final PlacedBlock placement) {
        final World world = placement.block().getWorld();
        final String id = placement.type().id();
        final Set<Block> visited = new HashSet<>();
        Block current = placement.block();
        while (visited.add(current)) {
            final PersistentDataContainer tag = BlockMarker.getTag(current);
            if (tag == null) return null;
            final Block next = findParent(current, tag);
            if (next == null) return null;
            if (next.equals(current)) return current;
            if (!world.isChunkLoaded(next.getX() >> 4, next.getZ() >> 4)) return null;
            if (!BlockMarker.hasId(next, id)) return null;
            current = next;
        }
        return null;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onChunkLoad(final ChunkLoadEvent event) {
        onChunkLoad(event.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onChunkUnload(final ChunkUnloadEvent event) {
        onChunkUnload(event.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onWorldUnload(final WorldUnloadEvent event) {
        ticker.untrackWorld(event.getWorld().getUID());
    }

    private void onChunkLoad(final Chunk chunk) {
        forEachPlacement(chunk, placement -> {
                final BlockBehavior behavior = placement.type().behavior();
                if ((behavior instanceof BlockBehavior.Rendered || behavior instanceof BlockBehavior.Ticking)
                    && placement.block().equals(placement.root())) {
                    if (behavior instanceof BlockBehavior.Rendered) renderers.prepare(placement);
                    if (behavior instanceof BlockBehavior.Ticking) ticker.track(placement);
                }
                behavior.onLoad(placement);
            });
    }

    private void onChunkUnload(final Chunk chunk) {
        ticker.untrack(chunk);
        forEachPlacement(chunk, placement -> placement.type().behavior().onUnload(placement));
    }

    public void forEachPlacement(final Chunk chunk, final Consumer<PlacedBlock> callback) {
        for (Map.Entry<Block, String> entry : BlockMarker.getAllBlockIds(chunk).entrySet()) {
            final BlockType type = registry.getType(entry.getValue());
            if (type == null || !BlockMarker.hasId(entry.getKey(), type.id())) continue;
            callback.accept(new PlacedBlock(entry.getKey(), type));
        }
    }
}
