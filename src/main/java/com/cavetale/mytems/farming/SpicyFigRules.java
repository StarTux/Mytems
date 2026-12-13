package com.cavetale.mytems.farming;

import org.bukkit.Material;

public record SpicyFigRules(int growthDays, int regrowthDays, HarvestYield yield) implements CropRules {
    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.CRIMSON_NYLIUM || soil == Material.WARPED_NYLIUM;
    }
}
