package com.cavetale.mytems.block;

import com.cavetale.worldmarker.block.BlockMarker;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

/** One instance per loaded marker, shared by all callbacks on the server thread. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class PlacedBlock {
    private final BlockPlacements placements;
    private final Block block;
    private final BlockType type;
    /** Live cached tag. Call save after editing it directly. */
    @Getter private final PersistentDataContainer tag;
    private Map<Class<?>, Object> customData;

    /** Return the cached placement or null without loading the chunk. */
    public static PlacedBlock at(final Block block) {
        return blockRegistry().getPlacements().findAt(block);
    }

    public Block block() {
        return block;
    }

    public BlockType type() {
        return type;
    }

    /** Persist the entire cached tag, including key removals. Never write through a stale reference. */
    public void save() {
        if (placements.findAt(block) != this) throw new IllegalStateException("Inactive placement at " + block);
        BlockMarker.getTag(block, false, stored -> {
                for (NamespacedKey key : stored.getKeys()) {
                    if (!tag.has(key)) stored.remove(key);
                }
                tag.copyTo(stored, true);
                return true;
            });
    }

    /** Return true from the editor when it changed the live tag and needs it saved. */
    public PersistentDataContainer editTag(final Predicate<PersistentDataContainer> editor) {
        if (editor.test(tag)) save();
        return tag;
    }

    /** Transient behavior data lives only for this placement's loaded lifetime. */
    public <T> T getCustomData(final Class<T> key) {
        return customData != null ? key.cast(customData.get(key)) : null;
    }

    /** Supply missing data lazily and cache any non-null result. */
    public <T> T getCustomData(final Class<T> key, final Supplier<? extends T> supplier) {
        final T cached = getCustomData(key);
        if (cached != null) return cached;
        final T value = supplier.get();
        if (value != null) setCustomData(key, value);
        return value;
    }

    /** Pass null to forget this entry. */
    public <T> void setCustomData(final Class<T> key, final T value) {
        if (value == null) {
            if (customData != null) customData.remove(key);
            return;
        }
        if (customData == null) customData = new HashMap<>();
        customData.put(key, key.cast(value));
    }

    /** Return the immediate parent position, or null for a root or invalid link. */
    public Block parent() {
        final Block parent = BlockPlacements.findParent(block, tag);
        return block.equals(parent) ? null : parent;
    }

    /** Return the root, or null for an invalid link or an unloaded placement. */
    public Block root() {
        return placements.findRoot(this);
    }
}
