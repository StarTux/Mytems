package com.cavetale.mytems.farming.segment;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.season.SeasonCycle;
import java.time.Instant;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.farming.FarmingKeys.*;

/** Seasonal production belongs to the seabed and is independent of the height left after cutting. */
record SeaweedProgress(SeaweedRules rules, PersistentDataContainer tag) {
    int produced() {
        return SEAWEED_PRODUCED.getInt(tag, 0);
    }

    int daysNeeded() {
        return produced() == 0 ? rules.firstDays() : rules.segmentDays();
    }

    boolean skippedOffSeason(final SeasonCycle cycle, final Climate climate, final Instant now) {
        return LAST_SEASON_CHECK.has(tag) && cycle.endedAfter(LAST_SEASON_CHECK.getInstant(tag), now,
                                                             window -> !rules.growingSeason().allows(climate, window));
    }

    /** Keep completed days, but never bank idle time from a full column. */
    void trimmed(final int keep, final Instant now) {
        GROWTH_STAGE.setInt(tag, keep);
        GROWTH_START.setInstant(tag, now);
    }

    void resetSeason() {
        LAST_SEASON_CHECK.remove(tag);
        SEAWEED_PRODUCED.remove(tag);
        GROWTH_START.remove(tag);
        AGE.remove(tag);
    }

    /** Return true when the column gains one segment. */
    boolean advanceDay() {
        if (produced() >= rules.maxSegments()) return false;
        final int days = AGE.getInt(tag, 0) + 1;
        if (days < daysNeeded()) {
            AGE.setInt(tag, days);
            return false;
        }
        AGE.remove(tag);
        SEAWEED_PRODUCED.setInt(tag, produced() + 1);
        return true;
    }
}
