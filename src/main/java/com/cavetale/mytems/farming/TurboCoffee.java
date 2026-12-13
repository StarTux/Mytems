package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.PlacedBlock;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.LightningStrikeEvent;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.FarmingKeys.LIGHTNING_CHARGE;

@RequiredArgsConstructor
public final class TurboCoffee implements Listener {
    public static final int RADIUS = 8;
    public static final int CAPACITY = 3;
    private final CropBlock crop;

    public static int charge(final PersistentDataContainer tag) {
        return LIGHTNING_CHARGE.getInt(tag, 0);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onLightningStrike(final LightningStrikeEvent event) {
        if (event.getLightning().isEffect()) return;
        final Location strike = event.getLightning().getLocation();
        for (Block block : blockRegistry().getPlacements().nearbyRoots(crop, strike, RADIUS)) {
            final PlacedBlock root = PlacedBlock.at(block);
            if (root == null || !crop.getRules().accepts(block.getType())) continue;
            final PersistentDataContainer tag = root.getTag();
            final int stored = charge(tag);
            if (stored >= CAPACITY || FarmingKeys.LOCKED.getBoolean(tag)) continue;
            LIGHTNING_CHARGE.setInt(tag, stored + 1);
            root.save();
            final Location location = block.getLocation().add(0.5, 1.5, 0.5);
            block.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, location, 12, 0.3, 0.3, 0.3, 0.05);
        }
    }
}
