package com.cavetale.mytems.farming;

/** Rules for an implemented or planned plant lifecycle. */
public sealed interface PlantRules permits FarmlandRules, FruitTreeRules {
}
