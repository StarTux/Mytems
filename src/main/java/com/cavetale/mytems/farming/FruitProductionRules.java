package com.cavetale.mytems.farming;

public record FruitProductionRules(SeasonSchedule ripening, int ripeningDays, HarvestYield yield) {
    public FruitProductionRules {
        if (ripeningDays < 1) throw new IllegalArgumentException("Invalid fruit production time");
    }
}
