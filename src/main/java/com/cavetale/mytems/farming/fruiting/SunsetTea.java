package com.cavetale.mytems.farming.fruiting;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.PlantLore;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.farming.FarmingKeys.RAIN_MILLIS;

public final class SunsetTea implements FruitingRequirement {
    public static final Duration PER_HARVEST = Duration.ofMinutes(5);
    public static final int CAPACITY = 4;
    private static final long MAX_MILLIS = PER_HARVEST.toMillis() * CAPACITY;
    private static final class RainSample {
        private Instant lastRain;
    }

    public static long stored(final PersistentDataContainer tag) {
        return RAIN_MILLIS.getLong(tag, 0L);
    }

    /** Persist partial charges, but only count time between nearby wet samples while loaded. */
    @Override
    public boolean collect(final PlacedBlock root, final Instant now, final boolean raining) {
        final RainSample sample = root.getCustomData(RainSample.class, RainSample::new);
        final PersistentDataContainer tag = root.getTag();
        final long stored = stored(tag);
        final Instant previous = sample.lastRain;
        sample.lastRain = raining && stored < MAX_MILLIS ? now : null;
        if (previous == null || sample.lastRain == null) return false;
        final long elapsed = Duration.between(previous, now).toMillis();
        if (elapsed <= 0 || elapsed > Duration.ofMinutes(2).toMillis()) return false;
        RAIN_MILLIS.setLong(tag, Math.min(MAX_MILLIS, stored + elapsed));
        return true;
    }

    @Override
    public boolean isSatisfied(final PersistentDataContainer tag) {
        return stored(tag) >= PER_HARVEST.toMillis();
    }

    @Override
    public void consume(final PersistentDataContainer tag) {
        RAIN_MILLIS.setLong(tag, stored(tag) - PER_HARVEST.toMillis());
    }

    @Override
    public void inspect(final PersistentDataContainer tag, final boolean fruiting, final List<String> lines) {
        lines.add("Rain charges " + stored(tag) / PER_HARVEST.toMillis() + "/" + CAPACITY + " · 1 per harvest");
        if (stored(tag) < MAX_MILLIS) {
            lines.add("Rain toward next charge " + (stored(tag) % PER_HARVEST.toMillis()) / 1000
                      + "/" + PER_HARVEST.toSeconds() + " seconds");
        }
        if (fruiting && !isSatisfied(tag)) lines.add("Needs rain to produce tea leaves.");
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Leave the bush exposed to rain. Every " + PER_HARVEST.toMinutes()
                       + " minutes of rain gives one charge. Stores up to " + CAPACITY + " charges and uses one per harvest.");
    }
}
