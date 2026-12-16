package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.season.GrowingSeason;
import com.cavetale.mytems.farming.season.SeasonWindow;

public record TreeGrowthRules(GrowingSeason growingSeason, int structuralGrowthDays, int bearingAgeDays, LeafShedding shedding) {
    public static final int FIRST_LOG_DAY = 14;

    public TreeGrowthRules(final GrowingSeason growingSeason, final int days) {
        this(growingSeason, days, days, null);
    }

    public TreeGrowthRules(final GrowingSeason growingSeason, final int structuralGrowthDays, final int bearingAgeDays) {
        this(growingSeason, structuralGrowthDays, bearingAgeDays, null);
    }

    public TreeGrowthRules {
        if (structuralGrowthDays <= FIRST_LOG_DAY || bearingAgeDays < structuralGrowthDays) {
            throw new IllegalArgumentException("Invalid tree growth or bearing age");
        }
    }

    public boolean leafySeason(final SeasonWindow season) {
        return shedding == null || !shedding.active(season);
    }

    public boolean canGrow(final Climate climate, final SeasonWindow season) {
        return leafySeason(season) && growingSeason.allows(climate, season);
    }

    int targetLogs(final int age, final int logs) {
        if (age < FIRST_LOG_DAY) return 0;
        if (age >= structuralGrowthDays) return logs;
        return 1 + (age - FIRST_LOG_DAY) * (logs - 1) / (structuralGrowthDays - FIRST_LOG_DAY);
    }
}
