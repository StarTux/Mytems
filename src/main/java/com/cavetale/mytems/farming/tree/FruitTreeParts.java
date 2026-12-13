package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

@RequiredArgsConstructor
final class FruitTreeParts {
    static final NamespacedKey FRUIT = key("tree_fruit");
    private static final NamespacedKey TREE = key("orchard_tree");
    private static final NamespacedKey PART = key("orchard_part");
    private static final NamespacedKey CHILDREN = key("orchard_children");
    private static final NamespacedKey REMAINING = key("orchard_remaining");

    private final BlockPlacements placements;
    private final BlockType type;

    enum Kind {
        SOIL, SAPLING, ROOT, ROOT_LOG, TRUNK, BRANCH, TRUNK_SHOOT, BRANCH_SHOOT, LEAF, POD, VINE_TIP, VINE_BUD, VINE;

        boolean isVine() {
            return this == VINE_TIP || this == VINE_BUD || this == VINE;
        }
    }

    record Part(Block block, Block parent, String tree, Kind kind, int children, int remaining, int fruit) { }

    record Children(List<Part> parts, boolean incomplete) { }

    Part find(final Block block) {
        final PlacedBlock placement = placements.findAt(block);
        if (placement == null || placement.type() != type) return null;
        final PersistentDataContainer tag = placement.getTag();
        final String tree = tag.get(TREE, PersistentDataType.STRING);
        final String kind = tag.get(PART, PersistentDataType.STRING);
        if (tree == null || kind == null) return null;
        return new Part(block, placement.parent(), tree, Kind.valueOf(kind),
                        tag.getOrDefault(CHILDREN, PersistentDataType.INTEGER, 0),
                        tag.getOrDefault(REMAINING, PersistentDataType.INTEGER, 0),
                        tag.getOrDefault(FRUIT, PersistentDataType.INTEGER, 0));
    }

    void plant(final Block soil, final String tree) {
        placements.place(soil, type);
        write(soil, tree, Kind.SOIL, 0);
    }

    void add(final Block block, final Part parent, final Kind kind, final int remaining) {
        final int bit = bit(parent.block(), block);
        placements.placeWithParent(block, parent.block(), type);
        write(block, parent.tree(), kind, remaining);
        updateChildren(parent.block(), parent.tree(), bit, true);
    }

    void replace(final Part part, final Kind kind) {
        write(part.block(), part.tree(), kind, part.remaining());
    }

    void remove(final Part part) {
        placements.remove(part.block(), type);
        if (part.parent() != null && loaded(part.parent())) {
            updateChildren(part.parent(), part.tree(), bit(part.parent(), part.block()), false);
        }
    }

    /**
     * The bit mask records which of the 26 neighboring positions have children.
     * Each child's marker still verifies its parent and tree ID. This allows pruning to
     * load a known descendant across a chunk boundary without loading unrelated chunks.
     */
    Children children(final Part parent, final boolean load) {
        final Block block = parent.block();
        final List<Part> result = new ArrayList<>();
        boolean incomplete = false;
        int mask = parent.children();
        while (mask != 0) {
            final int index = Integer.numberOfTrailingZeros(mask);
            mask &= mask - 1;
            final Block neighbor = block.getRelative(index % 3 - 1, index / 3 % 3 - 1, index / 9 - 1);
            if (!loaded(neighbor)) {
                if (!load) {
                    incomplete = true;
                    continue;
                }
                loadGenerated(neighbor);
            }
            final Part child = find(neighbor);
            if (child != null && parent.tree().equals(child.tree()) && block.equals(child.parent())) result.add(child);
        }
        return new Children(result, incomplete);
    }

    private void write(final Block block, final String tree, final Kind kind, final int remaining) {
        placements.editTag(block, tag -> {
                tag.set(TREE, PersistentDataType.STRING, tree);
                tag.set(PART, PersistentDataType.STRING, kind.name());
                tag.set(REMAINING, PersistentDataType.INTEGER, remaining);
                return true;
            });
    }

    private void updateChildren(final Block block, final String tree, final int bit, final boolean add) {
        placements.editTag(block, tag -> {
                if (!tree.equals(tag.get(TREE, PersistentDataType.STRING))) return false;
                final int old = tag.getOrDefault(CHILDREN, PersistentDataType.INTEGER, 0);
                tag.set(CHILDREN, PersistentDataType.INTEGER, add ? old | bit : old & ~bit);
                return true;
            });
    }

    private static int bit(final Block parent, final Block child) {
        final int dx = child.getX() - parent.getX();
        final int dy = child.getY() - parent.getY();
        final int dz = child.getZ() - parent.getZ();
        if (Math.abs(dx) > 1 || Math.abs(dy) > 1 || Math.abs(dz) > 1 || parent.equals(child)) {
            throw new IllegalArgumentException("Tree parts must point to a neighboring parent");
        }
        return 1 << (dx + 1 + (dy + 1) * 3 + (dz + 1) * 9);
    }

    /** Populate the placement registry through ChunkLoadEvent without retaining a plugin ticket. */
    static void loadGenerated(final Block block) {
        final int x = block.getX() >> 4;
        final int z = block.getZ() >> 4;
        if (block.getWorld().isChunkGenerated(x, z)) block.getWorld().getChunkAt(x, z);
    }

    static boolean loaded(final Block block) {
        return block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4);
    }

    static NamespacedKey key(final String name) {
        return NamespacedKey.fromString("mytems:" + name);
    }
}
