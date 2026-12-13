package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.Climate;
import java.util.Set;

/** Regrowths exclude the initial harvest. Dormancies count returns to growth after an off-season. */
public record CropLifetime(int maxRegrowths, int maxDormancies, Set<Climate> regrowthClimates) {
    public static final int UNLIMITED = Integer.MAX_VALUE;
    public static final CropLifetime ANNUAL = new CropLifetime(UNLIMITED, 0);
    public static final CropLifetime PERENNIAL = new CropLifetime(UNLIMITED, UNLIMITED);

    public CropLifetime {
        if (maxRegrowths < 0 || maxDormancies < 0) throw new IllegalArgumentException("Invalid crop lifetime");
        regrowthClimates = Set.copyOf(regrowthClimates);
    }

    public CropLifetime(final int maxRegrowths, final int maxDormancies) {
        this(maxRegrowths, maxDormancies, Set.of(Climate.values()));
    }

    public boolean canRegrow(final int previousRegrowths, final Climate climate) {
        return previousRegrowths < maxRegrowths && regrowthClimates.contains(climate);
    }

    public boolean canSurviveDormancy(final int survived) {
        return survived < maxDormancies;
    }

    public boolean limitedPerennial() {
        return maxDormancies > 0 && maxDormancies < UNLIMITED;
    }
}
