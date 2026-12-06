package com.cavetale.mytems.item;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.MytemsPlugin;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.util.Text;
import com.cavetale.worldmarker.entity.EntityMarker;
import java.util.Iterator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.TextColor.color;

@RequiredArgsConstructor
public final class Enderball implements Mytem, BlockBehavior, Listener {
    @Getter private final Mytems key;
    private ItemStack prototype;
    private BlockType blockType;
    @Getter private Component displayName;

    @Override
    public void enable() {
        displayName = textOfChildren(text("E", color(0x4b0082)),
                                     text("n", color(0x620092)),
                                     text("d", color(0x7800a1)),
                                     text("e", color(0x8f00b1)),
                                     text("r", color(0xa500c1)),
                                     text("b", color(0xbc00d0)),
                                     text("a", color(0xd200e0)),
                                     text("l", color(0xe900ef)),
                                     text("l", color(0xff00ff)));
        prototype = new ItemStack(Material.DRAGON_EGG);
        ItemMeta meta = prototype.getItemMeta();
        meta.itemName(displayName);
        meta.lore(Text.wrapLore("Official Enderball\u2122 event ball."
                                + " Earned by event participation."
                                + " Signed by StarTux in black and purple ink."
                                + " Place it on the ground and kick it!"));
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.values());
        key.markItemMeta(meta);
        prototype.setItemMeta(meta);
        blockType = blockRegistry().register(key.getId(), this, BlockType.EditPolicy.ALLOW);
        Bukkit.getPluginManager().registerEvents(this, MytemsPlugin.getInstance());
    }

    @Override
    public void onLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        if (block.getType() == Material.DRAGON_EGG) return;
        MytemsPlugin.getInstance().getLogger().info(key + " at " + block.getWorld().getName() + " " + Vec3i.of(block)
                                                  + " is not a " + Material.DRAGON_EGG);
        blockRegistry().getPlacements().remove(block, blockType);
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    void onEntityChangeBlock(final EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof FallingBlock fallingBlock)) return;
        if (fallingBlock.getBlockData().getMaterial() != Material.DRAGON_EGG) return;
        final Block block = event.getBlock();
        final BlockPlacements placements = blockRegistry().getPlacements();
        if (event.getTo().isEmpty()) {
            if (!placements.remove(block, blockType)) return;
            EntityMarker.setId(fallingBlock, key.id);
        } else {
            if (!EntityMarker.hasId(fallingBlock, key.id)) return;
            if (placements.isMarked(block)) return;
            placements.place(block, blockType);
            EntityMarker.resetId(fallingBlock);
        }
    }

    @EventHandler(ignoreCancelled = false, priority = EventPriority.LOWEST)
    void onEntityDropItem(EntityDropItemEvent event) {
        if (!(event.getEntity() instanceof FallingBlock)) return;
        FallingBlock fallingBlock = (FallingBlock) event.getEntity();
        if (fallingBlock.getBlockData().getMaterial() != Material.DRAGON_EGG) return;
        if (!EntityMarker.hasId(fallingBlock, key.id)) return;
        event.getItemDrop().setItemStack(createItemStack());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    void onPlayerInteract(PlayerInteractEvent event) {
        if (!event.hasBlock()) return;
        final Player player = event.getPlayer();
        final double height;
        switch (event.getAction()) {
        case LEFT_CLICK_BLOCK:
            height = 1.0;
            break;
        case RIGHT_CLICK_BLOCK:
            height = 0.5;
            break;
        default:
            return;
        }
        final Block block = event.getClickedBlock();
        if (block.getType() != Material.DRAGON_EGG) return;
        final BlockPlacements placements = blockRegistry().getPlacements();
        if (!placements.isAt(block, blockType)) return;
        event.setCancelled(true);
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) return;
        boolean strong = player.isSprinting();
        double strength = strong ? 1.0 : 0.7;
        Location ballLocation = block.getLocation().add(0.5, 0.0, 0.5);
        Vector vec = ballLocation.toVector().subtract(player.getLocation().toVector());
        vec.setY(0.0).normalize().setY(height).multiply(strength);
        final FallingBlock fallingBlock = block.getWorld().spawn(ballLocation, FallingBlock.class, fb -> {
                fb.setBlockData(Material.DRAGON_EGG.createBlockData());
            });
        if (fallingBlock == null) return;
        if (!placements.remove(block, blockType)) {
            fallingBlock.remove();
            return;
        }
        EntityMarker.setId(fallingBlock, key.id);
        block.setType(Material.AIR, false);
        fallingBlock.setDropItem(true);
        fallingBlock.setVelocity(vec);
        if (strong) {
            ballLocation.getWorld().playSound(ballLocation, Sound.BLOCK_ENDER_CHEST_OPEN, SoundCategory.MASTER, 1.0f, 1.66f);
        } else {
            ballLocation.getWorld().playSound(ballLocation, Sound.BLOCK_ENDER_CHEST_OPEN, SoundCategory.MASTER, 1.0f, 2.0f);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        Block block = event.getBlock();
        if (block.getType() != Material.DRAGON_EGG) return;
        if (!blockRegistry().getPlacements().isAt(block, blockType)) return;
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBlockBroken(final BlockBreakEvent event) {
        final Block block = event.getBlock();
        if (block.getType() != Material.DRAGON_EGG) return;
        blockRegistry().getPlacements().remove(block, blockType);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockDamage(BlockDamageEvent event) {
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        Block block = event.getBlock();
        if (block.getType() != Material.DRAGON_EGG) return;
        if (!blockRegistry().getPlacements().isAt(block, blockType)) return;
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockFromTo(BlockFromToEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.DRAGON_EGG) return;
        if (!blockRegistry().getPlacements().isAt(block, blockType)) return;
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBlockPlaced(final BlockPlaceEvent event) {
        if (Mytems.forItem(event.getItemInHand()) != key || !event.canBuild()) return;
        final Block block = event.getBlock();
        if (block.getType() != Material.DRAGON_EGG) return;
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), block)) return;
        final BlockPlacements placements = blockRegistry().getPlacements();
        if (placements.isMarked(block)) return;
        placements.place(block, blockType);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockPistonExtend(BlockPistonExtendEvent event) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (Block block : event.getBlocks()) {
            if (placements.isAt(block, blockType)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockPistonRetract(BlockPistonRetractEvent event) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (Block block : event.getBlocks()) {
            if (placements.isAt(block, blockType)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockExplode(BlockExplodeEvent event) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (Iterator<Block> iter = event.blockList().iterator(); iter.hasNext();) {
            if (placements.isAt(iter.next(), blockType)) {
                iter.remove();
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onEntityExplode(EntityExplodeEvent event) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        for (Iterator<Block> iter = event.blockList().iterator(); iter.hasNext();) {
            if (placements.isAt(iter.next(), blockType)) {
                iter.remove();
            }
        }
    }
}
