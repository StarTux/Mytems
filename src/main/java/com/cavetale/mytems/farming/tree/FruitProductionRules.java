package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.season.SeasonSchedule;

public record FruitProductionRules(SeasonSchedule ripening, int sunlitLeavesPerAdditionalFruit) {
    public FruitProductionRules {
        if (sunlitLeavesPerAdditionalFruit < 1) throw new IllegalArgumentException("Invalid sunlit leaves per fruit");
    }

    public int capacity(final int sunlitLeaves) {
        return 1 + sunlitLeaves / sunlitLeavesPerAdditionalFruit;
    }
}
