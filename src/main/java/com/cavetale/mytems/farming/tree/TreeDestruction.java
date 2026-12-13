package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.PlantSegments;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Cocoa;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.MytemsPlugin.plugin;
import static com.cavetale.mytems.farming.tree.FruitTree.placements;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.key;
import static com.cavetale.mytems.farming.tree.FruitTreeParts.loaded;

@RequiredArgsConstructor
final class TreeDestruction {
    private final FruitTreeParts parts;
    private final FruitTreeProfile profile;
    private final TreeRenderers displays;

    private static final long BREAK_LAYER_TICKS = 2L;
    private static final NamespacedKey PENDING_BREAK = key("pending_tree_break");

    boolean pending(final PlacedBlock placement) {
        return placement.getTag().has(PENDING_BREAK);
    }

    /** Detach the cut immediately. Keep descendants marked until their layer breaks. */
    void breakFrom(final Part cut, final boolean noDrops) {
        if (cut.parent() != null && !loaded(cut.parent())) {
            FruitTreeParts.loadGenerated(cut.parent());
        }
        List<Part> layer = List.of(cut);
        long delay = 0L;
        while (!layer.isEmpty()) {
            final List<Part> next = new ArrayList<>();
            final List<PlacedBlock> pending = new ArrayList<>();
            for (Part part : layer) {
                for (Part child : parts.children(part, true).parts()) {
                    // Cocoa must disappear before its support or vanilla will drop beans.
                    if (child.kind() == Kind.POD) {
                        if (delay == 0L) removePart(child, null);
                        else pending.add(markForBreak(child, noDrops));
                    } else {
                        next.add(child);
                    }
                }
                if (delay == 0L) removePart(part, cut.block());
                else pending.add(markForBreak(part, noDrops));
            }
            if (!pending.isEmpty()) {
                Bukkit.getScheduler().runTaskLater(plugin(), () -> pending.forEach(this::finishBreak), delay);
            }
            layer = next;
            delay += BREAK_LAYER_TICKS;
        }
    }

    private PlacedBlock markForBreak(final Part part, final boolean noDrops) {
        final PlacedBlock placement = PlacedBlock.at(part.block());
        placement.getTag().set(PENDING_BREAK, PersistentDataType.BOOLEAN, noDrops);
        placement.save();
        return placement;
    }

    void onLoad(final PlacedBlock placement) {
        // Resume interrupted breaks after the chunk registry has finished loading.
        if (placement.getTag().has(PENDING_BREAK)) {
            Bukkit.getScheduler().runTask(plugin(), () -> finishBreak(placement));
        }
    }

    private void finishBreak(final PlacedBlock placement) {
        if (PlacedBlock.at(placement.block()) != placement) return;
        final Part part = parts.find(placement.block());
        if (part != null) removePart(part, null, placement.getTag().get(PENDING_BREAK, PersistentDataType.BOOLEAN));
    }

    void removeSubtree(final Part part, final Block brokenByPlayer) {
        for (Part child : parts.children(part, true).parts()) removeSubtree(child, brokenByPlayer);
        removePart(part, brokenByPlayer);
    }

    void removePart(final Part part, final Block brokenByPlayer) {
        removePart(part, brokenByPlayer, false);
    }

    private void removePart(final Part part, final Block brokenByPlayer, final boolean noDrops) {
        final Block block = part.block();
        if (block.getChunk().isEntitiesLoaded() && (part.kind() == Kind.SOIL || part.kind() == Kind.LEAF)) {
            final PlacedBlock placement = placements().findAt(block);
            if (part.kind() == Kind.SOIL) {
                displays.reconcileSapling(placement, 0);
            } else {
                displays.reconcileDisplay(placement, null, false);
            }
        }
        if (part.kind().isVine()) {
            PlantSegments.render(placements().findAt(block), null);
            parts.remove(part);
            return;
        }
        parts.remove(part);
        // Detached roots remain in place after their tree markers are removed.
        if (part.kind() == Kind.ROOT) return;
        if (!block.equals(brokenByPlayer) && part.kind() != Kind.SOIL && part.kind() != Kind.SAPLING
            && block.getType() == profile.material(part.kind())) {
            block.getWorld().playEffect(block.getLocation(), Effect.DESTROY_BLOCK_WITH_SOUND, block.getBlockData());
            if (noDrops || part.kind() == Kind.POD || block.getType() == profile.leaves()) {
                block.setType(Material.AIR, false);
            } else {
                block.breakNaturally();
            }
        }
    }
}
