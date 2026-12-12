package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.season.SeasonSchedule;
import com.cavetale.mytems.farming.season.SeasonWindow;
import org.bukkit.Material;

public interface CropRules extends PlantRules {
    SeasonSchedule planting();
    SeasonSchedule growth();
    int growthDays();
    int regrowthDays();
    boolean perennial();
    HarvestYield yield();
    boolean accepts(Material soil);
    boolean allowsLight(int sky, int block);

    default boolean doesRegrow() {
        return regrowthDays() > 0;
    }

    default boolean canGrow(final Climate climate, final SeasonWindow season) {
        return growth().allows(climate, season);
    }
}
