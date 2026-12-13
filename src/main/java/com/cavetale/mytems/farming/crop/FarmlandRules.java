package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.season.GrowingSeason;
import org.bukkit.Material;

public record FarmlandRules(GrowingSeason growingSeason, WateringNeed watering,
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

    @Override
    public void addLore(final PlantLore lore) {
        final long hours = watering.getDrinkInterval().toHours();
        lore.paragraph("Plant on farmland with daylight and water every " + (hours == 1 ? "hour" : hours + " hours")
                       + " for a yield of " + yield.describe() + " after "
                       + PlantLore.growthTime(growthDays) + " of growth.");
        lore.plantingWindows(growingSeason);
        lore.section();
        if (doesRegrow()) {
            lore.paragraph("Right-click the farmland to harvest. Regrowth takes " + PlantLore.growthTime(regrowthDays) + ".");
            if (lifetime.maxRegrowths() != CropLifetime.UNLIMITED) {
                lore.paragraph("Up to " + (1 + lifetime.maxRegrowths()) + " harvests per plant.");
            }
        } else {
            lore.paragraph("Left-click the farmland to harvest.");
        }
        if (lifetime.limitedPerennial()) {
            final int count = lifetime.maxDormancies();
            lore.paragraph("Survives " + count + (count == 1 ? " off-season." : " off-seasons."));
        } else if (perennial()) {
            lore.paragraph("This plant keeps its growth in the off-season.");
        }
    }
}
