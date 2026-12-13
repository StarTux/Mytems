package com.cavetale.mytems.farming.crop;

/** Regrowths exclude the initial harvest. Dormancies count returns to growth after an off-season. */
public record CropLifetime(int maxRegrowths, int maxDormancies) {
    public static final int UNLIMITED = Integer.MAX_VALUE;
    public static final CropLifetime ANNUAL = new CropLifetime(UNLIMITED, 0);
    public static final CropLifetime PERENNIAL = new CropLifetime(UNLIMITED, UNLIMITED);

    public CropLifetime {
        if (maxRegrowths < 0 || maxDormancies < 0) throw new IllegalArgumentException("Invalid crop lifetime");
    }

    public boolean canRegrow(final int previousRegrowths) {
        return previousRegrowths < maxRegrowths;
    }

    public boolean canSurviveDormancy(final int survived) {
        return survived < maxDormancies;
    }

    public boolean limitedPerennial() {
        return maxDormancies > 0 && maxDormancies < UNLIMITED;
    }
}
