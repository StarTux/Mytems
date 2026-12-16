package com.cavetale.mytems;

import com.cavetale.core.command.CommandArgCompleter;
import com.cavetale.core.command.CommandNode;
import com.cavetale.core.command.CommandWarn;
import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthLock;
import com.cavetale.mytems.farming.PlantBehavior;
import com.cavetale.mytems.farming.crop.CropBlock;
import com.cavetale.mytems.farming.crop.CropProgress;
import com.cavetale.mytems.farming.crop.PlantWater;
import com.cavetale.mytems.farming.crop.SeasonalCropRules;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import com.cavetale.mytems.farming.season.SeasonCalendar;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.segment.PlantSegments;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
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
        farmingNode.addChild("calendar").arguments("[next]")
            .completers(CommandArgCompleter.list("next"))
            .description("Show the planned farming year for this month or next month")
            .senderCaller(this::calendar);
        final List<String> windows = new ArrayList<>();
        for (final SeasonWindow window : SeasonWindow.values()) windows.add(window.name().toLowerCase(Locale.ROOT));
        windows.add("auto");
        farmingNode.addChild("setseason").arguments("<window|auto>")
            .completers(CommandArgCompleter.list(windows))
            .description("Override the season until the next window or resume the calendar")
            .senderCaller(this::setSeason);
    }

    private void getSeason(final CommandSender sender) {
        final Instant now = Instant.now();
        final SeasonCycle.Window current = Farming.seasons().current(now);
        if (current == null) throw new CommandWarn("Waiting for the authoritative farming season.");
        final SeasonWindow scheduled = Farming.seasons().scheduledSeason();
        final Duration remaining = Duration.between(now, current.endsAt());
        final String timeLeft = remaining.toMinutes() == 0
            ? "less than a minute"
            : remaining.toDays() + "d " + remaining.toHoursPart() + "h " + remaining.toMinutesPart() + "m";
        sender.sendMessage(textOfChildren(
                               text(current.season().getDisplayName(), GREEN),
                               text(" · " + timeLeft + " remaining", YELLOW),
                               text(" · " + scheduled.next().getDisplayName() + " next", GRAY)));
        if (current.season() != scheduled) {
            sender.sendMessage(text("Test override · Scheduled " + scheduled.getDisplayName() + " · /mytems farming setseason auto", GOLD));
        }
    }

    private boolean calendar(final CommandSender sender, final String[] args) {
        if (args.length > 1 || (args.length == 1 && !args[0].equalsIgnoreCase("next"))) return false;
        final SeasonCycle cycle = Farming.seasons();
        if (cycle.current(Instant.now()) == null) throw new CommandWarn("Waiting for the authoritative farming season.");
        final SeasonCalendar calendar = cycle.calendar(args.length == 1);
        sender.sendMessage(text("Farming calendar · " + calendar.month(), GREEN));
        for (final SeasonWindow window : SeasonWindow.values()) {
            final int first = calendar.start(window).getDayOfMonth();
            final int last = calendar.end(window).getDayOfMonth();
            sender.sendMessage(text(first + "–" + last + " · " + window.getDisplayName(),
                                    args.length == 0 && window == cycle.scheduledSeason() ? YELLOW : GRAY));
        }
        return true;
    }

    private boolean setSeason(final CommandSender sender, final String[] args) {
        if (args.length != 1) return false;
        final SeasonWindow window = args[0].equalsIgnoreCase("auto") ? null : CommandArgCompleter.requireEnum(SeasonWindow.class, args[0]);
        final Instant now = Instant.now();
        try {
            Farming.setSeason(window, now);
        } catch (IllegalStateException error) {
            throw new CommandWarn(error.getMessage());
        }
        getSeason(sender);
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
        if (part == null || !(part.type().behavior() instanceof PlantBehavior)) throw new CommandWarn("No plant here.");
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
        final PlantDebug debug = ((PlantBehavior) part.type().behavior()).debug(part, Instant.now());
        final Block root = part.root();
        if (root != null && GrowthLock.isLocked(root)) debug.note("Growth locked. Breaking this plant drops nothing.");
        for (final Component line : debug.lines()) player.sendMessage(line);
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
            roots = List.of(placements.findAt(root));
        }
        if (roots.stream().allMatch(root -> ((PlantBehavior) root.type().behavior()).needsSeason())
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
                        && block.getChunk().isEntitiesLoaded() && placements.findAt(block) == placement) {
                        ((PlantBehavior) placement.type().behavior()).cheatGrowth(placement, now);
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
                        if (!(placement.type().behavior() instanceof PlantBehavior)) return;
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
        if (!(placement.type().behavior() instanceof CropBlock crop) || !(crop.getRules() instanceof SeasonalCropRules rules)) {
            throw new CommandWarn("No seasonal crop at " + Vec3i.of(block) + ": " + placement.type().id());
        }
        if (GrowthLock.isLocked(placement)) throw new CommandWarn("Plant growth is locked.");
        final PlacedBlock root = PlacedBlock.at(placement.root());
        if (root == null) throw new CommandWarn("No crop root.");
        final Instant now = Instant.now();
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) throw new CommandWarn("Waiting for the farming season.");
        final CropProgress progress = new CropProgress(rules, root.getTag());
        final int days = progress.wateringDays(progress.phase(Climate.of(root.block()), season.season()));
        if (days == 0) throw new CommandWarn("This plant needs no water right now.");
        root.editTag(tag -> {
                final Instant inst = now.minus(PlantWater.drinkInterval(days));
                FarmingKeys.LAST_DRINK.setInstant(tag, inst);
                player.sendMessage(textOfChildren(text("Last drink was set to ", YELLOW),
                                                  text("" + inst, WHITE),
                                                  text(": ", YELLOW),
                                                  text("" + Vec3i.of(block), WHITE)));
                return true;
            });
    }
}
