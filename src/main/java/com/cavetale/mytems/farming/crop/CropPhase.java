package com.cavetale.mytems.farming.crop;

public enum CropPhase {
    GROWING,
    MATURE,
    FRUITING,
    RIPE,
    EXHAUSTED,
    DORMANT;

    public boolean active() {
        return this == GROWING || this == FRUITING;
    }
}
