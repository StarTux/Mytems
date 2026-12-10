package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.season.SeasonSchedule;

public record TreeGrowthRules(SeasonSchedule planting, int maturationDays) {
    public TreeGrowthRules {
        if (maturationDays < 1) throw new IllegalArgumentException("Invalid tree maturation time");
    }
}
