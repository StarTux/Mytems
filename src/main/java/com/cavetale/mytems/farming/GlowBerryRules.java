package com.cavetale.mytems.farming;

public record GlowBerryRules(int length, int maxLight, int glow, int chancePerSegment) implements PlantRules {
    static final GlowBerryRules BRIGHT = new GlowBerryRules(6, 4, 12, 10);

    int fruitChance(final int size) {
        return (size - 1) * chancePerSegment;
    }
}
