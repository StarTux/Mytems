package com.cavetale.mytems.farming;

import org.bukkit.Material;

public interface CropRules extends PlantRules {
    int growthDays();
    int regrowthDays();
    HarvestYield yield();
    boolean accepts(Material soil);

    default int emittedLight(final int stage) {
        return 0;
    }

    default boolean doesRegrow() {
        return regrowthDays() > 0;
    }
}
