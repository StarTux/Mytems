package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.season.SeasonSchedule;
import org.bukkit.Material;

public record PitayaRules(SeasonSchedule planting, SeasonSchedule growth,
                          int growthDays, int regrowthDays, HarvestYield yield) implements SeasonalCropRules {
    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.SAND || soil == Material.RED_SAND;
    }

    @Override
    public boolean allowsLight(final int sky, final int block) {
        return sky >= CropTick.MINIMUM_SKY_LIGHT;
    }
}
