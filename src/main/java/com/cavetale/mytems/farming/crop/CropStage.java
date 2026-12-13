package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.PlantModel;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Light;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

/** A display and the vertical space it occupies above the soil. */
public record CropStage(PlantModel model, Mytems harvestItem, int emittedLight) {
    boolean canPlace(final Block root) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (int dy = 1; dy <= model.getShape().getHeight(); dy += 1) {
            if (root.getY() + dy >= root.getWorld().getMaxHeight()) return false;
            final Block part = root.getRelative(0, dy, 0);
            if (placements.isMarked(part)) {
                if (!belongsTo(placements, part, root)) return false;
                if (emittedLight > 0 && part.getType() == Material.LIGHT) continue;
            }
            if (!part.isEmpty()) return false;
        }
        return true;
    }

    void placeParts(final Block root, final BlockType type) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (int dy = 1; dy <= model.getShape().getHeight(); dy += 1) {
            final Block part = root.getRelative(0, dy, 0);
            placements.place(part, root, type);
            if (emittedLight > 0 && dy == 1) {
                final Light light = (Light) Material.LIGHT.createBlockData();
                light.setLevel(emittedLight);
                if (!light.equals(part.getBlockData())) part.setBlockData(light, false);
            }
        }
    }

    void ensureDisplay(final Block root) {
        final List<ItemDisplay> displays = findDisplays(root);
        if (displays.isEmpty()) {
            final ItemDisplay spawned = root.getWorld().spawn(displayLocation(root), ItemDisplay.class, display -> {
                    final ItemStack plantItem = new ItemStack(Material.SHORT_GRASS);
                    plantItem.setData(DataComponentTypes.ITEM_MODEL, model.getNamespacedKey());
                    display.setItemStack(plantItem);
                    harvestItem.markEntity(display);
                    blockRegistry().getPlacements().getRenderers().bind(display, root);
                });
            PlacedBlock.at(root).setCustomData(ItemDisplay.class, spawned);
        } else {
            PlacedBlock.at(root).setCustomData(ItemDisplay.class, displays.getFirst());
            for (int i = 1; i < displays.size(); i += 1) {
                displays.get(i).remove();
            }
        }
    }

    private Location displayLocation(final Block root) {
        return root.getLocation().add(0.5, 1.5 + model.getShape().getOffsetY() - 0.0625, 0.5);
    }

    private List<ItemDisplay> findDisplays(final Block root) {
        return blockRegistry().getPlacements().getRenderers().findItemDisplays(root, displayLocation(root), display -> {
                final ItemStack item = display.getItemStack();
                return harvestItem.isEntity(display) && item.getType() == Material.SHORT_GRASS
                    && model.getNamespacedKey().equals(item.getData(DataComponentTypes.ITEM_MODEL));
            });
    }

    void remove(final Block root, final BlockType type) {
        findDisplays(root).forEach(ItemDisplay::remove);
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (int dy = 1; dy <= model.getShape().getHeight(); dy += 1) {
            if (root.getY() + dy >= root.getWorld().getMaxHeight()) break;
            final Block part = root.getRelative(0, dy, 0);
            if (!belongsTo(placements, part, root)) continue;
            if (emittedLight > 0 && part.getType() == Material.LIGHT) part.setType(Material.AIR, false);
            placements.remove(part, type);
        }
    }

    private static boolean belongsTo(final BlockPlacements placements, final Block part, final Block root) {
        final PlacedBlock placement = placements.findAt(part);
        return placement != null && root.equals(placement.root());
    }
}
