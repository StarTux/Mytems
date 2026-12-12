package com.cavetale.mytems;

import com.cavetale.core.command.CommandArgCompleter;
import com.cavetale.core.command.CommandNode;
import com.cavetale.core.command.CommandWarn;
import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.CropBlock;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.FarmlandRules;
import com.cavetale.mytems.farming.GreenThumb;
import com.cavetale.mytems.farming.GrowthLock;
import com.cavetale.mytems.farming.GrowthTestable;
import com.cavetale.mytems.farming.PlantSegments;
import com.cavetale.mytems.farming.SeasonalCropRules;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.worldmarker.block.BlockMarker;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import static com.cavetale.mytems.MytemsPlugin.plugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.*;

@RequiredArgsConstructor
public final class MytemsFarmingCommand {
    private final CommandNode farmingNode;

    public void enable() {
        farmingNode.addChild("lockgrowth").denyTabCompletion().description("Toggle decorative mode for the targeted plant")
            .playerCaller(this::lockGrowth);
        farmingNode.addChild("inspect").denyTabCompletion().description("Inspect the crop or tree you are looking at")
            .playerCaller(this::inspect);
        farmingNode.addChild("cheatgrowth").arguments("[days] [radius]")
            .description("Advance a targeted plant or all plants within a radius of you")
            .playerCaller(this::cheatGrowth);
        farmingNode.addChild("cheatwater").denyTabCompletion()
            .description("Speed up plant drinking")
            .playerCaller(this::cheatWater);
        farmingNode.addChild("getseason").denyTabCompletion()
            .description("Show the current farming season and when it changes")
            .senderCaller(this::getSeason);
        farmingNode.addChild("setseason").arguments("<window>")
            .completers(CommandArgCompleter.enumLowerList(SeasonWindow.class))
            .description("Set the current farming season window")
            .senderCaller(this::setSeason);
    }

    private void getSeason(final CommandSender sender) {
        final Instant now = Instant.now();
        final SeasonCycle.Window current = Farming.seasons().current(now);
        if (current == null) throw new CommandWarn("Waiting for the authoritative farming season.");
        final Duration remaining = Duration.between(now, current.endsAt());
        final String timeLeft = remaining.toMinutes() == 0
            ? "less than a minute"
            : remaining.toDays() + "d " + remaining.toHoursPart() + "h " + remaining.toMinutesPart() + "m";
        sender.sendMessage(textOfChildren(
                               text(current.season().getDisplayName(), GREEN),
                               text(" · " + timeLeft + " remaining", YELLOW),
                               text(" · " + current.season().next().getDisplayName() + " next", GRAY)));
    }

    private boolean setSeason(final CommandSender sender, final String[] args) {
        if (args.length != 1) return false;
        final SeasonWindow window = CommandArgCompleter.requireEnum(SeasonWindow.class, args[0]);
        final Instant now = Instant.now();
        final SeasonCycle.Window current;
        try {
            current = Farming.setSeason(window, now);
        } catch (IllegalStateException error) {
            throw new CommandWarn(error.getMessage());
        }
        final long days = Duration.between(current.startsAt(), current.endsAt()).toDays();
        sender.sendMessage(text(window.getDisplayName() + " will last " + days + " days.", GREEN));
        return true;
    }

    private PlacedBlock targetPlant(final Player player) {
        final Location eye = player.getEyeLocation();
        final double reach = player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE).getValue();
        final RayTraceResult hit = player.getWorld().rayTrace(eye, eye.getDirection(), reach, FluidCollisionMode.NEVER,
                                                            false, 0.0, entity -> entity instanceof Interaction && PlantSegments.target(entity) != null);
        if (hit == null) throw new CommandWarn("Look at a plant or its support.");
        final PlacedBlock part = hit.getHitEntity() != null
            ? PlantSegments.target(hit.getHitEntity())
            : blockRegistry().getPlacements().findAt(hit.getHitBlock());
        if (part == null || !(part.type().behavior() instanceof GrowthTestable)) throw new CommandWarn("No plant here.");
        return part;
    }

    private void lockGrowth(final Player player) {
        final PlacedBlock part = targetPlant(player);
        final Block root = part.root();
        if (root == null) throw new CommandWarn("Plant root is unavailable.");
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, root)
            || (!root.equals(part.block()) && !PlayerBlockAbilityQuery.Action.BUILD.query(player, part.block()))) {
            throw new CommandWarn("You cannot edit this plant.");
        }
        final boolean locked = GrowthLock.toggle(root);
        player.sendMessage(locked
                           ? text("Growth locked. Breaking this plant drops nothing.", YELLOW)
                           : text("Growth unlocked.", GREEN));
    }

    private void inspect(final Player player) {
        final PlacedBlock part = targetPlant(player);
        final List<String> lines = GreenThumb.inspect(part, Instant.now(), true);
        for (final String line : lines) player.sendMessage(text(line, GREEN));
    }

    private boolean cheatGrowth(final Player player, final String[] args) {
        if (args.length > 2) return false;
        final int days = args.length >= 1 ? CommandArgCompleter.requireInt(args[0], i -> i > 0 && i <= 365) : 1;
        final List<PlacedBlock> roots;
        final BlockPlacements placements = blockRegistry().getPlacements();
        if (args.length == 2) {
            final int radius = CommandArgCompleter.requireInt(args[1], i -> i > 0 && i <= 64);
            roots = growthRoots(player.getLocation().getBlock(), radius, placements);
            if (roots.isEmpty()) throw new CommandWarn("No loaded plants within " + radius + " blocks");
            roots.removeIf(root -> GrowthLock.isLocked(root.block()));
            if (roots.isEmpty()) throw new CommandWarn("All plants in range are locked.");
        } else {
            final PlacedBlock part = targetPlant(player);
            final Block root = part.root();
            if (root == null) throw new CommandWarn("Plant root is unavailable");
            if (GrowthLock.isLocked(root)) throw new CommandWarn("Plant growth is locked.");
            requireEntitiesLoaded(root);
            roots = List.of(new PlacedBlock(root, part.type()));
        }
        if (roots.stream().noneMatch(root -> root.type().behavior() instanceof PlantSegments.Column
                                               || (root.type().behavior() instanceof CropBlock crop && !(crop.getRules() instanceof SeasonalCropRules)))
            && Farming.seasons().current(Instant.now()) == null) {
            throw new CommandWarn("Waiting for the authoritative farming season.");
        }
        player.sendMessage(text("Advancing " + roots.size() + " plant(s) by " + days + " growth day(s).", YELLOW));
        new BukkitRunnable() {
            private int day;
            private int cursor;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                final Instant now = Instant.now();
                final int end = Math.min(cursor + 64, roots.size());
                for (; cursor < end; cursor += 1) {
                    final PlacedBlock placement = roots.get(cursor);
                    final Block block = placement.block();
                    if (block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)
                        && block.getChunk().isEntitiesLoaded() && placements.isAt(block, placement.type())) {
                        ((GrowthTestable) placement.type().behavior()).cheatGrowth(placement, now);
                    }
                }
                if (cursor < roots.size()) return;
                cursor = 0;
                day += 1;
                if (day >= days) {
                    player.sendMessage(text("Growth test finished.", YELLOW));
                    cancel();
                }
            }
        }.runTaskTimer(plugin(), 1L, 2L);
        return true;
    }

    private static List<PlacedBlock> growthRoots(final Block center, final int radius, final BlockPlacements placements) {
        final World world = center.getWorld();
        final List<PlacedBlock> result = new ArrayList<>();
        for (int z = (center.getZ() - radius) >> 4; z <= (center.getZ() + radius) >> 4; z += 1) {
            for (int x = (center.getX() - radius) >> 4; x <= (center.getX() + radius) >> 4; x += 1) {
                if (!world.isChunkLoaded(x, z)) continue;
                placements.forEachPlacement(world.getChunkAt(x, z), placement -> {
                        final Block block = placement.block();
                        if (!(placement.type().behavior() instanceof GrowthTestable)) return;
                        final long dx = (long) block.getX() - center.getX();
                        final long dy = (long) block.getY() - center.getY();
                        final long dz = (long) block.getZ() - center.getZ();
                        if (dx * dx + dy * dy + dz * dz <= radius * radius && block.equals(placement.root())) {
                            result.add(placement);
                        }
                    });
            }
        }
        return result;
    }

    private static void requireEntitiesLoaded(final Block block) {
        if (!block.getChunk().isEntitiesLoaded()) {
            throw new CommandWarn("Chunk entities are still loading at " + Vec3i.of(block));
        }
    }

    private void cheatWater(final Player player) {
        final Block block = player.getTargetBlockExact((int) player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE).getValue());
        if (block == null) {
            throw new CommandWarn("No target block");
        }
        final PlacedBlock placement = blockRegistry().getPlacements().findAt(block);
        if (placement == null) {
            throw new CommandWarn("No block entry at " + Vec3i.of(block));
        }
        if (!(placement.type().behavior() instanceof CropBlock crop) || !(crop.getRules() instanceof FarmlandRules rules)) {
            throw new CommandWarn("No farmland plant at " + Vec3i.of(block) + ": " + placement.type().id());
        }
        if (GrowthLock.isLocked(placement)) throw new CommandWarn("Plant growth is locked.");
        final var it = BlockMarker.getTag(block, false, tag -> {
                final Instant inst = Instant.now().minus(rules.watering().getDrinkInterval());
                FarmingKeys.LAST_DRINK.setInstant(tag, inst);
                player.sendMessage(textOfChildren(text("Last drink was set to ", YELLOW),
                                                  text("" + inst, WHITE),
                                                  text(": ", YELLOW),
                                                  text("" + Vec3i.of(block), WHITE)));
                return true;
            });
        if (it == null) {
            throw new CommandWarn("Block has no tag: " + Vec3i.of(block));
        }
    }
}
