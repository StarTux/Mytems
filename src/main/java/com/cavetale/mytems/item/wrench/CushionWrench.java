package com.cavetale.mytems.item.wrench;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Cushion;
import org.bukkit.util.BoundingBox;

/**
 * Shift cushions up or down by one pixel with the Monkey Wrench.
 *
 * A move is only allowed if vanilla would let the cushion survive
 * at its destination (Cushion#wouldSurviveAt): its bottom must touch
 * the outline of a block below, and it must not be fully covered by
 * suffocating blocks.  In practice, a cushion can sink up to 3
 * pixels into its support and be raised back onto it.
 */
final class CushionWrench {
    private static final double PIXEL = 1.0 / 16.0;
    /** Vanilla: Cushion#hasAnchorBelow. */
    private static final double ANCHOR_DEPTH = 1.0 / 64.0;
    private static final double ANCHOR_SEARCH = 0.125;
    private static final double EPSILON = 1.0e-7;

    private CushionWrench() { }

    /**
     * Shift the cushion by the given number of pixels.
     * @return the new height in pixels within its block, or -1 on failure
     */
    static int shift(final Cushion cushion, final int pixels) {
        if (!cushion.getPassengers().isEmpty()) return -1;
        final double oldY = cushion.getY();
        final double newY = (double) Math.round(oldY * 16.0) / 16.0 + (double) pixels * PIXEL;
        final BoundingBox box = cushion.getBoundingBox().shift(0.0, newY - oldY, 0.0);
        final World world = cushion.getWorld();
        if (!hasAnchorBelow(world, box)) return -1;
        if (isCoveredBySuffocatingBlocks(world, box)) return -1;
        if (!world.getNearbyEntities(box, e -> e instanceof Cushion && !e.equals(cushion)).isEmpty()) return -1;
        final Location location = cushion.getLocation();
        location.setY(newY);
        if (!cushion.teleport(location)) return -1;
        return (int) Math.round((newY - Math.floor(newY)) * 16.0);
    }

    /**
     * Vanilla: Cushion#hasAnchorBelow.
     */
    private static boolean hasAnchorBelow(final World world, final BoundingBox box) {
        final BoundingBox anchor = new BoundingBox(box.getMinX(), box.getMinY() - ANCHOR_DEPTH, box.getMinZ(),
                                                   Math.nextDown(box.getMaxX()), box.getMinY(), Math.nextDown(box.getMaxZ()));
        final int ax = floor(anchor.getMinX());
        final int ay = floor(anchor.getMinY() - ANCHOR_SEARCH);
        final int az = floor(anchor.getMinZ());
        final int bx = floor(anchor.getMaxX());
        final int by = floor(anchor.getMaxY());
        final int bz = floor(anchor.getMaxZ());
        for (int y = ay; y <= by; y += 1) {
            for (int z = az; z <= bz; z += 1) {
                for (int x = ax; x <= bx; x += 1) {
                    final BoundingBox bounds = world.getBlockAt(x, y, z).getBoundingBox();
                    if (bounds.getVolume() <= 0.0) continue;
                    if (bounds.overlaps(anchor)) return true;
                }
            }
        }
        return false;
    }

    /**
     * Vanilla: Cushion#isCoveredBySuffocatingBlocks.
     */
    private static boolean isCoveredBySuffocatingBlocks(final World world, final BoundingBox box) {
        final int ax = floor(box.getMinX() + EPSILON);
        final int ay = floor(box.getMinY() + EPSILON);
        final int az = floor(box.getMinZ() + EPSILON);
        final int bx = floor(box.getMaxX() - EPSILON);
        final int by = floor(box.getMaxY() - EPSILON);
        final int bz = floor(box.getMaxZ() - EPSILON);
        for (int y = ay; y <= by; y += 1) {
            for (int z = az; z <= bz; z += 1) {
                for (int x = ax; x <= bx; x += 1) {
                    if (!world.getBlockAt(x, y, z).isSuffocating()) return false;
                }
            }
        }
        return true;
    }

    private static int floor(final double value) {
        return (int) Math.floor(value);
    }
}
