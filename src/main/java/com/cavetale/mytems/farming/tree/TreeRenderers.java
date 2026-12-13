package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.BlockRenderers;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.PlantModel;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.segment.PlantSegments;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import com.cavetale.mytems.farming.tree.FruitTreeProfile.Shape;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.util.Transformation;
import static com.cavetale.mytems.farming.tree.FruitTree.GERMINATION_DAY;
import static com.cavetale.mytems.farming.tree.FruitTree.placements;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.FRUIT;
import static com.cavetale.mytems.farming.tree.TreeGrowthRules.FIRST_LOG_DAY;

@RequiredArgsConstructor
final class TreeRenderers {
    private final FruitTreeParts parts;
    private final FruitTreeProfile profile;
    private final PlantVariety variety;

    private ItemStack saplingItem(final int age) {
        final List<PlantModel> models = variety.getSaplingModels();
        final int index = (age - GERMINATION_DAY) * models.size() / (FIRST_LOG_DAY - GERMINATION_DAY);
        final ItemStack item = new ItemStack(Material.SHORT_GRASS);
        item.setData(DataComponentTypes.ITEM_MODEL, models.get(index).getNamespacedKey());
        return item;
    }

    private PlantModel vineModel(final Part part) {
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

    void renderVine(final Block block) {
        PlantSegments.render(placements().findAt(block), vineModel(parts.find(block)));
    }

    void onLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        final Part part = parts.find(block);
        if (part == null) return;
        final PersistentDataContainer tag = placement.getTag();
        if (part.kind() == Kind.SOIL) {
            final int age = FarmingKeys.AGE.getInt(tag, 0);
            reconcileSapling(placement, age);
        } else if (part.kind().isVine()) {
            PlantSegments.render(placement, vineModel(part));
        } else if (part.kind() == Kind.LEAF && tag.has(FRUIT)) {
            reconcileDisplay(placement, variety.getHarvestItem().createItemStack(), false);
        }
    }

    void reconcileSapling(final PlacedBlock placement, final int age) {
        final boolean visible = age >= GERMINATION_DAY && age < FIRST_LOG_DAY;
        if (!variety.getSaplingModels().isEmpty()) {
            reconcileDisplay(placement, visible ? saplingItem(age) : null, true);
            return;
        }
        final Block soil = placement.block();
        final Location location = soil.getLocation().add(0.0, 15.0 / 16.0, 0.0);
        final BlockRenderers renderers = placements().getRenderers();
        final List<BlockDisplay> displays = renderers.findNearby(soil, location, BlockDisplay.class, ignored -> false);
        final int keep = visible ? 1 : 0;
        for (int i = keep; i < displays.size(); i += 1) displays.get(i).remove();
        if (visible && displays.isEmpty()) {
            soil.getWorld().spawn(location, BlockDisplay.class, display -> {
                    display.setBlock(profile.sapling().createBlockData());
                    renderers.bind(display, soil);
                });
        }
    }

    void reconcileDisplay(final PlacedBlock placement, final ItemStack item, final boolean sapling) {
        final Block block = placement.block();
        final Location location = displayLocation(block, sapling);
        final List<ItemDisplay> displays = placements().getRenderers().findItemDisplays(block, location, ignored -> false);
        final boolean bunch = !sapling && profile.shape() == Shape.BANANA;
        final int keep = item == null ? 0 : bunch ? 3 : 1;
        for (int i = keep; i < displays.size(); i += 1) displays.get(i).remove();
        for (int i = 0; i < keep; i += 1) {
            final int index = i;
            if (i < displays.size()) {
                final ItemDisplay display = displays.get(i);
                if (!item.equals(display.getItemStack())) display.setItemStack(item);
                if (bunch) shapeFruitDisplay(display, true, index);
                continue;
            }
            block.getWorld().spawn(location, ItemDisplay.class, display -> {
                    display.setItemStack(item);
                    if (sapling) {
                        placements().getRenderers().bind(display, block);
                    } else {
                        shapeFruitDisplay(display, bunch, index);
                        placements().getRenderers().bindPart(display, placement);
                    }
                });
        }
    }

    private static void shapeFruitDisplay(final ItemDisplay display, final boolean bunch, final int index) {
        display.setBillboard(Display.Billboard.CENTER);
        final Transformation transformation = display.getTransformation();
        transformation.getScale().set(bunch ? 0.46f : 0.6f);
        if (bunch) {
            transformation.getTranslation().set((index - 1) * 0.11f, index == 1 ? -0.12f : -0.04f, index * 0.01f);
            transformation.getLeftRotation().rotationZ((index - 1) * 0.3f);
        }
        display.setTransformation(transformation);
    }

    Location fruitLocation(final Block block) {
        if (profile.shape() == Shape.ARBOR) return block.getLocation().add(0.5, 0.5, 0.5);
        return profile.fruitOnWood() ? block.getLocation().add(0.5, 0.35, 0.5) : displayLocation(block, false);
    }

    private static Location displayLocation(final Block block, final boolean sapling) {
        return block.getLocation().add(0.5, sapling ? 1.5 - 0.0625 : -0.15, 0.5);
    }
}
