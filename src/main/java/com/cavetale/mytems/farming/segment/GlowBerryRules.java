package com.cavetale.mytems.farming.segment;

import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.PlantRules;

public record GlowBerryRules(int length, int maxLight, int glow, int chancePerSegment) implements PlantRules {
    public static final GlowBerryRules BRIGHT = new GlowBerryRules(6, 4, 12, 10);

    int fruitChance(final int size) {
        return (size - 1) * chancePerSegment;
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant under a solid block. Keep the whole vine at light level "
                       + maxLight + " or below. Longer vines fruit more often."
                       + " Right-click a glowing berry to pick it and let the vine grow again."
                       + " Left-click to prune.");
    }
}
