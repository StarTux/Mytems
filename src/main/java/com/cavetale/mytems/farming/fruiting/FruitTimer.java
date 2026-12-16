package com.cavetale.mytems.farming.fruiting;

import com.cavetale.mytems.farming.FarmingKeys;
import java.time.Duration;
import java.time.Instant;
import org.bukkit.persistence.PersistentDataContainer;

/** Trees and glow berries roll for fruit independently of their growth day. */
public final class FruitTimer {
    private static final Duration INTERVAL = Duration.ofHours(1);

    private FruitTimer() { }

    public static void reset(final PersistentDataContainer tag, final Instant now) {
        FarmingKeys.NEXT_FRUIT_ATTEMPT.setInstant(tag, now.plus(INTERVAL));
    }

    /** The caller saves the tag after the attempt, including unsuccessful rolls. */
    public static boolean due(final PersistentDataContainer tag, final Instant now) {
        return !now.isBefore(FarmingKeys.NEXT_FRUIT_ATTEMPT.getInstant(tag));
    }

    public static boolean tryAttempt(final PersistentDataContainer tag, final Instant now, final boolean forced) {
        if (!forced && !due(tag, now)) return false;
        reset(tag, now);
        return true;
    }
}
