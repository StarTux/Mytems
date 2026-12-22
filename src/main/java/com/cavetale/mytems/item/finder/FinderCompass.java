package com.cavetale.mytems.item.finder;

import com.cavetale.core.font.VanillaItems;
import com.cavetale.core.struct.Cuboid;
import com.cavetale.core.struct.Vec2i;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.core.structure.Structure;
import com.cavetale.core.structure.Structures;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.session.Favorite;
import com.cavetale.mytems.session.Session;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.scheduler.BukkitTask;
import static com.cavetale.mytems.MytemsPlugin.plugin;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.*;
import static net.kyori.adventure.text.format.TextDecoration.BOLD;
import static net.kyori.adventure.text.format.TextDecoration.ITALIC;

/**
 * Display nearby structures in the action bar, like a compass.
 *
 * The bar is divided into slots which are exactly one icon wide, so
 * its total width never changes and the center slot always lines up
 * with the crosshair. Brackets around the center slot serve as the
 * sight. They are gray unless the captured structure is between
 * them. Labels mark both ends:
 * -90|   O     [O]  O     |+90
 */
@RequiredArgsConstructor
public final class FinderCompass {
    /** Degrees to either side, for a total view cone of 180 degrees. */
    private static final double MAX_ANGLE = 90.0;
    /** How far from the center an icon may be to get targeted. */
    private static final double TARGET_ANGLE = 9.0;
    /** Slots to either side of the center slot. */
    private static final int SIDE_SLOTS = 12;
    /** How long the bar keeps updating after the last click, turn or move. */
    private static final int IDLE_TICKS = 100;
    /**
     * An unchanged bar is sent again after this many ticks because
     * the client fades it out.
     */
    private static final int RESEND_TICKS = 20;
    /**
     * Holding the right mouse button repeats the click every 4 ticks.
     * Repeats within this many ticks do not count as another click.
     */
    private static final int HOLD_TICKS = 6;
    /** Unknown structures which were already logged. */
    private static final Set<NamespacedKey> UNKNOWN_KEYS = new HashSet<>();

    private final Player player;
    private final ItemStack item;
    private final FinderTag tag;
    /** The structure captured by the click, or null if it missed. */
    private Structure captured;

    /**
     * The live display which was started by a click.
     */
    private static final class Display implements Favorite {
        private FinderCompass compass;
        private BukkitTask task;
        private int heldSlot;
        private Location lastLocation;
        private int endTick;
        private int lastSend;
        private Component lastBar;
        private int lastClick = -HOLD_TICKS - 1;

        @Override
        public void onSessionDisable(Session session) {
            stop();
        }

        private void stop() {
            if (task != null) {
                task.cancel();
                task = null;
            }
            compass = null;
            lastBar = null;
        }
    }

    /**
     * Handle a right click with the item. Ignore the repeated clicks
     * caused by holding the button, so that only deliberate clicks
     * change the target.
     */
    public void click() {
        final Display display = getDisplay(player);
        final int now = Bukkit.getCurrentTick();
        final boolean held = now - display.lastClick <= HOLD_TICKS;
        display.lastClick = now;
        if (held) return;
        use();
    }

    /**
     * Point the item at the structure in the center, or at nothing if
     * there is none. Then keep displaying the compass until the
     * player stops turning and moving for a while.
     */
    private void use() {
        final Found[] slots = scan();
        final Found target = slots[SIDE_SLOTS];
        final Location location = player.getLocation();
        if (target != null) {
            pointAt(target);
            captured = target.structure();
            player.playSound(location, Sound.ITEM_LODESTONE_COMPASS_LOCK, SoundCategory.MASTER, 1f, 2f);
        } else {
            pointAtNothing();
            captured = null;
            if (!isEmpty(slots)) {
                player.playSound(location, Sound.ITEM_SPYGLASS_USE, SoundCategory.MASTER, 1f, 1.25f);
            } else {
                player.playSound(location, Sound.BLOCK_NOTE_BLOCK_BASS, SoundCategory.MASTER, 1f, 0.5f);
            }
        }
        final Display display = getDisplay(player);
        final int now = Bukkit.getCurrentTick();
        display.compass = this;
        display.heldSlot = player.getInventory().getHeldItemSlot();
        display.lastLocation = location;
        display.endTick = now + IDLE_TICKS;
        display.lastSend = now;
        display.lastBar = createDisplay(slots);
        player.sendActionBar(display.lastBar);
        if (display.task == null) {
            display.task = Bukkit.getScheduler().runTaskTimer(plugin(), () -> tick(player, display), 1L, 1L);
        }
    }

    /**
     * Update the live display. This never changes the target.
     *
     * The display is cleared when the Finder leaves the main hand,
     * and fades out when the player is idle.
     */
    private static void tick(Player player, Display display) {
        if (!display.compass.isHeld(display.heldSlot)) {
            display.stop();
            player.sendActionBar(empty());
            return;
        }
        final int now = Bukkit.getCurrentTick();
        final Location location = player.getLocation();
        if (didMove(display.lastLocation, location)) {
            display.lastLocation = location;
            display.endTick = now + IDLE_TICKS;
        }
        if (now >= display.endTick) {
            display.stop();
            return;
        }
        final Component bar = display.compass.createDisplay(display.compass.scan());
        if (now - display.lastSend < RESEND_TICKS && bar.equals(display.lastBar)) {
            return;
        }
        display.lastSend = now;
        display.lastBar = bar;
        player.sendActionBar(bar);
    }

    private boolean isHeld(int heldSlot) {
        return player.getInventory().getHeldItemSlot() == heldSlot
            && Mytems.forItem(player.getInventory().getItemInMainHand()) == tag.getUpgradableItemTier().getMytems();
    }

    /**
     * Check if the player turned or moved horizontally. Anything else
     * does not affect the compass.
     */
    private static boolean didMove(Location from, Location to) {
        return from.getYaw() != to.getYaw()
            || from.getX() != to.getX()
            || from.getZ() != to.getZ();
    }

    private static Display getDisplay(Player player) {
        return Session.of(player).getFavorites().getOrSet(Display.class, Display::new);
    }

    /**
     * Arrange all structures in view in their slots. The center slot
     * contains the structure which a click will target, if any.
     */
    private Found[] scan() {
        final Found[] slots = new Found[SIDE_SLOTS * 2 + 1];
        for (Found found : find()) {
            final int slot = SIDE_SLOTS + (int) Math.round(found.angle() * SIDE_SLOTS / MAX_ANGLE);
            if (slots[slot] == null || found.distance() < slots[slot].distance()) {
                slots[slot] = found;
            }
        }
        final int targetSlot = findTargetSlot(slots);
        if (targetSlot >= 0) {
            // Snap the target into the brackets
            final Found target = slots[targetSlot];
            slots[targetSlot] = null;
            slots[SIDE_SLOTS] = target;
        }
        return slots;
    }

    private static boolean isEmpty(Found[] slots) {
        for (Found found : slots) {
            if (found != null) return false;
        }
        return true;
    }

    private Component createDisplay(Found[] slots) {
        if (isEmpty(slots)) {
            return textOfChildren(
                VanillaItems.BARRIER,
                text(" No structures ahead within " + tag.getRange() + " blocks", RED)
            );
        }
        return createBar(slots);
    }

    /**
     * Find all structures within range and the view cone.
     */
    private List<Found> find() {
        final int range = tag.getRange();
        final Location location = player.getLocation();
        final World world = location.getWorld();
        final Vec2i center = Vec3i.of(location).toVec2i();
        final Cuboid cuboid = new Cuboid(
            center.x - range,
            world.getMinHeight(),
            center.z - range,
            center.x + range,
            world.getMaxHeight(),
            center.z + range
        );
        final List<FoundType> findable = tag.getFindableStructures();
        final List<Found> result = new ArrayList<>();
        for (Structure structure : Structures.get().getStructuresWithin(world, cuboid)) {
            final FoundType foundType = FoundType.of(structure.getKey());
            if (foundType == null) {
                if (UNKNOWN_KEYS.add(structure.getKey())) {
                    plugin().getLogger().warning("[Finder] Unknown structure: " + structure.getKey());
                }
                continue;
            }
            if (!findable.contains(foundType)) {
                continue;
            }
            final int distance = structure.getBoundingBox().getCenter().toVec2i().roundedDistance(center);
            if (distance > range) {
                continue;
            }
            final Vec3i vector = getTargetVector(structure);
            final double angle = getAngle(location, vector);
            if (Math.abs(angle) > MAX_ANGLE) {
                continue;
            }
            result.add(new Found(structure, foundType, vector, distance, angle));
        }
        return result;
    }

    /**
     * Pick a random location within the structure. It is always the
     * same for any given structure so that its icon does not jump
     * around between clicks.
     */
    private static Vec3i getTargetVector(Structure structure) {
        final Cuboid box = structure.getBoundingBox();
        return box.getRandomVector(new Random(31L * box.getMin().hashCode() + structure.getInternalId()));
    }

    /**
     * Get the horizontal angle between the viewing direction and a
     * vector, between -180 (left) and 180 (right).
     */
    private static double getAngle(Location location, Vec3i vector) {
        final double dx = vector.x + 0.5 - location.getX();
        final double dz = vector.z + 0.5 - location.getZ();
        final double yaw = Math.toDegrees(Math.atan2(-dx, dz));
        return Math.IEEEremainder(yaw - location.getYaw(), 360.0);
    }

    /**
     * Find the slot of the visible structure closest to the center.
     *
     * @return the slot index or -1 if no structure is close enough
     */
    private static int findTargetSlot(Found[] slots) {
        int result = -1;
        double min = TARGET_ANGLE;
        for (int i = 0; i < slots.length; i += 1) {
            if (slots[i] == null) continue;
            final double angle = Math.abs(slots[i].angle());
            if (angle <= min) {
                min = angle;
                result = i;
            }
        }
        return result;
    }

    /**
     * Create the bar. Everything left and right of the center slot
     * must be equally wide to keep it centered.
     */
    private Component createBar(Found[] slots) {
        final TextColor color = isCaptured(slots[SIDE_SLOTS])
            ? tag.getUpgradableItemTier().getColor()
            : GRAY;
        return textOfChildren(
            text("-90", WHITE),
            text("|", GRAY),
            createSlots(slots, 0, SIDE_SLOTS),
            text("[", color),
            createSlots(slots, SIDE_SLOTS, SIDE_SLOTS + 1),
            text("]", color),
            createSlots(slots, SIDE_SLOTS + 1, slots.length),
            text("|", GRAY),
            text("+90", WHITE)
        );
    }

    /**
     * Compare by id because the structure cache may reload the
     * structure as another object.
     */
    private boolean isCaptured(Found found) {
        return found != null
            && captured != null
            && found.structure().getInternalId() == captured.getInternalId()
            && found.structure().getWorldName().equals(captured.getWorldName());
    }

    /**
     * Create the icons and gaps for a range of slots.
     *
     * @param from the first slot
     * @param to the last slot, exclusive
     */
    private static Component createSlots(Found[] slots, int from, int to) {
        final List<Component> components = new ArrayList<>();
        int gap = 0;
        for (int i = from; i < to; i += 1) {
            if (slots[i] == null) {
                gap += 1;
                continue;
            }
            if (gap > 0) {
                components.add(createGap(gap));
                gap = 0;
            }
            components.add(slots[i].type().getChatIcon());
        }
        if (gap > 0) {
            components.add(createGap(gap));
        }
        return textOfChildren(components.toArray(Component[]::new));
    }

    /**
     * Create an empty space as wide as the given number of icons. An
     * icon is 9 pixels wide, including the 1 pixel separator. So are
     * one regular space (4) and one bold space (5) combined.
     */
    private static Component createGap(int size) {
        final String spaces = " ".repeat(size);
        return textOfChildren(text(spaces), text(spaces, null, BOLD));
    }

    /**
     * Point the item at a structure.
     */
    private void pointAt(Found found) {
        final FinderTier tier = tag.getUpgradableItemTier();
        final Location location = player.getLocation();
        final Location lodestone = found.vector().toCenterLocation(location.getWorld());
        lodestone.setY(location.getY());
        item.editMeta(CompassMeta.class, meta -> {
                meta.setLodestone(lodestone);
                meta.setLodestoneTracked(false);
                meta.displayName(textOfChildren(tier.getMytems(), text(found.type().getDisplayName(), tier.getColor())).decoration(ITALIC, false));
            });
    }

    /**
     * Remove the target and its name. The needle spins without a
     * target.
     */
    private void pointAtNothing() {
        if (!(item.getItemMeta() instanceof CompassMeta oldMeta) || !oldMeta.isLodestoneCompass()) {
            return;
        }
        item.editMeta(CompassMeta.class, meta -> {
                meta.clearLodestone();
                meta.displayName(null);
            });
    }
}
