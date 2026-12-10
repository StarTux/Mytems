package com.cavetale.mytems.farming.tree.branching;

import java.util.Random;
import java.util.UUID;
import org.bukkit.block.Block;

record BranchingFruitTreeGrowth(int height, int logs, int roots) {
    static final int RADIUS = 7;
    static final int DEPTH = 5;
    static final int WIDTH = RADIUS * 2 + 1;

    static BranchingFruitTreeGrowth of(final String tree, final BranchingTreeProfile profile) {
        final UUID id = UUID.fromString(tree);
        final Random random = new Random(id.getMostSignificantBits() ^ id.getLeastSignificantBits());
        final int height = random.nextInt(profile.minHeight(), profile.maxHeight() + 1);
        return new BranchingFruitTreeGrowth(height, height * 2 + random.nextInt(8, 24), random.nextInt(14, 26));
    }

    static int branchChance(final int misses) {
        return Math.min(90, 30 * (1 + misses));
    }

    int siteIndex(final int dx, final int dy, final int dz) {
        final int distance = Math.abs(dx) + Math.abs(dz);
        if (dy < -DEPTH || dy > height + 5 || distance > (dy <= 0 ? DEPTH : RADIUS)) return -1;
        return (dy + DEPTH) * WIDTH * WIDTH + (dx + RADIUS) * WIDTH + dz + RADIUS;
    }

    int siteIndex(final Block soil, final Block block) {
        return siteIndex(block.getX() - soil.getX(), block.getY() - soil.getY(), block.getZ() - soil.getZ());
    }
}
