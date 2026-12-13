package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.season.SeasonSchedule;

public record TreeGrowthRules(SeasonSchedule planting, int maturationDays) {
    public static final int FIRST_LOG_DAY = 14;

    public TreeGrowthRules {
        if (maturationDays <= FIRST_LOG_DAY) throw new IllegalArgumentException("Invalid tree maturation time");
    }
}
