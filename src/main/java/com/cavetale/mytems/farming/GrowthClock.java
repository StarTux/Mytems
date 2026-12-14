package com.cavetale.mytems.farming;

import java.time.Duration;
import java.time.Instant;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.farming.FarmingKeys.GROWTH_START;

/** Advance one day per ticker rotation, retaining partial days and at most one real day of backlog. */
public final class GrowthClock {
    public static final Duration DAY = Duration.ofMinutes(20);
    private static final Duration BACKLOG = Duration.ofDays(1);

    private GrowthClock() { }

    public static boolean due(final PersistentDataContainer tag, final Instant now) {
        return GROWTH_START.has(tag) && !now.isBefore(GROWTH_START.getInstant(tag).plus(DAY));
    }

    /** Called only for a completed day. Keep hydration aligned when trimming an old backlog. */
    public static Instant advance(final PersistentDataContainer tag, final Instant now) {
        final Instant start = GROWTH_START.getInstant(tag);
        final Instant oldest = now.minus(BACKLOG);
        if (!start.isBefore(oldest)) return start.plus(DAY);
        if (FarmingKeys.HYDRATED.getBoolean(tag)) {
            final Instant drink = FarmingKeys.LAST_DRINK.getInstant(tag);
            FarmingKeys.LAST_DRINK.setInstant(tag, drink.plus(Duration.between(start, oldest)));
        }
        return oldest.plus(DAY);
    }

    /** Only expedite a plant that actually advanced and still has work due. */
    public static Duration cooldown(final PersistentDataContainer tag, final Instant before,
                                    final Instant now, final Duration normal) {
        return due(tag, now) && GROWTH_START.getInstant(tag).isAfter(before) ? Duration.ZERO : normal;
    }
}
