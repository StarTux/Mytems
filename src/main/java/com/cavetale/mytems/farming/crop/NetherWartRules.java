package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
import java.time.Instant;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;

public record NetherWartRules(Habitat habitat, int growthDays, HarvestYield yield) implements CropRules {
    public enum Habitat {
        HOT_OVERWORLD, NETHER, BASALT_DELTAS;

        public String description() {
            return switch (this) {
            case HOT_OVERWORLD -> "a hot Overworld climate";
            case NETHER -> "the Nether";
            case BASALT_DELTAS -> "the Nether's Basalt Deltas";
            };
        }

        boolean allows(final Block soil) {
            final World.Environment environment = soil.getWorld().getEnvironment();
            return switch (this) {
            case HOT_OVERWORLD -> environment == World.Environment.NORMAL && Climate.of(soil) == Climate.HOT;
            case NETHER -> environment == World.Environment.NETHER;
            case BASALT_DELTAS -> environment == World.Environment.NETHER && soil.getBiome() == Biome.BASALT_DELTAS;
            };
        }
    }

    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.SOUL_SAND;
    }

    @Override
    public int regrowthDays() {
        return 0;
    }

    static boolean hasLavaSource(final Block soil) {
        final World world = soil.getWorld();
        for (int dx = -1; dx <= 1; dx += 1) {
            for (int dz = -1; dz <= 1; dz += 1) {
                if (!world.isChunkLoaded((soil.getX() + dx) >> 4, (soil.getZ() + dz) >> 4)) continue;
                for (int dy = -1; dy <= 1; dy += 1) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    final int y = soil.getY() + dy;
                    if (y < world.getMinHeight() || y >= world.getMaxHeight()) continue;
                    final Block block = soil.getRelative(dx, dy, dz);
                    if (block.getType() == Material.LAVA && block.getBlockData() instanceof Levelled lava
                        && lava.getLevel() == 0) return true;
                }
            }
        }
        return false;
    }

    private String habitatProblem(final Block soil) {
        return habitat.allows(soil) ? null : "Needs " + habitat.description() + ".";
    }

    @Override
    public String plantingProblem(final Block soil, final Instant now) {
        return habitatProblem(soil);
    }

    @Override
    public String growthProblem(final Block soil) {
        final String problem = habitatProblem(soil);
        if (problem != null) return problem;
        return hasLavaSource(soil) ? null : "Needs a lava source next to the soul sand. Diagonals count.";
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant on soul sand in " + habitat.description() + "."
                       + " Keep a lava source touching the soul sand, even diagonally."
                       + " Left-click the soil to harvest " + yield.describe()
                       + " after " + PlantLore.growthTime(growthDays) + ".");
    }
}
