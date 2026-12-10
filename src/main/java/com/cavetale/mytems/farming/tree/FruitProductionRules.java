package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.season.SeasonSchedule;
import com.cavetale.mytems.farming.HarvestYield;

public record FruitProductionRules(SeasonSchedule ripening, HarvestYield yield) { }
