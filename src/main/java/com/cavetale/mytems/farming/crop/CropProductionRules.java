package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.season.GrowingSeason;

/** One harvest cycle. Zero watering days means production needs no water. */
public record CropProductionRules(GrowingSeason season, int days, int wateringDays, int maxHarvests) {
    public static final int UNLIMITED = Integer.MAX_VALUE;

    public CropProductionRules {
        if (season == null || days < 1 || wateringDays < 0 || maxHarvests < 1) {
            throw new IllegalArgumentException("Invalid crop production rules");
        }
    }
}
