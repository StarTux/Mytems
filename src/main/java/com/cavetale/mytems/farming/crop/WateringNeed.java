package com.cavetale.mytems.farming.crop;

import java.time.Duration;
import lombok.Getter;

@Getter
public enum WateringNeed {
    THIRSTY(1),
    MODERATE(2),
    HARDY(4),
    ;

    private final Duration drinkInterval;

    WateringNeed(final int hours) {
        this.drinkInterval = Duration.ofHours(hours);
    }
}
