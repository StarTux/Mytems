package com.cavetale.mytems.farming;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;

public record NetherWartRules(int lavaRadius, int growthDays, HarvestYield yield) implements CropRules {
    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.SOUL_SAND;
    }

    @Override
    public int regrowthDays() {
        return 0;
    }

    public boolean warm(final Block soil) {
        final World world = soil.getWorld();
        if (world.getEnvironment() != World.Environment.NETHER) return false;
        for (int dx = -lavaRadius; dx <= lavaRadius; dx += 1) {
            for (int dz = -lavaRadius; dz <= lavaRadius; dz += 1) {
                if (dx * dx + dz * dz > lavaRadius * lavaRadius) continue;
                if (!world.isChunkLoaded((soil.getX() + dx) >> 4, (soil.getZ() + dz) >> 4)) continue;
                for (int dy = 0; dy >= -1; dy -= 1) {
                    if (soil.getY() + dy < world.getMinHeight()) continue;
                    final Block block = soil.getRelative(dx, dy, dz);
                    if (block.getType() == Material.LAVA && block.getBlockData() instanceof Levelled lava
                        && lava.getLevel() == 0) return true;
                }
            }
        }
        return false;
    }
}
