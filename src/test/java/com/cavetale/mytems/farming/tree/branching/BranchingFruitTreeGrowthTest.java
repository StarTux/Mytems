package com.cavetale.mytems.farming.tree.branching;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class BranchingFruitTreeGrowthTest {
    @Test
    public void treeSizeVariesAndSurvivesReload() {
        final Set<Integer> heights = new HashSet<>();
        final Set<Integer> rootSizes = new HashSet<>();
        for (int i = 0; i < 32; i += 1) {
            final String tree = new UUID(0L, 123456789L * i).toString();
            final BranchingFruitTreeGrowth growth = BranchingFruitTreeGrowth.of(tree, BranchingTreeProfile.OAK);
            assertEquals(growth, BranchingFruitTreeGrowth.of(tree, BranchingTreeProfile.OAK));
            heights.add(growth.height());
            rootSizes.add(growth.roots());
            final Set<Integer> positions = new HashSet<>();
            for (int dy = -BranchingFruitTreeGrowth.DEPTH; dy <= growth.height() + 5; dy += 1) {
                for (int dx = -BranchingFruitTreeGrowth.RADIUS; dx <= BranchingFruitTreeGrowth.RADIUS; dx += 1) {
                    for (int dz = -BranchingFruitTreeGrowth.RADIUS; dz <= BranchingFruitTreeGrowth.RADIUS; dz += 1) {
                        final int index = growth.siteIndex(dx, dy, dz);
                        if (index >= 0) assertTrue(positions.add(index));
                    }
                }
            }
        }
        assertTrue(heights.size() > 1);
        assertTrue(rootSizes.size() > 1);
    }

    @Test
    public void branchOddsIncreaseAfterMisses() {
        assertEquals(30, BranchingFruitTreeGrowth.branchChance(0));
        assertEquals(60, BranchingFruitTreeGrowth.branchChance(1));
        assertEquals(90, BranchingFruitTreeGrowth.branchChance(2));
        assertEquals(90, BranchingFruitTreeGrowth.branchChance(3));
    }
}
