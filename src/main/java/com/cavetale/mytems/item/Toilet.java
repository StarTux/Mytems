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
import com.cavetale.worldmarker.entity.EntityMarker;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.format.TextColor.color;

@RequiredArgsConstructor
public final class Toilet implements Mytem, BlockBehavior.Rendered, Listener {
    @Getter private final Mytems key;
    @Getter private Component displayName;
    private ItemStack emptyPrototype;
    private ItemStack prototype;
    private BlockType blockType;
    Map<Block, Seat> blockMap = new HashMap<>();
    Map<UUID, Seat> uuidMap = new HashMap<>();

    @RequiredArgsConstructor
    static final class Seat {
        final Block block;
        final ArmorStand armorStand;
        final BlockFace facing;
    }

    @Override
    public void enable() {
        displayName = text("Toilet").color(color(0xa0a0a0));
        prototype = new ItemStack(key.material);
        ItemMeta meta = prototype.getItemMeta();
        meta.itemName(displayName);
        key.markItemMeta(meta);
        prototype.setItemMeta(meta);
        emptyPrototype = new ItemStack(key.material);
        key.markItemStack(emptyPrototype);
        blockType = blockRegistry().register(key.getId(), this, BlockType.EditPolicy.ALLOW);
        Bukkit.getPluginManager().registerEvents(this, MytemsPlugin.getInstance());
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        final List<ItemFrame> frames = findFrames(block);
        if (block.getType() == Material.BARRIER) return;
        if (blockRegistry().getPlacements().remove(block, placement.type())) {
            frames.forEach(ItemFrame::remove);
            MytemsPlugin.getInstance().getLogger().info(key + " at " + block.getWorld().getName() + " " + Vec3i.of(block)
                                                      + " is not a " + Material.BARRIER);
        }
    }

    private List<ItemFrame> findFrames(final Block block) {
        return blockRegistry().getPlacements().getRenderers().findNearby(block, block.getLocation().add(0.5, 0.5, 0.5), ItemFrame.class, frame ->
                frame.isFixed() && !frame.isVisible() && block.equals(frame.getLocation().getBlock())
                && EntityMarker.hasId(frame, key.id) && Mytems.forItem(frame.getItem()) == key);
    }

    @Override
    public void disable() {
        for (Seat seat : new ArrayList<>(blockMap.values())) {
            disableSeat(seat);
        }
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }

    @Override
    public void onBlockPlace(BlockPlaceEvent event, Player player, ItemStack unused) {
        if (event.isCancelled()) return;
        event.setCancelled(true);
        final BlockFace facing;
        Block block = event.getBlock();
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) return;
        Block against = event.getBlockAgainst();
        int dx = block.getX() - against.getX();
        int dz = block.getZ() - against.getZ();
        if (dx != 0) {
            facing = dx > 0 ? BlockFace.EAST : BlockFace.WEST;
        } else if (dz != 0) {
            facing = dz > 0 ? BlockFace.SOUTH : BlockFace.NORTH;
        } else {
            Vector dir = player.getLocation().getDirection();
            if (Math.abs(dir.getX()) > Math.abs(dir.getZ())) {
                facing = dir.getX() > 0 ? BlockFace.WEST : BlockFace.EAST;
            } else {
                facing = dir.getZ() > 0 ? BlockFace.NORTH : BlockFace.SOUTH;
            }
        }
        EquipmentSlot hand = event.getHand();
        Bukkit.getScheduler().runTask(MytemsPlugin.getInstance(), () -> {
                // Do this on the next tick so the placed block,
                // albeit cancelled, does not interfere.
                if (!player.isValid()) return;
                if (!block.isEmpty()) return;
                final BlockPlacements placements = blockRegistry().getPlacements();
                if (placements.isMarked(block)) return;
                ItemStack itemStack = player.getInventory().getItem(hand);
                if (Mytems.forItem(itemStack) != key) return;
                ItemFrame itemFrame;
                Location location = block.getLocation().add(0.5, 0.5, 0.5);
                try {
                    itemFrame = location.getWorld().spawn(location, ItemFrame.class, e -> {
                            e.setFixed(true);
                            e.setFacingDirection(facing);
                            e.setPersistent(true);
                            e.setVisible(false);
                            e.setItem(emptyPrototype.clone());
                            e.setItemDropChance(0.0f);
                            e.setFixed(true);
                        });
                } catch (IllegalArgumentException iae) {
                    return;
                }
                EntityMarker.setId(itemFrame, key.id);
                block.setType(Material.BARRIER);
                placements.place(block, blockType);
                placements.getRenderers().bind(itemFrame, block);
                if (player.getGameMode() != GameMode.CREATIVE) {
                    itemStack.subtract();
                }
            });
    }

    @EventHandler(ignoreCancelled = false, priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        switch (event.getAction()) {
        case RIGHT_CLICK_BLOCK: break;
        default: return;
        }
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!event.hasBlock()) return;
        Block block = event.getClickedBlock();
        if (!block.getRelative(0, 1, 0).isPassable()) return;
        Player player = event.getPlayer();
        if (player.isSneaking()) return;
        if (player.getGameMode() == GameMode.SPECTATOR) return;
        if (player.isInsideVehicle()) return;
        if (isOccupied(block)) return;
        if (!blockRegistry().getPlacements().isAt(block, blockType)) return;
        Location loc = block.getLocation().add(0.5, 0.5, 0.5);
        final List<ItemFrame> frames = findFrames(block);
        if (frames.size() != 1) return;
        final BlockFace face = frames.getFirst().getFacing();
        event.setCancelled(true);
        Vector dir = face.getDirection();
        loc = loc.setDirection(face.getDirection());
        loc = loc.add(dir.normalize().multiply(0.1));
        loc = loc.add(0, -0.3, 0);
        ArmorStand armorStand = loc.getWorld().spawn(loc, ArmorStand.class, as -> {
                as.setPersistent(false);
                as.setVisible(false);
                as.setMarker(true);
            });
        if (armorStand == null) return;
        Location ploc = player.getLocation();
        ploc.setDirection(loc.getDirection());
        player.teleport(ploc);
        if (!armorStand.addPassenger(player)) {
            armorStand.remove();
            return;
        }
        Seat seat = new Seat(block, armorStand, face);
        enableSeat(seat);
        loc.getWorld().playSound(loc, Sound.BLOCK_NOTE_BLOCK_TRUMPET_OXIDIZED, SoundCategory.PLAYERS, 1.0f, 0.5f);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onBlockDamage(BlockDamageEvent event) {
        final Block block = event.getBlock();
        final BlockPlacements placements = blockRegistry().getPlacements();
        if (!placements.isAt(block, blockType)) return;
        final Player player = event.getPlayer();
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) return;
        final List<ItemFrame> frames = findFrames(block);
        if (!placements.remove(block, blockType)) return;
        event.setCancelled(true);
        disableSeat(block);
        Location loc = block.getLocation().add(0.5, 0.5, 0.5);
        frames.forEach(ItemFrame::remove);
        if (block.getType() == Material.BARRIER) {
            block.setType(Material.AIR);
        }
        if (!frames.isEmpty() && block.getWorld().getGameRuleValue(GameRule.DO_TILE_DROPS)) {
            loc.getWorld().dropItem(loc, createItemStack());
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        final Block block = event.getBlock();
        final BlockPlacements placements = blockRegistry().getPlacements();
        if (!placements.isAt(block, blockType)) return;
        final List<ItemFrame> frames = findFrames(block);
        if (!placements.remove(block, blockType)) return;
        disableSeat(block);
        frames.forEach(ItemFrame::remove);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (!(player.getVehicle() instanceof ArmorStand)) return;
        ArmorStand armorStand = (ArmorStand) player.getVehicle();
        Seat seat = uuidMap.get(armorStand.getUniqueId());
        if (seat != null) disableSeat(seat);
    }

    @EventHandler
    public void onEntityDismount(EntityDismountEvent event) {
        if (!(event.getDismounted() instanceof ArmorStand)) return;
        ArmorStand armorStand = (ArmorStand) event.getDismounted();
        Seat seat = uuidMap.get(armorStand.getUniqueId());
        if (seat == null) return;
        disableSeat(seat);
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            Bukkit.getScheduler().runTask(MytemsPlugin.getInstance(), () -> {
                    Location ploc = player.getLocation();
                    Location loc = seat.block.getLocation().add(0.5 + seat.facing.getModX(),
                                                                0.0,
                                                                0.5 + seat.facing.getModZ());
                    if (!loc.getWorld().equals(ploc.getWorld())) return;
                    if (ploc.distance(loc) > 2.0) return;
                    loc.setDirection(ploc.getDirection());
                    player.teleport(loc);
                });
        }
    }

    boolean isOccupied(Block block) {
        Seat seat = blockMap.get(block);
        if (seat == null) return false;
        if (seat.armorStand.isValid() && !seat.armorStand.getPassengers().isEmpty()) {
            return true;
        }
        disableSeat(seat);
        return false;
    }

    void disableSeat(Seat seat) {
        blockMap.remove(seat.block);
        uuidMap.remove(seat.armorStand.getUniqueId());
        seat.armorStand.remove();
    }

    void enableSeat(Seat seat) {
        blockMap.put(seat.block, seat);
        uuidMap.put(seat.armorStand.getUniqueId(), seat);
    }

    void disableSeat(Block block) {
        Seat seat = blockMap.get(block);
        if (seat != null) disableSeat(seat);
    }
}
