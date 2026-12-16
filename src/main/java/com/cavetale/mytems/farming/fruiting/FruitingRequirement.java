package com.cavetale.mytems.farming.fruiting;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import java.time.Instant;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataContainer;

/** A variety can require extra supplies during ripening. The caller saves all tag changes. */
public interface FruitingRequirement {
    FruitingRequirement NONE = new FruitingRequirement() { };

    default boolean isSatisfied(final PersistentDataContainer tag) {
        return true;
    }

    default void consume(final PersistentDataContainer tag) { }

    default boolean collect(final PlacedBlock root, final Instant now, final boolean raining) {
        return false;
    }

    default void feed(final PlayerInteractEvent event, final PlacedBlock root) { }

    /** A hint for players while the plant is fruiting and not satisfied. */
    default String craving() {
        return null;
    }

    default void debug(final PersistentDataContainer tag, final PlantDebug debug) { }

    default void addLore(final PlantLore lore) { }
}
