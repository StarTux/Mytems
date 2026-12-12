package com.cavetale.mytems.farming;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockRenderers;
import com.cavetale.mytems.block.PlacedBlock;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.time.Instant;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

public final class PlantSegments implements Listener {
    public interface Grower extends BlockBehavior.RenderedParts {
        void useSegment(Player player, PlacedBlock part, boolean attack);
    }

    public interface Column extends Grower, GrowthTestable {
        String plant(Player player, Block support, Instant now);
        List<String> inspect(PlacedBlock part);
    }

    public static void render(final PlacedBlock placement, final PlantModel model) {
        final Block block = placement.block();
        if (!block.getChunk().isEntitiesLoaded()) return;
        final BlockRenderers renderers = blockRegistry().getPlacements().getRenderers();
        final Location center = block.getLocation().add(0.5, 0.5, 0.5);
        final Location base = block.getLocation().add(0.5, 0, 0.5);
        final List<ItemDisplay> displays = renderers.findItemDisplays(block, center, ignored -> false);
        final List<Interaction> targets = renderers.findNearby(block, base, Interaction.class, ignored -> false);
        final int keep = model == null ? 0 : 1;
        for (int i = keep; i < displays.size(); i += 1) displays.get(i).remove();
        for (int i = keep; i < targets.size(); i += 1) targets.get(i).remove();
        if (model == null) return;
        final ItemStack item = new ItemStack(Material.SHORT_GRASS);
        item.setData(DataComponentTypes.ITEM_MODEL, model.getNamespacedKey());
        if (displays.isEmpty()) {
            block.getWorld().spawn(center, ItemDisplay.class, display -> {
                    display.setItemStack(item);
                    renderers.bindPart(display, placement);
                });
        } else {
            displays.getFirst().setItemStack(item);
        }
        if (targets.isEmpty()) {
            block.getWorld().spawn(base, Interaction.class, target -> {
                    target.setInteractionWidth(0.85f);
                    target.setInteractionHeight(1.0f);
                    renderers.bindPart(target, placement);
                });
        }
    }

    private static PlacedBlock target(final Entity entity) {
        if (!(entity instanceof Interaction interaction)) return null;
        final Block block = entity.getLocation().getBlock();
        final PlacedBlock part = blockRegistry().getPlacements().findAt(block);
        if (part == null || !(part.type().behavior() instanceof Grower)) return null;
        return blockRegistry().getPlacements().getRenderers()
            .findNearby(block, entity.getLocation(), Interaction.class, ignored -> false).contains(interaction) ? part : null;
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(final PlayerInteractEntityEvent event) {
        final PlacedBlock part = target(event.getRightClicked());
        if (part == null) return;
        final Player player = event.getPlayer();
        event.setCancelled(true);
        if (Mytems.forItem(player.getInventory().getItem(event.getHand())) == Mytems.GREEN_THUMB) {
            GreenThumb.showInspection(player, part, event);
        } else {
            ((Grower) part.type().behavior()).useSegment(player, part, false);
        }
    }

    // Interaction entities consume the attack before Paper's pre-attack event.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAttack(final EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        final PlacedBlock part = target(event.getEntity());
        if (part == null) return;
        event.setCancelled(true);
        ((Grower) part.type().behavior()).useSegment(player, part, true);
    }
}
