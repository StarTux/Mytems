package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.season.GrowingSeason;
import com.cavetale.mytems.farming.season.SeasonWindow;
import org.bukkit.Material;

public record FarmlandRules(GrowingSeason growingSeason, int wateringDays,
                            int maturityDays, CropProductionRules production, CropLifetime lifetime, HarvestYield yield) implements SeasonalCropRules {
    public FarmlandRules {
        if (wateringDays < 1 || maturityDays < 1) {
            throw new IllegalArgumentException("Invalid farmland growth rules");
        }
        if (production != null && !production.season().equals(growingSeason)) {
            for (final Climate climate : Climate.values()) {
                for (final SeasonWindow window : SeasonWindow.values()) {
                    if (production.season().allows(climate, window) && !growingSeason.allows(climate, window)) {
                        throw new IllegalArgumentException("Production outside growing season");
                    }
                }
            }
        }
    }

    public FarmlandRules(final GrowingSeason season, final int wateringDays, final int growthDays, final HarvestYield yield) {
        this(season, wateringDays, growthDays, null, CropLifetime.ANNUAL, yield);
    }

    /** Same season and watering throughout. The first harvest includes the first production cycle. */
    public static FarmlandRules repeating(final GrowingSeason season, final int wateringDays, final int firstHarvestDays,
                                          final int productionDays, final int maxHarvests, final CropLifetime lifetime,
                                          final HarvestYield yield) {
        return new FarmlandRules(season, wateringDays, firstHarvestDays - productionDays,
                                 new CropProductionRules(season, productionDays, wateringDays, maxHarvests), lifetime, yield);
    }

    @Override
    public int growthDays() {
        return maturityDays + regrowthDays();
    }

    @Override
    public int regrowthDays() {
        return production == null ? 0 : production.days();
    }

    @Override
    public int maxHarvests() {
        return production == null ? 1 : production.maxHarvests();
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
        lore.paragraph("Plant on farmland with daylight and water every " + PlantLore.growthTime(wateringDays)
                       + " for a yield of " + yield.describe() + " after "
                       + PlantLore.growthTime(growthDays()) + " of growth.");
        lore.plantingWindows(growingSeason);
        lore.section();
        if (doesRegrow()) {
            if (maxHarvests() == 1) {
                lore.paragraph("Right-click the farmland to harvest once per growing season.");
            } else {
                lore.paragraph("Right-click the farmland to harvest. Regrowth takes " + PlantLore.growthTime(regrowthDays()) + ".");
            }
            if (!production.season().equals(growingSeason)) {
                lore.paragraph("Produces in " + production.season().describe() + ".");
            }
            if (production.wateringDays() != wateringDays) {
                lore.paragraph(production.wateringDays() == 0 ? "No watering needed after maturity."
                               : "During production, water every " + PlantLore.growthTime(production.wateringDays()) + ".");
            }
            if (maxHarvests() > 1 && maxHarvests() != CropProductionRules.UNLIMITED) {
                lore.paragraph("Up to " + maxHarvests() + (perennial() ? " harvests per growing season." : " harvests per plant."));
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
