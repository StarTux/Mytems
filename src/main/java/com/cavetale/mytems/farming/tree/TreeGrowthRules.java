package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.season.SeasonSchedule;
import com.cavetale.mytems.farming.season.SeasonWindow;

public record TreeGrowthRules(SeasonSchedule planting, int maturationDays) {
    public static final int FIRST_LOG_DAY = 14;

    boolean canGrow(final Climate climate, final SeasonWindow season) {
        return FruitTree.leafySeason(season) && planting.allows(climate, season);
    }

    public TreeGrowthRules {
        if (maturationDays <= FIRST_LOG_DAY) throw new IllegalArgumentException("Invalid tree maturation time");
    }
}
