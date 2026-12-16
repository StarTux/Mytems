package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.season.GrowingSeason;
import org.bukkit.Material;

public record MushroomRules(GrowingSeason growingSeason, int maxLight, int wateringDays, int maturityDays,
                            CropProductionRules production, CropLifetime lifetime, HarvestYield yield) implements SeasonalCropRules {
    public MushroomRules {
        if (maxLight < 0 || maxLight > 15 || wateringDays < 1 || maturityDays < 1
            || production == null || production.wateringDays() < 1) {
            throw new IllegalArgumentException("Invalid mushroom growth rules");
        }
        SeasonalCropRules.validateProduction(growingSeason, production);
    }

    @Override
    public int growthDays() {
        return maturityDays + production.days();
    }

    @Override
    public int regrowthDays() {
        return production.days();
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
    public String lightProblem() {
        return "Too much light.";
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant on podzol, mycelium or moss. Keep sky and block light at "
                       + maxLight + " or below.");
        lore.paragraph("Water every " + PlantLore.growthTime(wateringDays) + " while growing and every "
                       + PlantLore.growthTime(production.wateringDays()) + " during production.");
        lore.plantingWindows(growingSeason);
        if (!production.season().equals(growingSeason)) {
            lore.paragraph("Produces in " + production.season().describe() + ".");
        }
        lore.paragraph("Right-click the soil to harvest " + yield.describe()
                       + " after " + PlantLore.growthTime(growthDays()) + ". Regrows in "
                       + PlantLore.growthTime(regrowthDays()) + ".");
        lore.paragraph("Up to " + maxHarvests() + (perennial() ? " harvests per growing season." : " harvests per planting."));
    }
}
