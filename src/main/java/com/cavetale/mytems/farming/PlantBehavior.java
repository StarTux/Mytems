package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import com.cavetale.mytems.farming.inspection.PlantOverview;
import java.time.Instant;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

/** One registered behavior per plant variety. */
public interface PlantBehavior extends BlockBehavior.Ticking {
    default BlockFace plantingFace() {
        return BlockFace.UP;
    }

    default boolean needsSeason() {
        return false;
    }

    /** Return a reason on failure or null after planting successfully. */
    String plant(Player player, Block support, Instant now);

    /** A brief summary for players, with whatever is wrong. */
    PlantOverview overview(PlacedBlock part, Instant now);

    /** Everything an admin needs to diagnose the plant. */
    PlantDebug debug(PlacedBlock part, Instant now);

    void cheatGrowth(PlacedBlock placement, Instant now);
}
