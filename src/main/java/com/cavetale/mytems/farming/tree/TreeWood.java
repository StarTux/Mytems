package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import com.cavetale.mytems.farming.tree.FruitTreeProfile.Shape;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.bukkit.Axis;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Orientable;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.farming.tree.FruitTree.FACES;
import static com.cavetale.mytems.farming.tree.FruitTree.HORIZONTAL;
import static com.cavetale.mytems.farming.tree.FruitTree.choose;
import static com.cavetale.mytems.farming.tree.FruitTree.isFree;
import static com.cavetale.mytems.farming.tree.FruitTree.placements;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.key;

@RequiredArgsConstructor
final class TreeWood {
    private final FruitTreeParts parts;
    private final FruitTreeProfile profile;
    private final TreeDestruction destruction;
    private final TreeCanopy canopy;

    static final NamespacedKey LOGS_GROWN = key("orchard_logs_grown");
    private static final NamespacedKey BRANCH_MISSES = key("orchard_branch_misses");
    private static final NamespacedKey BRANCH_TRIED = key("orchard_branch_tried");

    static List<Part> rootParents(final Part root, final TreeSurvey state) {
        final List<Part> parents = new ArrayList<>(state.roots);
        parents.add(root);
        return parents;
    }

    List<GrowthStep> rootSteps(final TreeSite site, final List<Part> parents) {
        final List<GrowthStep> steps = new ArrayList<>();
        for (Part parent : parents) {
            if (parent.kind() != Kind.SOIL && Integer.bitCount(parent.children()) >= 2) continue;
            for (BlockFace face : FACES) {
                if (face == BlockFace.UP) continue;
                final Block block = parent.block().getRelative(face);
                if (!site.allows(block) || placements().isMarked(block)) continue;
                final Material material = block.getType();
                if ((profile.shape() == Shape.PALM && (material == Material.SAND || material == Material.RED_SAND))
                    || Tag.DIRT.isTagged(material) || switch (material) {
                    case GRASS_BLOCK, PODZOL, MYCELIUM, MUD -> true;
                    default -> false;
                    }) {
                    final GrowthStep step = new GrowthStep(parent, block, Kind.ROOT, 0);
                    steps.add(step);
                    if (face == BlockFace.DOWN) steps.add(step);
                }
            }
        }
        return steps;
    }

    GrowthStep nextRoot(final TreeSite site, final List<Part> parents) {
        return choose(rootSteps(site, parents));
    }

    void growRoot(final GrowthStep step) {
        parts.add(step.block(), step.parent(), Kind.ROOT, 0);
        step.block().setType(Material.ROOTED_DIRT, false);
    }

    static int logsRemaining(final TreeSite site, final PersistentDataContainer tag) {
        final int grown = tag.getOrDefault(LOGS_GROWN, PersistentDataType.INTEGER, 1);
        return Math.max(0, site.growth().lifetimeLogLimit() - grown);
    }

    void growWood(final TreeSite site, final TreeSurvey state, final PersistentDataContainer tag) {
        if (!state.shoots.isEmpty()) {
            final Part shoot = state.shoots.getFirst();
            parts.replace(shoot, shoot.kind() == Kind.TRUNK_SHOOT ? Kind.TRUNK : Kind.BRANCH);
            if (shoot.kind() == Kind.BRANCH_SHOOT) {
                final Part parent = parts.find(shoot.parent());
                if (parent.kind() == Kind.TRUNK) saveBranchRoll(site.soil(), parent.block(), 0);
            }
            setLog(shoot.block(), shoot.parent());
            tag.set(LOGS_GROWN, PersistentDataType.INTEGER, tag.getOrDefault(LOGS_GROWN, PersistentDataType.INTEGER, 1) + 1);
            if (profile.shape() == Shape.ARBOR && shoot.kind() == Kind.TRUNK_SHOOT) {
                for (final Part child : parts.children(parts.find(shoot.parent()), false).parts()) {
                    if (child.kind() == Kind.LEAF) destruction.removeSubtree(child, null);
                }
            } else if (profile.shape() == Shape.PALM || profile.shape() == Shape.BANANA) {
                // A taller trunk carries its crown up with it.
                final Part previousTip = parts.find(shoot.parent());
                for (Part child : parts.children(previousTip, false).parts()) {
                    if (child.kind() == Kind.LEAF) destruction.removeSubtree(child, null);
                }
                canopy.growTipCrown(site, parts.find(shoot.block()));
            }
            return;
        }

        final Block soil = site.soil();
        final Part tip = state.trunkTip();
        if (tip == null) {
            final Block base = soil.getRelative(BlockFace.UP);
            if (woodRoom(site, base)) growShoot(new GrowthStep(parts.find(soil), base, Kind.TRUNK_SHOOT, 0));
            return;
        }

        final Block above = tip.block().getRelative(BlockFace.UP);
        final boolean canRise = above.getY() - soil.getY() <= site.growth().height() && woodRoom(site, above);
        if (profile.shape() != Shape.BRANCHING) {
            if (canRise) {
                growShoot(new GrowthStep(tip, above, Kind.TRUNK_SHOOT, 0));
            } else if (profile.shape() == Shape.ARBOR && tip.block().getY() == soil.getY() + site.growth().height()) {
                growArborBranch(site, state, tip);
            }
            return;
        }

        final GrowthStep newBranch = tryBranch(site, tip);
        if (newBranch != null) {
            growShoot(newBranch);
            return;
        }
        final Set<Block> extended = new HashSet<>();
        for (Part log : state.logs) {
            if (log.kind() == Kind.BRANCH) extended.add(log.parent());
        }
        final List<GrowthStep> limbs = new ArrayList<>();
        for (Part branch : state.logs) {
            if (branch.kind() != Kind.BRANCH || branch.remaining() == 0 || extended.contains(branch.block())) continue;
            final GrowthStep step = extendBranch(site, branch);
            if (step != null) limbs.add(step);
        }

        if (canRise && (limbs.isEmpty() || ThreadLocalRandom.current().nextBoolean())) {
            growShoot(new GrowthStep(tip, above, Kind.TRUNK_SHOOT, 0));
        } else if (!limbs.isEmpty()) {
            growShoot(choose(limbs));
        }
    }

    private void growArborBranch(final TreeSite site, final TreeSurvey state, final Part tip) {
        final List<GrowthStep> steps = new ArrayList<>();
        for (final BlockFace face : HORIZONTAL) {
            Part parent = tip;
            for (int length = 1; length <= profile.limbLength(); length += 1) {
                final Block target = parent.block().getRelative(face);
                if (!site.allows(target)) break;
                if (isFree(target)) {
                    steps.add(new GrowthStep(parent, target, Kind.BRANCH_SHOOT, 0));
                    break;
                }
                final Part branch = parts.find(target);
                if (branch == null || branch.kind() != Kind.BRANCH || !branch.tree().equals(tip.tree())
                    || !parent.block().equals(branch.parent())) break;
                parent = branch;
            }
        }
        if (!steps.isEmpty()) growShoot(choose(steps));
    }

    private GrowthStep tryBranch(final TreeSite site, final Part tip) {
        if (tip.block().getY() - site.soil().getY() < 3 || placements().getTag(tip.block()).has(BRANCH_TRIED)) return null;
        final List<Block> options = new ArrayList<>();
        for (BlockFace face : HORIZONTAL) {
            final Block side = tip.block().getRelative(face);
            if (woodRoom(site, side)) options.add(side);
            final Block aboveSide = side.getRelative(BlockFace.UP);
            if (woodRoom(site, aboveSide)) options.add(aboveSide);
        }
        if (options.isEmpty()) return null;

        final Block soil = site.soil();
        final int misses = placements().getTag(soil).getOrDefault(BRANCH_MISSES, PersistentDataType.INTEGER, 0);
        final ThreadLocalRandom random = ThreadLocalRandom.current();
        final boolean success = random.nextInt(100) < FruitTreeGrowth.branchChance(misses);
        if (!success) saveBranchRoll(soil, tip.block(), Math.min(2, misses + 1));
        return success ? new GrowthStep(tip, choose(options), Kind.BRANCH_SHOOT, random.nextInt(1, profile.limbLength())) : null;
    }

    private static void saveBranchRoll(final Block soil, final Block trunk, final int misses) {
        placements().editTag(trunk, tag -> {
                tag.set(BRANCH_TRIED, PersistentDataType.BOOLEAN, true);
                return true;
            });
        placements().editTag(soil, tag -> {
                tag.set(BRANCH_MISSES, PersistentDataType.INTEGER, misses);
                return true;
            });
    }

    private GrowthStep extendBranch(final TreeSite site, final Part branch) {
        final Block from = branch.block();
        final int dx = from.getX() - branch.parent().getX();
        final int dz = from.getZ() - branch.parent().getZ();
        final Block straight = from.getRelative(dx, 0, dz);
        final Block rising = straight.getRelative(BlockFace.UP);
        final List<Block> options = new ArrayList<>();
        if (woodRoom(site, straight)) options.add(straight);
        if (woodRoom(site, rising)) options.add(rising);
        for (BlockFace face : HORIZONTAL) {
            if (dx * face.getModX() + dz * face.getModZ() != 0) continue;
            final Block bend = from.getRelative(face).getRelative(BlockFace.UP);
            if (woodRoom(site, bend) && radialDistance(site, bend) > radialDistance(site, from)) options.add(bend);
        }
        final Block next = choose(options);
        return next != null ? new GrowthStep(branch, next, Kind.BRANCH_SHOOT, branch.remaining() - 1) : null;
    }

    private static int radialDistance(final TreeSite site, final Block block) {
        final Block soil = site.soil();
        return Math.abs(block.getX() - soil.getX()) + Math.abs(block.getZ() - soil.getZ());
    }

    private boolean woodRoom(final TreeSite site, final Block block) {
        if (!site.allows(block)) return false;
        if (isFree(block)) return true;
        final Part leaf = parts.find(block);
        return leaf != null && leaf.kind() == Kind.LEAF && leaf.tree().equals(site.tree())
            && block.getType() == profile.leaves();
    }

    private void growShoot(final GrowthStep step) {
        final Part leaf = parts.find(step.block());
        if (leaf != null) destruction.removeSubtree(leaf, null);
        canopy.growLeaf(step);
    }

    void setLog(final Block block, final Block parent) {
        final Orientable data = (Orientable) profile.log().createBlockData();
        data.setAxis(block.getX() != parent.getX() ? Axis.X : block.getZ() != parent.getZ() ? Axis.Z : Axis.Y);
        block.setBlockData(data, false);
    }
}
