package com.cavetale.mytems.farming;

import org.bukkit.Material;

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

    public boolean allowsLight(final int sky, final int block) {
        return sky == 0 && block >= minBlockLight;
    }
}
