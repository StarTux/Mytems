package com.cavetale.mytems.farming;

import java.time.Instant;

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

    boolean canGrow(final Climate climate, final Instant now) {
        return growth.allows(climate, now);
    }

    boolean stayedInGrowthWindow(final Climate climate, final Instant nextCheck, final Instant now) {
        Instant boundary = nextCheck;
        // After one complete year we have checked every window.
        for (int i = 0; i < Season.DAYS_PER_YEAR && !boundary.isAfter(now); i += 1) {
            if (!canGrow(climate, boundary)) return false;
            boundary = Season.nextDayStart(boundary);
        }
        return true;
    }
}
