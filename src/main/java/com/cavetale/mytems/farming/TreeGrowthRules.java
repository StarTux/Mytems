package com.cavetale.mytems.farming;

public record TreeGrowthRules(SeasonSchedule planting, int maturationDays) {
    public TreeGrowthRules {
        if (maturationDays < 1) throw new IllegalArgumentException("Invalid tree maturation time");
    }
}
