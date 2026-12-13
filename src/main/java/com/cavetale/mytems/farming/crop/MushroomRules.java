package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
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
    public boolean accepts(final Material soil) {
        return soil == Material.PODZOL || soil == Material.MYCELIUM || soil == Material.MOSS_BLOCK;
    }

    @Override
    public boolean allowsLight(final int sky, final int block) {
        return Math.max(sky, block) <= maxLight;
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant on podzol, mycelium or moss. Keep sky and block light at "
                       + maxLight + " or below. No watering needed.");
        lore.plantingWindows(planting);
        lore.paragraph("Right-click the soil to harvest " + yield.describe()
                       + " after " + PlantLore.growthTime(growthDays) + ". Regrows in "
                       + PlantLore.growthTime(regrowthDays) + ".");
    }
}
