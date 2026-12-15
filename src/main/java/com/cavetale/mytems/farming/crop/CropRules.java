package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantRules;
import java.time.Instant;
import org.bukkit.Material;
import org.bukkit.block.Block;

public sealed interface CropRules extends PlantRules
    permits SeasonalCropRules, DragonbloomRules, EndStoneRules, GlowrootRules, NetherWartRules, SpicyFigRules {
    int growthDays();
    int regrowthDays();
    HarvestYield yield();
    boolean accepts(Material soil);
    String plantingProblem(Block soil, Instant now);
    String growthProblem(Block soil);

    default int wateringDays() {
        return 0;
    }

    default int emittedLight(final int stage) {
        return 0;
    }

    /** The first harvest includes plant growth and one production cycle. */
    default int maturityDays() {
        return growthDays() - regrowthDays();
    }

    default int maxHarvests() {
        return CropProductionRules.UNLIMITED;
    }

    default boolean doesRegrow() {
        return regrowthDays() > 0;
    }
}
