package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
import java.time.Instant;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

public record GlowrootRules(int growthDays, int minBlockLight, HarvestYield yield) implements CropRules {
    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.ROOTED_DIRT;
    }

    @Override
    public int regrowthDays() {
        return 0;
    }

    @Override
    public int emittedLight(final int stage) {
        return stage * 3;
    }

    @Override
    public String plantingProblem(final Block soil, final Instant now) {
        return soil.getWorld().getEnvironment() == World.Environment.NORMAL ? null : "Glowroot grows in the Overworld.";
    }

    @Override
    public String growthProblem(final Block soil) {
        final Block above = soil.getRelative(0, 1, 0);
        if (above.getLightFromSky() > 0) return "Block all skylight to grow.";
        return above.getLightFromBlocks() >= minBlockLight ? null : "Needs block light of at least " + minBlockLight + ".";
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant on rooted dirt with zero skylight and block light of at least "
                       + minBlockLight + ". Glowroot shines brighter as it grows."
                       + " Left-click the soil to harvest " + yield.describe()
                       + " after " + PlantLore.growthTime(growthDays) + ".");
    }
}
