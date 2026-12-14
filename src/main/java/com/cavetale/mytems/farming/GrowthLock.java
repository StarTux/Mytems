package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.crop.CropBlock;
import java.time.Instant;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.FarmingKeys.LOCKED;

public final class GrowthLock {
    private GrowthLock() { }

    public static boolean isLocked(final Block root) {
        final PersistentDataContainer tag = blockRegistry().getPlacements().getTag(root);
        return tag != null && LOCKED.getBoolean(tag);
    }

    /** Parts cannot produce drops or shed foliage while the root is unavailable. */
    public static boolean isLocked(final PlacedBlock part) {
        final Block root = part.root();
        return root == null || isLocked(root);
    }

    public static boolean toggle(final Block root) {
        final PersistentDataContainer result = blockRegistry().getPlacements().editTag(root, tag -> {
                if (LOCKED.getBoolean(tag)) {
                    LOCKED.remove(tag);
                    if (FarmingKeys.GROWTH_START.has(tag)) FarmingKeys.GROWTH_START.setInstant(tag, Instant.now());
                } else {
                    LOCKED.setBoolean(tag, true);
                }
                return true;
            });
        if (result == null) throw new IllegalStateException("Missing plant marker");
        final PlacedBlock placement = blockRegistry().getPlacements().findAt(root);
        if (placement != null && placement.type().behavior() instanceof CropBlock crop && root.getChunk().isEntitiesLoaded()) {
            crop.updateFlower(root, result);
        }
        return LOCKED.getBoolean(result);
    }

    public static boolean suppressDrops(final BlockBreakEvent event, final PlacedBlock part) {
        if (!isLocked(part)) return false;
        event.setDropItems(false);
        event.setExpToDrop(0);
        return true;
    }
}
