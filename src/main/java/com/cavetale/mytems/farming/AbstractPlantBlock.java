package com.cavetale.mytems.farming;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.PlacedBlock;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;

@Getter
@RequiredArgsConstructor
public abstract class AbstractPlantBlock implements BlockBehavior {
    protected final FarmingPlantType type;

    /**
     * Default implementation just cancels.
     */
    @Override
    public void onBlockBreak(final BlockBreakEvent event, final PlacedBlock placement) {
        event.setCancelled(true);
    }

    public final void log(Block block, String msg) {
        mytemsPlugin().getLogger().info("[FarmingPlantBlock] [" + type.getDisplayName() + "] [" + Vec3i.of(block) + "] " + msg);
    }

    public final void warn(Block block, String msg) {
        mytemsPlugin().getLogger().severe("[FarmingPlantBlock] [" + type.getDisplayName() + "] [" + Vec3i.of(block) + "] " + msg);
    }
}
