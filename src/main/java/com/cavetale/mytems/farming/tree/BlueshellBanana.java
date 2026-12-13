package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.worldmarker.block.BlockMarker;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Enemy;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.FarmingKeys.BLUESHELL_POINTS;

@RequiredArgsConstructor
public final class BlueshellBanana implements Listener {
    public static final int RADIUS = 8;
    public static final int COST = 3;
    public static final int CAPACITY = 12;
    private static final Color BLUE = Color.fromRGB(0x329aff);
    private final FruitTree tree;

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onEntityDeath(final EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Enemy) || event.getEntity().getKiller() == null) return;
        final Location death = event.getEntity().getLocation();
        final List<Block> roots = blockRegistry().getPlacements().nearbyRoots(tree, death, RADIUS);
        roots.removeIf(root -> !canReceive(root));
        if (roots.isEmpty()) return;
        final Block root = roots.get(ThreadLocalRandom.current().nextInt(roots.size()));
        BlockMarker.getTag(root, false, tag -> {
                BLUESHELL_POINTS.setInt(tag, points(tag) + 1);
                return true;
            });
        final Location target = root.getLocation().add(0.5, 1.5, 0.5);
        final Location start = event.getEntity().getEyeLocation();
        for (int ticks = 8; ticks <= 16; ticks += 2) {
            start.getWorld().spawnParticle(Particle.TRAIL, start, 1, 0.12, 0.12, 0.12, 0.0, new Particle.Trail(target, BLUE, ticks));
        }
        target.getWorld().playSound(target, Sound.BLOCK_SCULK_CHARGE, SoundCategory.MASTER, 0.35f, 1.3f);
    }

    private boolean canReceive(final Block root) {
        final PersistentDataContainer tag = BlockMarker.getTag(root);
        return tag != null && !FarmingKeys.LOCKED.getBoolean(tag) && points(tag) < CAPACITY && tree.isMature(root, tag);
    }

    static int points(final PersistentDataContainer tag) {
        return BLUESHELL_POINTS.getInt(tag, 0);
    }

    static void spend(final Block root) {
        BlockMarker.getTag(root, false, tag -> {
                BLUESHELL_POINTS.setInt(tag, points(tag) - COST);
                return true;
            });
    }
}
