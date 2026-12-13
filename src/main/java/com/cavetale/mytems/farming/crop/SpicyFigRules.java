package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import java.time.Instant;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

public record SpicyFigRules(int growthDays, int regrowthDays, HarvestYield yield) implements CropRules {
    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.CRIMSON_NYLIUM || soil == Material.WARPED_NYLIUM;
    }

    private String habitatProblem(final Block soil) {
        return soil.getWorld().getEnvironment() == World.Environment.NETHER ? null : "This crop grows in the Nether.";
    }

    @Override
    public String plantingProblem(final Block soil, final Instant now) {
        return habitatProblem(soil);
    }

    @Override
    public String growthProblem(final Block soil) {
        return habitatProblem(soil);
    }
}
