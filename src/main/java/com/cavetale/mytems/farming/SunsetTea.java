package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.PlacedBlock;
import java.time.Duration;
import java.time.Instant;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.farming.FarmingKeys.RAIN_MILLIS;

public final class SunsetTea {
    public static final Duration PER_HARVEST = Duration.ofMinutes(5);
    public static final int CAPACITY = 4;
    private static final long MAX_MILLIS = PER_HARVEST.toMillis() * CAPACITY;
    private Instant lastRain;

    public static long stored(final PersistentDataContainer tag) {
        return RAIN_MILLIS.getLong(tag, 0L);
    }

    public static void consume(final PersistentDataContainer tag) {
        RAIN_MILLIS.setLong(tag, stored(tag) - PER_HARVEST.toMillis());
    }

    /** Persist partial charges, but only count time between nearby wet samples while loaded. */
    public static boolean collect(final PlacedBlock root, final Instant now, final boolean raining) {
        final SunsetTea tea = root.getCustomData(SunsetTea.class, SunsetTea::new);
        final PersistentDataContainer tag = root.getTag();
        final long stored = stored(tag);
        final Instant previous = tea.lastRain;
        tea.lastRain = raining && stored < MAX_MILLIS ? now : null;
        if (previous == null || tea.lastRain == null) return false;
        final long elapsed = Duration.between(previous, now).toMillis();
        if (elapsed <= 0 || elapsed > Duration.ofMinutes(2).toMillis()) return false;
        RAIN_MILLIS.setLong(tag, Math.min(MAX_MILLIS, stored + elapsed));
        return true;
    }
}
