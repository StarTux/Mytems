package com.cavetale.mytems.block;

import com.cavetale.worldmarker.block.BlockMarker;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;

/** A registered marker at a world position. Each part has its own marker. */
public record PlacedBlock(Block block, BlockType type) {
    /** Return the immediate parent position, or null for a root or invalid link. */
    public Block parent() {
        final PersistentDataContainer tag = BlockMarker.getTag(block);
        if (tag == null) return null;
        final Block parent = BlockPlacements.findParent(block, tag);
        return block.equals(parent) ? null : parent;
    }

    /** Return the root, or null if its link is invalid or its chunk is unloaded. */
    public Block root() {
        return BlockPlacements.findRoot(this);
    }
}
