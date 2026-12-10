package com.cavetale.mytems.farming.season;

import lombok.Getter;
import static com.cavetale.core.util.CamelCase.toCamelCase;

@Getter
public enum Season {
    SPRING,
    SUMMER,
    FALL,
    WINTER,
    ;

    private final String displayName = toCamelCase(" ", this);

    Season next() {
        final Season[] seasons = values();
        return seasons[(ordinal() + 1) % seasons.length];
    }
}
