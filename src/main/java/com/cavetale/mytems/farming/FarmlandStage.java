package com.cavetale.mytems.farming;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

/** A display and the vertical space it occupies above the farmland. */
record FarmlandStage(PlantModel model, Mytems harvestItem) {
    boolean canPlace(final Block root) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (int dy = 1; dy <= model.getShape().getHeight(); dy += 1) {
            if (root.getY() + dy >= root.getWorld().getMaxHeight()) return false;
            final Block part = root.getRelative(0, dy, 0);
            if (!part.isEmpty() || (placements.isMarked(part) && !belongsTo(placements, part, root))) return false;
        }
        return true;
    }

    void placeParts(final Block root, final BlockType type) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (int dy = 1; dy <= model.getShape().getHeight(); dy += 1) {
            placements.place(root.getRelative(0, dy, 0), root, type);
        }
    }

    void ensureDisplay(final Block root) {
        final List<ItemDisplay> displays = findDisplays(root);
        if (displays.isEmpty()) {
            root.getWorld().spawn(displayLocation(root), ItemDisplay.class, display -> {
                    final ItemStack plantItem = new ItemStack(Material.SHORT_GRASS);
                    plantItem.setData(DataComponentTypes.ITEM_MODEL, model.getNamespacedKey());
                    display.setItemStack(plantItem);
                    harvestItem.markEntity(display);
                    blockRegistry().getPlacements().getRenderers().bind(display, root);
                });
        } else {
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
            if (belongsTo(placements, part, root)) placements.remove(part, type);
        }
    }

    private static boolean belongsTo(final BlockPlacements placements, final Block part, final Block root) {
        final PlacedBlock placement = placements.findAt(part);
        return placement != null && root.equals(placement.root());
    }
}
