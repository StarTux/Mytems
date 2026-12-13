package com.cavetale.mytems.farming.tree;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import java.util.BitSet;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.key;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.loaded;

/** Dimensions and planting permissions stay fixed while this root is loaded. */
record TreeSite(Block soil, String tree, FruitTreeGrowth growth, BitSet denied) {
    private static final NamespacedKey DENIED = key("orchard_denied");

    static TreeSite prepare(final Block soil, final Player player, final String tree, final FruitTreeProfile profile) {
        final FruitTreeGrowth growth = FruitTreeGrowth.of(tree, profile);
        // Core checks permissions for the planting player. Save the result for later ticks,
        // which also run when that player is offline.
        final BitSet denied = new BitSet();
        final int radius = FruitTreeGrowth.RADIUS;
        for (int dy = -FruitTreeGrowth.DEPTH; dy <= growth.height() + 5; dy += 1) {
            if (soil.getY() + dy < soil.getWorld().getMinHeight() || soil.getY() + dy >= soil.getWorld().getMaxHeight()) continue;
            for (int dx = -radius; dx <= radius; dx += 1) {
                for (int dz = -radius; dz <= radius; dz += 1) {
                    final int index = growth.siteIndex(dx, dy, dz);
                    if (index >= 0 && !PlayerBlockAbilityQuery.Action.BUILD.query(player, soil.getRelative(dx, dy, dz))) {
                        denied.set(index);
                    }
                }
            }
        }
        return new TreeSite(soil, tree, growth, denied);
    }

    void save(final PlacedBlock root) {
        root.editTag(tag -> {
                tag.set(DENIED, PersistentDataType.BYTE_ARRAY, denied.toByteArray());
                return true;
            });
        root.setCustomData(TreeSite.class, this);
    }

    static TreeSite of(final Part root, final FruitTreeProfile profile) {
        final PlacedBlock placement = PlacedBlock.at(root.block());
        return placement.getCustomData(TreeSite.class, () -> {
                final byte[] denied = placement.getTag().get(DENIED, PersistentDataType.BYTE_ARRAY);
                return new TreeSite(root.block(), root.tree(), FruitTreeGrowth.of(root.tree(), profile), BitSet.valueOf(denied));
            });
    }

    boolean allows(final Block block) {
        final int index = growth.siteIndex(soil, block);
        return index >= 0 && !denied.get(index) && loaded(block)
            && block.getY() >= block.getWorld().getMinHeight() && block.getY() < block.getWorld().getMaxHeight();
    }
}
