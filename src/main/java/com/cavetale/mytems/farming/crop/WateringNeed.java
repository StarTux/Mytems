package com.cavetale.mytems.farming.crop;

import java.time.Duration;
import lombok.Getter;

@Getter
public enum WateringNeed {
    THIRSTY(1),
    MODERATE(3),
    HARDY(7),
    ;

    private final int days;
    private final Duration drinkInterval;

    WateringNeed(final int days) {
        this.days = days;
        this.drinkInterval = CropTick.GROWTH_DAY.multipliedBy(days);
    }
}
