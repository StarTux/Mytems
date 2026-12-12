package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.BlockRenderers;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.GreenThumb;
import com.cavetale.mytems.farming.PlantModel;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

public final class KiwiVines implements Listener {
    private static PlantModel model(final PlantVariety variety, final Part part) {
        final boolean gold = variety == PlantVariety.GOLD_KIWI;
        return switch (part.kind()) {
        case VINE_TIP -> gold ? PlantModel.GOLD_KIWI_1 : PlantModel.KIWI_1;
        case VINE_BUD -> gold ? PlantModel.GOLD_KIWI_2 : PlantModel.KIWI_2;
        case VINE -> part.fruit() > 0
            ? (gold ? PlantModel.GOLD_KIWI_4 : PlantModel.KIWI_4)
            : (gold ? PlantModel.GOLD_KIWI_3 : PlantModel.KIWI_3);
        default -> throw new IllegalArgumentException("Invalid vine segment");
        };
    }

    static void render(final PlacedBlock placement, final PlantVariety variety, final Part part) {
        final Block block = placement.block();
        if (!block.getChunk().isEntitiesLoaded()) return;
        final BlockRenderers renderers = blockRegistry().getPlacements().getRenderers();
        final Location center = block.getLocation().add(0.5, 0.5, 0.5);
        final Location base = block.getLocation().add(0.5, 0, 0.5);
        final List<ItemDisplay> displays = renderers.findItemDisplays(block, center, ignored -> false);
        final List<Interaction> targets = renderers.findNearby(block, base, Interaction.class, ignored -> false);
        final int keep = part == null ? 0 : 1;
        for (int i = keep; i < displays.size(); i += 1) displays.get(i).remove();
        for (int i = keep; i < targets.size(); i += 1) targets.get(i).remove();
        if (part == null) return;
        final ItemStack item = new ItemStack(Material.SHORT_GRASS);
        item.setData(DataComponentTypes.ITEM_MODEL, model(variety, part).getNamespacedKey());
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
        if (part == null || !(part.type().behavior() instanceof FruitTree)) return null;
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
            ((FruitTree) part.type().behavior()).useVine(player, part, false);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onAttack(final PrePlayerAttackEntityEvent event) {
        final PlacedBlock part = target(event.getAttacked());
        if (part == null) return;
        event.setCancelled(true);
        ((FruitTree) part.type().behavior()).useVine(event.getPlayer(), part, true);
    }
}
