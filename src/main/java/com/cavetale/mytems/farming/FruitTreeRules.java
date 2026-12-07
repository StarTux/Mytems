package com.cavetale.mytems.farming;

public record FruitTreeRules(TreeGrowthRules tree, FruitProductionRules fruit) implements PlantRules {
}
