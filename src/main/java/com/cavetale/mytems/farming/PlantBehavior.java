package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.PlacedBlock;
import java.time.Instant;
import java.util.List;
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

    List<String> inspect(PlacedBlock part, Instant now, boolean detailed);

    void cheatGrowth(PlacedBlock placement, Instant now);
}
