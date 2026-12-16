package com.cavetale.mytems.farming.fruiting;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.farming.FarmingKeys.SUGAR;
import static com.cavetale.mytems.farming.inspection.PlantDebug.field;
import static net.kyori.adventure.text.Component.text;

public final class CandyGrape implements FruitingRequirement {
    public static final int COST = 2;
    public static final int CAPACITY = 8;

    public static int sugar(final PersistentDataContainer tag) {
        return SUGAR.getInt(tag, 0);
    }

    @Override
    public void feed(final PlayerInteractEvent event, final PlacedBlock root) {
        final ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.SUGAR || Mytems.forItem(item) != null) return;
        event.setCancelled(true);
        final int stored = sugar(root.getTag());
        if (stored >= CAPACITY) {
            event.getPlayer().sendActionBar(text("Sugar storage is full."));
            return;
        }
        SUGAR.setInt(root.getTag(), stored + 1);
        root.save();
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) item.subtract(1);
        event.getPlayer().sendActionBar(text("Sugar " + (stored + 1) + "/" + CAPACITY));
        final Location location = root.block().getLocation().add(0.5, 1.4, 0.5);
        location.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, location, 8, 0.25, 0.25, 0.25, 0.0);
        location.getWorld().playSound(location, Sound.ENTITY_GENERIC_EAT, SoundCategory.MASTER, 0.5f, 1.4f);
    }

    @Override
    public boolean isSatisfied(final PersistentDataContainer tag) {
        return sugar(tag) >= COST;
    }

    @Override
    public void consume(final PersistentDataContainer tag) {
        SUGAR.setInt(tag, sugar(tag) - COST);
    }

    @Override
    public String craving() {
        return "Hungry for something sweet";
    }

    @Override
    public void debug(final PersistentDataContainer tag, final PlantDebug debug) {
        debug.row(field("Sugar", sugar(tag) + "/" + CAPACITY), field("Per harvest", COST));
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Right-click the farmland with sugar to feed the vine. Stores up to "
                       + CAPACITY + " sugar and uses " + COST + " per harvest.");
    }
}
