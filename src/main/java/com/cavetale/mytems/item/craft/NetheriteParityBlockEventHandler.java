package com.cavetale.mytems.item.craft;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.core.event.block.PlayerChangeBlockEvent;
import com.cavetale.core.event.item.PlayerReceiveItemsEvent;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.custom.NetheriteParityGui;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import static com.cavetale.mytems.MytemsPlugin.plugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

@RequiredArgsConstructor
public final class NetheriteParityBlockEventHandler implements BlockBehavior.Rendered {
    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        final List<ItemDisplay> displays = findDisplays(block);
        if (block.getType() == Material.BARRIER) return;
        if (blockRegistry().getPlacements().remove(block, placement.type())) {
            displays.forEach(ItemDisplay::remove);
            plugin().getLogger().info(placement.type().id() + " at " + block.getWorld().getName() + " " + Vec3i.of(block)
                                      + " is not a " + Material.BARRIER);
        }
    }

    private List<ItemDisplay> findDisplays(final Block block) {
        final Location center = block.getLocation().add(0.5, 0.5, 0.5);
        return blockRegistry().getPlacements().getRenderers().findItemDisplays(block, center,
                                                                              display -> Mytems.forItem(display.getItemStack()) == Mytems.NETHERITE_PARITY_TABLE);
    }

    @Override
    public void onBlockDamage(final BlockDamageEvent event, final PlacedBlock placement) {
        if (event.isCancelled()) return;
        event.setCancelled(true);
        Bukkit.getScheduler().runTask(plugin(), () -> breakBlock(event.getPlayer(), placement));
    }

    @Override
    public void onBlockBreak(final BlockBreakEvent event, final PlacedBlock placement) {
        if (event.isCancelled()) return;
        event.setCancelled(true);
        Bukkit.getScheduler().runTask(plugin(), () -> breakBlock(event.getPlayer(), placement));
    }

    private void breakBlock(final Player player, final PlacedBlock placement) {
        final Block block = placement.block();
        if (!blockRegistry().getPlacements().isAt(block, placement.type())) return;
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) {
            return;
        }
        if (!new PlayerChangeBlockEvent(player, block, Material.AIR.createBlockData()).callEvent()) {
            return;
        }
        final List<ItemDisplay> displays = findDisplays(block);
        if (!blockRegistry().getPlacements().remove(block, placement.type())) return;
        block.setBlockData(Material.AIR.createBlockData());
        if (player.getGameMode() != GameMode.CREATIVE) {
            PlayerReceiveItemsEvent prie = new PlayerReceiveItemsEvent(player, List.of(Mytems.NETHERITE_PARITY_TABLE.createItemStack()));
            prie.giveItems();
            prie.callEvent();
            prie.dropItems();
        }
        displays.forEach(ItemDisplay::remove);
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_NETHERITE_BLOCK_BREAK, 1.0f, 0.5f);
        block.getWorld().spawnParticle(Particle.BLOCK, block.getLocation().add(0.5, 0.5, 0.5), 32, 0.25, 0.25, 0.25, 0.0,
                                       Material.NETHERITE_BLOCK.createBlockData());
    }

    @Override
    public void onPlayerInteract(final PlayerInteractEvent event, final PlacedBlock placement) {
        if (event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getPlayer().isSneaking()) return;
        final Block block = placement.block();
        new NetheriteParityGui(event.getPlayer()).open();
        event.setCancelled(true);
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_NETHERITE_BLOCK_STEP, 1.0f, 0.5f);
    }
}
