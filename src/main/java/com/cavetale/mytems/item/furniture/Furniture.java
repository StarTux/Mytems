package com.cavetale.mytems.item.furniture;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.core.event.block.PlayerBreakBlockEvent;
import com.cavetale.core.event.block.PlayerChangeBlockEvent;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.worldmarker.block.BlockMarker;
import com.cavetale.worldmarker.entity.EntityMarker;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.util.Items.tooltip;
import static java.util.Objects.requireNonNull;

/**
 * This class represents a furniture, both the item and the placed block.
 *
 * Furniture will turn into one or more blocks (usually barriers) when
 * placed, with one or more Item Displays.
 * This is remembered via BlockMarker which stores the Mytems id in
 * each block, together with the origin block, provided more than one
 * block are placed.
 *
 * It can be broken with a single left click which results in the
 * removal of all furniture blocks, which are determined via flood
 * fill.  It also returns a single furniture item.
 */
@Getter
public final class Furniture implements Mytem {
    private final Mytems key;
    private final FurnitureType furnitureType;
    private ItemStack prototype;
    private BlockType blockType;

    public Furniture(final Mytems key) {
        this.key = key;
        this.furnitureType = requireNonNull(FurnitureType.of(key), "mytems:" + key);
    }

    @Override
    public void enable() {
        this.prototype = new ItemStack(key.material);
        furnitureType.enable();
        prototype.editMeta(meta -> {
                key.markItemMeta(meta);
                tooltip(meta, List.of(getDisplayName()));
            });
        blockType = blockRegistry().register(key.getId(), new FurnitureBlockEventHandler(this), BlockType.EditPolicy.PROTECT);
    }

    @Override
    public Component getDisplayName() {
        return furnitureType.getDisplayName();
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }

    @Override
    public void onBlockPlace(BlockPlaceEvent event, Player player, ItemStack item) {
        event.setCancelled(true);
    }

    @Override
    public void onPlayerRightClick(PlayerInteractEvent event, Player player, ItemStack item) {
        if (event.useItemInHand() == Event.Result.DENY) {
            return;
        }
        if (!event.hasBlock()) return;
        event.setCancelled(true);
        final Block block = event.getClickedBlock().getRelative(event.getBlockFace());
        Bukkit.getScheduler().runTask(mytemsPlugin(), () -> {
                final ItemStack item2 = player.getInventory().getItem(event.getHand());
                if (!item.equals(item2)) return;
                if (placeFurniture(player, block, item2)) {
                    block.getWorld().playSound(block.getLocation().add(0.5, 0.5, 0.5), Sound.BLOCK_WOOD_PLACE, 1.0f, 0.5f);
                }
            });
    }

    /**
     * This method places the furniture one tick after the player
     * clicked.  This method must take into account the orientation of
     * the player as well as the shape of the furniture.
     */
    private boolean placeFurniture(Player player, Block originBlock, ItemStack item) {
        // Test origin block
        if (!originBlock.isEmpty() && originBlock.getType() != Material.LIGHT) return false;
        if (BlockMarker.getId(originBlock) != null) return false;
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, originBlock)) {
            return false;
        }
        // Determine facing direction
        final BlockFace facing;
        final Vector dir = player.getLocation().getDirection();
        if (Math.abs(dir.getX()) > Math.abs(dir.getZ())) {
            facing = dir.getX() > 0 ? BlockFace.WEST : BlockFace.EAST;
        } else {
            facing = dir.getZ() > 0 ? BlockFace.NORTH : BlockFace.SOUTH;
        }
        // Create block data
        final Map<Vec3i, BlockData> blockDataMap = furnitureType.getImplementation().createBlockData(facing);
        for (Vec3i blockVector : blockDataMap.keySet()) {
            final Block block = originBlock.getRelative(blockVector.x, blockVector.y, blockVector.z);
            if (!block.isEmpty() && block.getType() != Material.LIGHT) return false;
            if (BlockMarker.getId(block) != null) return false;
            if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) {
                return false;
            }
        }
        for (Map.Entry<Vec3i, BlockData> entry : blockDataMap.entrySet()) {
            final Vec3i blockVector = entry.getKey();
            final Block block = originBlock.getRelative(blockVector.x, blockVector.y, blockVector.z);
            final BlockData blockData = entry.getValue();
            new PlayerChangeBlockEvent(player, block, blockData, item).callEvent();
            block.setBlockData(blockData, false);
        }
        final BlockPlacements placements = blockRegistry().getPlacements();
        placements.place(originBlock, blockType);
        for (Vec3i blockVector : blockDataMap.keySet()) {
            if (Vec3i.ZERO.equals(blockVector)) continue;
            placements.place(originBlock.getRelative(blockVector.x, blockVector.y, blockVector.z), originBlock, blockType);
        }
        furnitureType.getImplementation().spawnItemDisplay(player, originBlock, facing);
        if (player.getGameMode() != GameMode.CREATIVE) {
            item.subtract(1);
        }
        return true;
    }

    /**
     * Find all blocks adjacend that belong to the furniture of this type and
     * have the given block as their origin.
     *
     * We use a simple flood fill.
     */
    private List<Block> findFurnitureBlocks(Block originBlock) {
        final BlockPlacements placements = blockRegistry().getPlacements();
        final PlacedBlock origin = placements.findAt(originBlock);
        if (origin == null || origin.type() != blockType || !originBlock.equals(origin.root())) return List.of();
        final Set<Vec3i> done = new HashSet<>();
        final List<Block> result = new ArrayList<>();
        result.add(originBlock);
        final Vec3i originVector = Vec3i.of(originBlock);
        done.add(originVector);
        for (int blockIndex = 0; blockIndex < result.size(); blockIndex += 1) {
            final Block currentBlock = result.get(blockIndex);
            for (int dy = -1; dy <= 1; dy += 1) {
                for (int dz = -1; dz <= 1; dz += 1) {
                    for (int dx = -1; dx <= 1; dx += 1) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        final Block nbor = currentBlock.getRelative(dx, dy, dz);
                        final Vec3i nborVec = Vec3i.of(nbor);
                        if (done.contains(nborVec)) continue;
                        done.add(nborVec);
                        final PlacedBlock part = placements.findAt(nbor);
                        if (part == null || part.type() != blockType || !originBlock.equals(part.root())) continue;
                        result.add(nbor);
                    }
                }
            }
        }
        return result;
    }

    /**
     * Break this furniture with origina at originBlock.
     *
     * We allow breaking if the player is allowed to break the origin
     * block.
     */
    protected boolean breakFurniture(Player player, Block originBlock) {
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, originBlock)) {
            return false;
        }
        final List<Block> blocks = findFurnitureBlocks(originBlock);
        if (blocks.isEmpty()) return false;
        furnitureType.getImplementation().onBreakFurniture(player, originBlock, blocks);
        for (Block block : blocks) {
            new PlayerBreakBlockEvent(player, block);
            blockRegistry().getPlacements().remove(block, blockType);
            block.setBlockData(Material.AIR.createBlockData());
            for (Entity entity : block.getWorld().getNearbyEntities(BoundingBox.of(block))) {
                if (EntityMarker.hasId(entity, key.getId())) {
                    entity.remove();
                } else if (entity instanceof ItemDisplay display && Mytems.forItem(display.getItemStack()) == key) {
                    display.remove();
                }
            }
        }
        if (player.getGameMode() != GameMode.CREATIVE) {
            originBlock.getWorld().dropItem(originBlock.getLocation().add(0.5, 0.5, 0.5), createItemStack());
        }
        return true;
    }
}
