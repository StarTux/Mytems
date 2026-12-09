package com.cavetale.mytems.farming;

import com.cavetale.core.struct.Vec3i;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.Axis;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

/** Ordered, connected components of the apple tree. Node numbers are persisted. */
final class AppleTreePlan {
    private static final List<BlockFace> CARDINAL = List.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST);
    private static final List<BlockFace> NEIGHBORS = List.of(BlockFace.DOWN, BlockFace.NORTH, BlockFace.EAST,
                                                             BlockFace.SOUTH, BlockFace.WEST, BlockFace.UP);

    // Above-ground node IDs predate the soil anchor and are stored in world saves.
    static final Node SOIL = new Node(-1, -1, Vec3i.of(0, 0, 0), Part.SOIL, Axis.Y);
    static final AppleTreePlan STANDARD = new AppleTreePlan(9, 4);

    private final List<Node> nodes = new ArrayList<>();
    private final Map<Vec3i, Node> occupied = new HashMap<>();
    private final int logCount;
    private final List<Node> roots;

    AppleTreePlan(final int height, final int radius) {
        final List<Node> trunk = new ArrayList<>();
        Node tip = add(SOIL, Vec3i.of(0, 1, 0), Part.TRUNK, Axis.Y);
        trunk.add(tip);
        for (int y = 1; y < height; y += 1) {
            tip = add(tip, Vec3i.of(0, y + 1, 0), Part.TRUNK, Axis.Y);
            trunk.add(tip);
        }
        final List<Node> tips = new ArrayList<>();
        for (int level = 0; level < 3; level += 1) {
            final int y = height - 6 + 2 * level;
            for (BlockFace face : CARDINAL) {
                Node branch = trunk.get(y);
                final Axis axis = face.getModX() != 0 ? Axis.X : Axis.Z;
                for (int step = 1; step <= radius - level; step += 1) {
                    branch = add(branch, offset(branch.offset(), face), Part.BRANCH, axis);
                    if (step == 2) {
                        branch = add(branch, offset(branch.offset(), BlockFace.UP), Part.BRANCH, Axis.Y);
                    }
                }
                tips.add(branch);
            }
        }
        logCount = nodes.size();
        final List<Vec3i> fruitClearance = new ArrayList<>();
        for (Node branchTip : tips) {
            final Vec3i leaf = offset(branchTip.offset(), BlockFace.DOWN);
            final Vec3i below = offset(leaf, BlockFace.DOWN);
            if (!occupied.containsKey(leaf) && !occupied.containsKey(below) && !fruitClearance.contains(leaf)) {
                add(branchTip, leaf, Part.FRUIT_LEAF, Axis.Y);
                fruitClearance.add(below);
            }
        }
        final Set<Vec3i> clearance = Set.copyOf(fruitClearance);
        for (Node branchTip : tips) {
            addCanopy(branchTip, clearance);
        }
        addCanopy(tip, clearance);
        final int firstRoot = nodes.size();
        final Node taproot = add(SOIL, Vec3i.of(0, -1, 0), Part.ROOT, Axis.Y);
        add(taproot, Vec3i.of(0, -2, 0), Part.ROOT, Axis.Y);
        for (BlockFace face : CARDINAL) {
            final Node shoulder = add(SOIL, offset(SOIL.offset(), face), Part.ROOT, Axis.Y);
            final Node below = add(shoulder, offset(shoulder.offset(), BlockFace.DOWN), Part.ROOT, Axis.Y);
            final Node lateral = add(below, offset(below.offset(), face), Part.ROOT, Axis.Y);
            add(lateral, offset(lateral.offset(), BlockFace.DOWN), Part.ROOT, Axis.Y);
        }
        roots = List.copyOf(nodes.subList(firstRoot, nodes.size()));
    }

    List<Node> roots() {
        return roots;
    }

    private void addCanopy(final Node tip, final Set<Vec3i> clearance) {
        final ArrayDeque<Node> queue = new ArrayDeque<>();
        queue.add(tip);
        while (!queue.isEmpty()) {
            final Node parent = queue.removeFirst();
            for (BlockFace face : NEIGHBORS) {
                final Vec3i next = offset(parent.offset(), face);
                final int dx = Math.abs(next.x - tip.offset().x);
                final int dy = Math.abs(next.y - tip.offset().y);
                final int dz = Math.abs(next.z - tip.offset().z);
                if (dx + dy + dz > 2 || occupied.containsKey(next) || clearance.contains(next)) continue;
                queue.add(add(parent, next, Part.LEAF, Axis.Y));
            }
        }
    }

    private Node add(final Node parent, final Vec3i offset, final Part part, final Axis axis) {
        final Node node = new Node(nodes.size(), parent.index(), offset, part, axis);
        if (occupied.putIfAbsent(offset, node) != null) {
            throw new IllegalStateException("Tree nodes overlap at " + offset);
        }
        nodes.add(node);
        return node;
    }

    private static Vec3i offset(final Vec3i position, final BlockFace face) {
        return Vec3i.of(position.x + face.getModX(), position.y + face.getModY(), position.z + face.getModZ());
    }

    List<Node> nodes() {
        return List.copyOf(nodes);
    }

    int logCount() {
        return logCount;
    }

    enum Part {
        SOIL, TRUNK, BRANCH, LEAF, FRUIT_LEAF, ROOT;
    }

    record Node(int index, int parent, Vec3i offset, Part part, Axis axis) {
        Block block(final Block root) {
            return root.getRelative(offset.x, offset.y, offset.z);
        }

        boolean isLeaf() {
            return part == Part.LEAF || part == Part.FRUIT_LEAF;
        }
    }
}
