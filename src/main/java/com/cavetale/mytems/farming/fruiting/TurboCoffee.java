package com.cavetale.mytems.farming.fruiting;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.crop.CropBlock;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.LightningStrikeEvent;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.FarmingKeys.LIGHTNING_CHARGE;
import static com.cavetale.mytems.farming.inspection.PlantDebug.field;

public final class TurboCoffee implements FruitingRequirement, Listener {
    public static final int RADIUS = 8;
    public static final int CAPACITY = 3;

    public static int charge(final PersistentDataContainer tag) {
        return LIGHTNING_CHARGE.getInt(tag, 0);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onLightningStrike(final LightningStrikeEvent event) {
        if (event.getLightning().isEffect()) return;
        final CropBlock crop = mytemsPlugin().getFarming().getCrop(PlantVariety.TURBO_COFFEE);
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

    @Override
    public boolean isSatisfied(final PersistentDataContainer tag) {
        return charge(tag) >= 1;
    }

    @Override
    public void consume(final PersistentDataContainer tag) {
        LIGHTNING_CHARGE.setInt(tag, charge(tag) - 1);
    }

    @Override
    public String craving() {
        return "Longing for a thunderstorm";
    }

    @Override
    public void debug(final PersistentDataContainer tag, final PlantDebug debug) {
        debug.row(field("Lightning charge", charge(tag) + "/" + CAPACITY), field("Per harvest", 1), field("Radius", RADIUS));
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Lightning strikes within " + RADIUS + " blocks give the bush one charge each."
                       + " Stores up to " + CAPACITY + " charges and uses one per harvest.");
    }
}
