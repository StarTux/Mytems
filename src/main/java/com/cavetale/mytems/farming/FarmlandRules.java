package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.season.SeasonSchedule;
import com.cavetale.mytems.farming.season.SeasonWindow;


public record FarmlandRules(SeasonSchedule planting, SeasonSchedule growth, WateringNeed watering,
                            int growthDays, int regrowthDays, boolean perennial, HarvestYield yield) implements PlantRules {
    public FarmlandRules {
        if (growthDays < 1 || regrowthDays < 0 || regrowthDays > growthDays) {
            throw new IllegalArgumentException("Invalid farmland growth rules");
        }
    }

    public boolean doesRegrow() {
        return regrowthDays > 0;
    }

    boolean canGrow(final Climate climate, final SeasonWindow season) {
        return growth.allows(climate, season);
    }
}
