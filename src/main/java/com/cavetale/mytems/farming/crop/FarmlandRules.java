package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.season.SeasonSchedule;
import org.bukkit.Material;

public record FarmlandRules(SeasonSchedule planting, SeasonSchedule growth, WateringNeed watering,
                            int growthDays, int regrowthDays, CropLifetime lifetime, HarvestYield yield) implements SeasonalCropRules {
    public FarmlandRules {
        if (growthDays < 1 || regrowthDays < 0 || regrowthDays > growthDays) {
            throw new IllegalArgumentException("Invalid farmland growth rules");
        }
    }

    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.FARMLAND;
    }

    @Override
    public boolean allowsLight(final int sky, final int block) {
        return sky >= CropTick.MINIMUM_SKY_LIGHT;
    }
}
