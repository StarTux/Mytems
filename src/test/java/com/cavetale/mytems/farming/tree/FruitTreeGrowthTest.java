package com.cavetale.mytems.farming.tree;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class FruitTreeGrowthTest {
    @Test
    public void treeSizeVariesAndSurvivesReload() {
        final Set<Integer> heights = new HashSet<>();
        final Set<Integer> rootSizes = new HashSet<>();
        for (int i = 0; i < 32; i += 1) {
            final String tree = new UUID(0L, 123456789L * i).toString();
            final FruitTreeGrowth growth = FruitTreeGrowth.of(tree, FruitTreeProfile.OAK);
            assertEquals(growth, FruitTreeGrowth.of(tree, FruitTreeProfile.OAK));
            heights.add(growth.height());
            rootSizes.add(growth.roots());
            final Set<Integer> positions = new HashSet<>();
            for (int dy = -FruitTreeGrowth.DEPTH; dy <= growth.height() + 5; dy += 1) {
                for (int dx = -FruitTreeGrowth.RADIUS; dx <= FruitTreeGrowth.RADIUS; dx += 1) {
                    for (int dz = -FruitTreeGrowth.RADIUS; dz <= FruitTreeGrowth.RADIUS; dz += 1) {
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
    public void lifetimeWoodAllowanceIsOneQuarterOfTargetRoundedDown() {
        assertEquals(5, new FruitTreeGrowth(4, 4, 14).lifetimeLogLimit());
        assertEquals(12, new FruitTreeGrowth(10, 10, 14).lifetimeLogLimit());
        assertEquals(30, new FruitTreeGrowth(8, 24, 14).lifetimeLogLimit());
        assertEquals(50, new FruitTreeGrowth(12, 40, 14).lifetimeLogLimit());
    }

    @Test
    public void branchOddsIncreaseAfterMisses() {
        assertEquals(30, FruitTreeGrowth.branchChance(0));
        assertEquals(60, FruitTreeGrowth.branchChance(1));
        assertEquals(90, FruitTreeGrowth.branchChance(2));
        assertEquals(90, FruitTreeGrowth.branchChance(3));
    }
}
