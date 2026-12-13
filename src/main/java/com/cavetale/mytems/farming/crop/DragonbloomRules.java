package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.HarvestYield;
import com.cavetale.mytems.farming.PlantLore;
import io.papermc.paper.world.MoonPhase;
import java.time.Instant;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import static com.cavetale.core.util.CamelCase.toCamelCase;

public record DragonbloomRules(int growthDays, int regrowthDays, HarvestYield yield) implements CropRules {
    private static final long MIDNIGHT = 18000L;
    private static final long ONE_AM = 19000L;

    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.SAND || soil == Material.RED_SAND;
    }

    public static boolean blooms(final World world) {
        return world.getEnvironment() == World.Environment.NORMAL && blooms(world.getMoonPhase(), world.getTime());
    }

    public static boolean blooms(final MoonPhase phase, final long time) {
        return phase == MoonPhase.FULL_MOON && time >= MIDNIGHT && time < ONE_AM;
    }

    static String moonInfo(final World world) {
        final MoonPhase phase = world.getMoonPhase();
        final long time = world.getTime();
        final String name = toCamelCase(" ", phase);
        if (blooms(phase, time)) return name + " · Bloom window ends at 1 AM";
        if (phase == MoonPhase.FULL_MOON && time < MIDNIGHT) return name + " · Bloom window from midnight to 1 AM";
        final int days = MoonPhase.values().length - phase.ordinal();
        return name + " · Next full moon in " + days + (days == 1 ? " Minecraft day" : " Minecraft days");
    }

    @Override
    public String plantingProblem(final Block soil, final Instant now) {
        return soil.getWorld().getEnvironment() == World.Environment.NORMAL && Climate.of(soil) == Climate.HOT
            ? null : "Midnight Dragonbloom needs a hot Overworld climate.";
    }

    @Override
    public String growthProblem(final Block soil) {
        return soil.getRelative(0, 1, 0).getLightFromSky() >= CropTick.MINIMUM_SKY_LIGHT ? null : "Needs more daylight.";
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant on sand or red sand in a hot Overworld climate. Needs daylight and two blocks of space."
                       + " Matures in " + PlantLore.growthTime(growthDays) + ". Right-click the sand"
                       + " from midnight to 1 AM under a full moon to pick " + yield.describe() + " flowers."
                       + " Regrows in " + PlantLore.growthTime(regrowthDays) + ".");
    }
}
