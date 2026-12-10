package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.PlantRules;

public record FruitTreeRules(TreeGrowthRules tree, FruitProductionRules fruit) implements PlantRules {
}
