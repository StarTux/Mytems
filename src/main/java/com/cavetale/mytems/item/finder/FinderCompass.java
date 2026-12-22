package com.cavetale.mytems.item.finder;

import com.cavetale.core.font.VanillaItems;
import com.cavetale.core.struct.Cuboid;
import com.cavetale.core.struct.Vec2i;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.core.structure.Structure;
import com.cavetale.core.structure.Structures;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.session.Session;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import lombok.Value;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import static com.cavetale.mytems.MytemsPlugin.plugin;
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
 * sight, and labels mark both ends:
 * -90|   O     [O]  O     |+90
 */
@Value
public final class FinderCompass {
    /** Degrees to either side, for a total view cone of 180 degrees. */
    private static final double MAX_ANGLE = 90.0;
    /** How far from the center an icon may be to get targeted. */
    private static final double TARGET_ANGLE = 9.0;
    /** Slots to either side of the center slot. */
    private static final int SIDE_SLOTS = 12;
    /**
     * Holding the right mouse button repeats the click every 4 ticks.
     * Clicks in quicker succession than this do not repeat the sound.
     */
    private static final long HOLD_MILLIS = 500L;
    /** Unknown structures which were already logged. */
    private static final Set<NamespacedKey> UNKNOWN_KEYS = new HashSet<>();

    private final Player player;
    private final ItemStack item;
    private final FinderTag tag;

    private enum Outcome {
        /** The item points at the structure in the center. */
        CAPTURED,
        /** There are structures in view, but none in the center. */
        MISSED,
        /** There are no structures in view. */
        NOTHING;
    }

    private static final class Favorite {
        private long lastUse;
        private Outcome lastOutcome;
    }

    /**
     * Show the compass once. Point the item at the structure in the
     * center, or at nothing if there is none.
     */
    public void use() {
        final Found[] slots = new Found[SIDE_SLOTS * 2 + 1];
        final List<Found> foundList = find();
        for (Found found : foundList) {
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
            final boolean isNew = pointAt(target);
            player.sendActionBar(createBar(slots));
            playSound(Outcome.CAPTURED, isNew);
            return;
        }
        pointAtNothing();
        if (!foundList.isEmpty()) {
            player.sendActionBar(createBar(slots));
            playSound(Outcome.MISSED, false);
        } else {
            player.sendActionBar(
                textOfChildren(
                    VanillaItems.BARRIER,
                    text(" No structures ahead within " + tag.getRange() + " blocks", RED)
                )
            );
            playSound(Outcome.NOTHING, false);
        }
    }

    /**
     * Play the sound for an outcome. While the button is held, only
     * play it when something changes.
     */
    private void playSound(Outcome outcome, boolean force) {
        final Favorite favorite = Session.of(player).getFavorites().getOrSet(Favorite.class, Favorite::new);
        final long now = System.currentTimeMillis();
        final boolean held = now - favorite.lastUse <= HOLD_MILLIS;
        final boolean changed = outcome != favorite.lastOutcome;
        favorite.lastUse = now;
        favorite.lastOutcome = outcome;
        if (held && !changed && !force) return;
        final Location location = player.getLocation();
        switch (outcome) {
        case CAPTURED:
            player.playSound(location, Sound.ITEM_LODESTONE_COMPASS_LOCK, SoundCategory.MASTER, 1f, 2f);
            break;
        case MISSED:
            player.playSound(location, Sound.ITEM_SPYGLASS_USE, SoundCategory.MASTER, 1f, 1.25f);
            break;
        case NOTHING:
            player.playSound(location, Sound.BLOCK_NOTE_BLOCK_BASS, SoundCategory.MASTER, 1f, 0.5f);
            break;
        default: break;
        }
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
        final TextColor color = tag.getUpgradableItemTier().getColor();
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
     *
     * @return true if the target is new, false if the item was already
     *   pointing at it.
     */
    private boolean pointAt(Found found) {
        final FinderTier tier = tag.getUpgradableItemTier();
        final Mytems mytems = tier.getMytems();
        final Location location = player.getLocation();
        final Location lodestone = found.vector().toCenterLocation(location.getWorld());
        lodestone.setY(location.getY());
        final boolean isNew = !isPointingAt(lodestone);
        item.editMeta(CompassMeta.class, meta -> {
                if (isNew) {
                    meta.setLodestone(lodestone);
                    meta.setLodestoneTracked(false);
                }
                meta.displayName(textOfChildren(mytems, text(found.type().getDisplayName(), tier.getColor())).decoration(ITALIC, false));
            });
        return isNew;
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

    /**
     * Compare the current target, disregarding the Y level because it
     * is copied from the player.
     */
    private boolean isPointingAt(Location lodestone) {
        if (!(item.getItemMeta() instanceof CompassMeta meta) || !meta.hasLodestone()) {
            return false;
        }
        final Location old = meta.getLodestone();
        return old != null
            && lodestone.getWorld().equals(old.getWorld())
            && lodestone.getBlockX() == old.getBlockX()
            && lodestone.getBlockZ() == old.getBlockZ();
    }
}
