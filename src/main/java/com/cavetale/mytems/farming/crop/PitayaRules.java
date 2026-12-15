package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.season.GrowingSeason;
import org.bukkit.Material;

public record PitayaRules(GrowingSeason growingSeason, int wateringDays, int maturityDays,
                          CropProductionRules production, CropLifetime lifetime, HarvestYield yield) implements SeasonalCropRules {
    public PitayaRules {
        if (wateringDays < 0 || maturityDays < 1 || production == null) throw new IllegalArgumentException("Invalid pitaya rules");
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
        return soil == Material.SAND || soil == Material.RED_SAND;
    }

    @Override
    public boolean allowsLight(final int sky, final int block) {
        return sky >= CropTick.MINIMUM_SKY_LIGHT;
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant on sand or red sand in daylight with two blocks of space."
                       + " Water every " + PlantLore.growthTime(wateringDays) + " while growing and every "
                       + PlantLore.growthTime(production.wateringDays()) + " during production.");
        lore.plantingWindows(growingSeason);
        lore.paragraph("Produces in " + production.season().describe() + ".");
        lore.paragraph("Right-click the sand to harvest " + yield.describe() + " after "
                       + PlantLore.growthTime(growthDays()) + ". Regrows in " + PlantLore.growthTime(regrowthDays())
                       + ". Up to " + maxHarvests() + " harvests per season.");
    }
}
