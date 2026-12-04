package com.cavetale.mytems.block;

import org.bukkit.block.Block;

/** A registered marker at a world position. Each part has its own marker. */
public record PlacedBlock(Block block, BlockType type) {
    /** Return the root, or null if its link is invalid or its chunk is unloaded. */
    public Block root() {
        return BlockPlacements.findRoot(this);
    }
}
