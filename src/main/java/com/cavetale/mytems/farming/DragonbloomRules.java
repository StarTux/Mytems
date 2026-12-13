package com.cavetale.mytems.farming;

import io.papermc.paper.world.MoonPhase;
import org.bukkit.Material;
import org.bukkit.World;
import static com.cavetale.core.util.CamelCase.toCamelCase;

public record DragonbloomRules(int growthDays, int regrowthDays, HarvestYield yield) implements CropRules {
    private static final long MIDNIGHT = 18000L;
    private static final long ONE_AM = 19000L;

    @Override
    public boolean accepts(final Material soil) {
        return soil == Material.SAND || soil == Material.RED_SAND;
    }

    static boolean blooms(final World world) {
        return world.getEnvironment() == World.Environment.NORMAL && blooms(world.getMoonPhase(), world.getTime());
    }

    static boolean blooms(final MoonPhase phase, final long time) {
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
}
