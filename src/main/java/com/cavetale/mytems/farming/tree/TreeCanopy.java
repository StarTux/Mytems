package com.cavetale.mytems.farming.tree;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.farming.tree.FruitTree.FACES;
import static com.cavetale.mytems.farming.tree.FruitTree.choose;
import static com.cavetale.mytems.farming.tree.FruitTree.isFree;
import static com.cavetale.mytems.farming.tree.FruitTree.placements;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.FRUIT;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.key;

@RequiredArgsConstructor
final class TreeCanopy {
    private final FruitTreeParts parts;
    private final FruitTreeProfile profile;
    private final TreeRenderers displays;
    private final TreeDestruction destruction;

    private static final Duration LEAF_DROP_INTERVAL = Duration.ofHours(1);
    private static final int FALL_LEAVES_PER_TICK = 8;
    private static final NamespacedKey LAST_LEAF_DROP = key("last_leaf_drop");

    void advanceLeafDrop(final Part root, final PersistentDataContainer tag, final Instant now, final boolean forced) {
        final SeasonCycle.Window season = Farming.seasons().current(now);
        final Instant lastDrop = Instant.ofEpochMilli(tag.getOrDefault(LAST_LEAF_DROP, PersistentDataType.LONG, 0L));
        final boolean gradual = season.season() == SeasonWindow.LATE_FALL;
        final boolean enteringDormancy = !FarmingKeys.HIBERNATING.getBoolean(tag);
        if (!forced && !lastDrop.isBefore(season.startsAt()) && (gradual || !enteringDormancy)
            && now.isBefore(lastDrop.plus(LEAF_DROP_INTERVAL))) return;
        final TreeSurvey state = new TreeSurvey(parts, profile, root);
        if (state.incomplete) return;
        if (gradual) {
            int removed = 0;
            for (final Part vine : state.vines.reversed()) {
                destruction.removePart(vine, null);
                if (++removed == FALL_LEAVES_PER_TICK) break;
            }
            for (Part leaf : state.leaves.reversed()) {
                if (removed >= FALL_LEAVES_PER_TICK) break;
                final FruitTreeParts.Children children = parts.children(leaf, false);
                if (children.incomplete() || !children.parts().isEmpty()) continue;
                destruction.removePart(leaf, null);
                removed += 1;
                if (removed == FALL_LEAVES_PER_TICK) break;
            }
        } else {
            shedCanopy(state);
        }
        placements().editTag(root.block(), writable -> {
                writable.set(LAST_LEAF_DROP, PersistentDataType.LONG, now.toEpochMilli());
                FarmingKeys.HIBERNATING.setBoolean(writable, !gradual);
                return true;
            });
    }

    void shedCanopy(final TreeSurvey state) {
        for (final Part vine : state.vines.reversed()) destruction.removePart(vine, null);
        for (Part leaf : state.leaves.reversed()) destruction.removePart(leaf, null);
        for (Part shoot : state.shoots) destruction.removePart(shoot, null);
    }

    void growArbor(final TreeSite site, final TreeSurvey state) {
        final Part tip = state.trunkTip();
        if (tip == null) return;
        final List<GrowthStep> leaves = new ArrayList<>();
        for (final Part log : state.logs) {
            if (log.block().getY() != tip.block().getY()) continue;
            for (int dx = -1; dx <= 1; dx += 1) {
                for (int dz = -1; dz <= 1; dz += 1) {
                    final Block target = log.block().getRelative(dx, 1, dz);
                    if (site.allows(target) && isFree(target)) {
                        leaves.add(new GrowthStep(log, target, Kind.LEAF, 0));
                    }
                }
            }
        }
        Collections.shuffle(leaves);
        int added = 0;
        for (final GrowthStep leaf : leaves) {
            if (!isFree(leaf.block())) continue;
            growLeaf(leaf);
            if (++added == 4) break;
        }
    }

    void growVines(final TreeSite site, final TreeSurvey state) {
        final Block soil = site.soil();
        final List<Part> tips = new ArrayList<>();
        int count = 0;
        for (final Part vine : state.vines) {
            if (vine.children() != 0) continue;
            count += 1;
            if (!vine.block().getChunk().isEntitiesLoaded()) continue;
            if (vine.kind() == Kind.VINE_TIP || (vine.remaining() > 0 && vineRoom(site, vine.block()))) tips.add(vine);
        }
        if (!tips.isEmpty()) {
            final Part tip = choose(tips);
            if (tip.kind() == Kind.VINE_TIP) {
                parts.replace(tip, Kind.VINE_BUD);
            } else {
                final Block below = tip.block().getRelative(BlockFace.DOWN);
                parts.add(below, tip, Kind.VINE_TIP, tip.remaining() - 1);
                parts.replace(tip, Kind.VINE);
                displays.renderVine(below);
            }
            displays.renderVine(tip.block());
            return;
        }
        if (count >= Math.min(7, state.leaves.size() / 4)) return;
        final List<Part> supports = new ArrayList<>();
        for (final Part leaf : state.leaves) {
            final Block block = leaf.block();
            // Reserve the axes for extending wooden arms.
            if (block.getX() == soil.getX() || block.getZ() == soil.getZ()) continue;
            if (vineRoom(site, block) && vineRoom(site, block.getRelative(BlockFace.DOWN))) supports.add(leaf);
        }
        if (supports.isEmpty()) return;
        final Part leaf = choose(supports);
        final Block below = leaf.block().getRelative(BlockFace.DOWN);
        parts.add(below, leaf, Kind.VINE_TIP, ThreadLocalRandom.current().nextInt(1, 4));
        displays.renderVine(below);
    }

    private boolean vineRoom(final TreeSite site, final Block parent) {
        final Block below = parent.getRelative(BlockFace.DOWN);
        final Block gap = below.getRelative(BlockFace.DOWN);
        return gap.getY() > site.soil().getY() && site.allows(below)
            && below.getChunk().isEntitiesLoaded() && isFree(below) && isFree(gap);
    }

    void growTipCrown(final TreeSite site, final Part tip) {
        int added = 0;
        final List<List<Vec3i>> paths = switch (profile.shape()) {
        case PALM -> PalmCrown.fronds(profile.limbLength(), tip.tree());
        case BANANA -> BananaCrown.blades(profile.limbLength(), tip.tree());
        case BRANCHING, ARBOR -> throw new IllegalStateException("Branching trees grow foliage from their limbs");
        };
        for (List<Vec3i> path : paths) {
            Part parent = tip;
            for (Vec3i offset : path) {
                final Block target = tip.block().getRelative(offset.x, offset.y, offset.z);
                if (target.getY() <= site.soil().getY() || !site.allows(target)) break;
                if (isFree(target)) {
                    growLeaf(new GrowthStep(parent, target, Kind.LEAF, 0));
                    added += 1;
                    if (added == 4) return;
                    break;
                }
                final Part existing = parts.find(target);
                if (existing == null || existing.kind() != Kind.LEAF || target.getType() != profile.leaves()
                    || !tip.tree().equals(existing.tree()) || !parent.block().equals(existing.parent())) break;
                parent = existing;
            }
        }
    }

    void growCanopy(final TreeSite site, final TreeSurvey state, final int floor, final int top) {
        // Give each height its own share. Older, lower limbs cannot spend the
        // new leader's foliage allowance before that leader has grown.
        final int layers = top + 3 - floor;
        if (layers <= 0) return;
        final int[] room = new int[layers];
        final int budget = state.logs.size() * 5 + 6;
        for (int i = 0; i < layers; i += 1) {
            final double height = (i + 0.5) / layers;
            room[i] = Math.max(1, (int) Math.round(budget * 6 * height * (1 - height) / layers));
        }
        for (Part leaf : state.leaves) {
            final int i = leaf.block().getY() - floor;
            if (i >= 0 && i < layers) room[i] -= 1;
        }
        final List<GrowthStep> options = new ArrayList<>();
        for (Part log : state.logs) {
            if (log.block().getY() >= floor && (log.kind() == Kind.BRANCH || log.block().getY() >= top - 2)) {
                leafSteps(site, log, 2, options, floor, room);
            }
        }
        for (Part leaf : state.leaves) {
            if (leaf.remaining() > 0) leafSteps(site, leaf, leaf.remaining() - 1, options, floor, room);
        }
        Collections.shuffle(options);
        int added = 0;
        for (GrowthStep step : options) {
            final int i = step.block().getY() - floor;
            if (room[i] <= 0 || !isFree(step.block())) continue;
            growLeaf(step);
            room[i] -= 1;
            added += 1;
            if (added == 4) return;
        }
    }

    private void leafSteps(final TreeSite site, final Part parent, final int remaining, final List<GrowthStep> options,
                           final int floor, final int[] room) {
        for (BlockFace face : FACES) {
            final Block block = parent.block().getRelative(face);
            final int i = block.getY() - floor;
            if (i < 0 || i >= room.length || room[i] <= 0 || !site.allows(block) || !isFree(block)) continue;
            final Block above = block.getRelative(BlockFace.UP);
            if (above.getType() == profile.leaves()) {
                final PersistentDataContainer tag = placements().getTag(above);
                if (tag != null && tag.has(FRUIT)) continue;
            }
            options.add(new GrowthStep(parent, block, Kind.LEAF, remaining));
        }
    }

    void growLeaf(final GrowthStep step) {
        parts.add(step.block(), step.parent(), step.kind(), step.remaining());
        final Leaves data = (Leaves) profile.leaves().createBlockData();
        data.setPersistent(true);
        step.block().setBlockData(data, false);
    }
}
