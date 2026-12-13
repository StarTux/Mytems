package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
import java.time.Instant;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

public record EndStoneRules(int growthDays, int regrowthDays, HarvestYield yield) implements CropRules {
    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.END_STONE;
    }

    private String habitatProblem(final Block soil) {
        return soil.getWorld().getEnvironment() == World.Environment.THE_END ? null : "This crop grows in the End.";
    }

    @Override
    public String plantingProblem(final Block soil, final Instant now) {
        return habitatProblem(soil);
    }

    @Override
    public String growthProblem(final Block soil) {
        return habitatProblem(soil);
    }

    @Override
    public void addLore(final PlantLore lore) {
        final String action = doesRegrow() ? "Right-click" : "Left-click";
        final String regrowth = doesRegrow() ? " Regrows in " + PlantLore.growthTime(regrowthDays) + "." : "";
        lore.paragraph("Plant on end stone in the End. " + action + " the end stone to harvest "
                       + yield.describe() + " after " + PlantLore.growthTime(growthDays) + "." + regrowth);
    }
}
