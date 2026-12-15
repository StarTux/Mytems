package com.cavetale.mytems.farming.crop;

/** Dormancies count returns to growth after an off-season. */
public record CropLifetime(int maxDormancies) {
    public static final int UNLIMITED = Integer.MAX_VALUE;
    public static final CropLifetime ANNUAL = new CropLifetime(0);
    public static final CropLifetime PERENNIAL = new CropLifetime(UNLIMITED);

    public CropLifetime {
        if (maxDormancies < 0) throw new IllegalArgumentException("Invalid crop lifetime");
    }

    public boolean canSurviveDormancy(final int survived) {
        return survived < maxDormancies;
    }

    public boolean limitedPerennial() {
        return maxDormancies > 0 && maxDormancies < UNLIMITED;
    }
}
