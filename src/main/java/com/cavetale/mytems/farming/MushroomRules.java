package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.season.SeasonSchedule;
import org.bukkit.Material;

public record MushroomRules(SeasonSchedule planting, int maxLight, int growthDays,
                            int regrowthDays, HarvestYield yield) implements SeasonalCropRules {
    public MushroomRules {
        if (maxLight < 0 || maxLight > 15 || regrowthDays < 1 || regrowthDays > growthDays) {
            throw new IllegalArgumentException("Invalid mushroom growth rules");
        }
    }

    @Override
    public SeasonSchedule growth() {
        return planting;
    }

    @Override
    public boolean perennial() {
        return true;
    }

    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.PODZOL || soil == Material.MYCELIUM || soil == Material.MOSS_BLOCK;
    }

    @Override
    public boolean allowsLight(final int sky, final int block) {
        return Math.max(sky, block) <= maxLight;
    }
}
