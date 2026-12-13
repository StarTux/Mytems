package com.cavetale.mytems.farming;

import org.bukkit.Material;

public record ChorusRules(int growthDays, HarvestYield yield) implements CropRules {
    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.END_STONE;
    }

    @Override
    public int regrowthDays() {
        return 0;
    }
}
