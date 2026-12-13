package com.cavetale.mytems.farming.fruiting;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.PlantLore;
import java.time.Instant;
import java.util.List;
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

    default void inspect(final PersistentDataContainer tag, final boolean fruiting, final List<String> lines) { }

    default void addLore(final PlantLore lore) { }
}
