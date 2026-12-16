package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.season.SeasonWindow;
import static com.cavetale.mytems.farming.season.SeasonWindow.*;

/** Drop gradually from start until bare, then keep the canopy bare through end. */
public record LeafShedding(SeasonWindow start, SeasonWindow bare, SeasonWindow end) {
    public static final LeafShedding DECIDUOUS = new LeafShedding(LATE_FALL, EARLY_WINTER, LATE_WINTER);

    public LeafShedding {
        if (!bare.isBetween(start, end)) throw new IllegalArgumentException("Bare phase outside shedding season");
    }

    public boolean active(final SeasonWindow window) {
        return window.isBetween(start, end);
    }

    public boolean isBare(final SeasonWindow window) {
        return window.isBetween(bare, end);
    }
}
