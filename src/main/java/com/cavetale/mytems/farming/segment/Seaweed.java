package com.cavetale.mytems.farming.segment;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthClock;
import com.cavetale.mytems.farming.GrowthLock;
import com.cavetale.mytems.farming.PlantBehavior;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import com.cavetale.mytems.farming.inspection.PlantOverview;
import com.cavetale.mytems.farming.season.SeasonCycle;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.plugin.Plugin;
import static com.cavetale.mytems.farming.inspection.PlantDebug.field;

public final class Seaweed implements PlantBehavior, PlantSegments.Grower {
    private static final int MIN_SKYLIGHT = 5;
    private final BlockPlacements placements;
    private final PlantVariety variety;
    private final SeaweedRules rules;
    private final BlockType type;

    public Seaweed(final Plugin owner, final BlockRegistry registry, final PlantVariety variety, final SeaweedRules rules) {
        this.placements = registry.getPlacements();
        this.variety = variety;
        this.rules = rules;
        this.type = registry.register(owner, variety.getHarvestItem().getId(), this, BlockType.EditPolicy.PROTECT_EXCEPT_BREAK);
    }

    private static boolean substrate(final Block block) {
        return switch (block.getType()) {
        case SAND, RED_SAND, GRAVEL, CLAY -> true;
        default -> false;
        };
    }

    private static boolean source(final Block block) {
        return block.getType() == Material.WATER && block.getBlockData() instanceof Levelled water && water.getLevel() == 0;
    }

    @Override
    public boolean needsSeason() {
        return true;
    }

    @Override
    public String plant(final Player player, final Block soil, final Instant now) {
        if (!substrate(soil)) return "Plant on sand, gravel or clay.";
        if (soil.getWorld().getEnvironment() != World.Environment.NORMAL) return "Plant seaweed in the Overworld.";
        final String problem = rules.growingSeason().plantingProblem(soil, now);
        if (problem != null) return problem;
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (!soil.getChunk().isEntitiesLoaded() || placements.isMarked(soil)) return "This plot is unavailable.";
        final Block first = soil.getRelative(0, 1, 0);
        if (!source(first) || placements.isMarked(first)) return "Leave a free water source above the seabed.";
        // Remember the accessible part of the column for later growth while the planter is offline.
        int limit = 0;
        for (int level = 1; level <= rules.height() && soil.getY() + level < soil.getWorld().getMaxHeight(); level += 1) {
            if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, soil.getRelative(0, level, 0))) break;
            limit = level;
        }
        if (limit < 2) return "Seaweed needs room to grow outside protected areas.";
        placements.place(soil, type);
        final int allowed = limit;
        placements.editTag(soil, tag -> {
                FarmingKeys.SEAWEED_LIMIT.setInt(tag, allowed);
                FarmingKeys.GROWTH_START.setInstant(tag, now);
                FarmingKeys.GROWTH_STAGE.setInt(tag, 1);
                FarmingKeys.LAST_SEASON_CHECK.setInstant(tag, season.startsAt());
                return true;
            });
        placements.place(first, soil, type);
        render(soil, 1, 1);
        return null;
    }

    private boolean owns(final Block soil, final Block block) {
        return placements.isAt(block, type) && soil.equals(placements.findAt(block).root());
    }

    private int height(final Block soil) {
        int size = 0;
        while (size < rules.height() && soil.getY() + size + 1 < soil.getWorld().getMaxHeight()) {
            final Block block = soil.getRelative(0, size + 1, 0);
            if (!source(block) || !owns(soil, block)) break;
            size += 1;
        }
        return size;
    }

    @RequiredArgsConstructor
    private enum Stall {
        FINISHED("Finished producing for this growing season"),
        FULL("Fully grown"),
        PROTECTED("Protected area above"),
        WATER("Needs a free water source above"),
        LIGHT("Needs more daylight");

        private final String description;
    }

    private Stall stalled(final Block soil, final int size, final SeaweedProgress progress) {
        if (progress.produced() >= rules.maxSegments()) return Stall.FINISHED;
        if (size >= rules.height()) return Stall.FULL;
        if (size >= FarmingKeys.SEAWEED_LIMIT.getInt(progress.tag(), 0)) return Stall.PROTECTED;
        final Block next = soil.getRelative(0, size + 1, 0);
        if (!source(next) || placements.isMarked(next)) return Stall.WATER;
        if (soil.getRelative(0, size, 0).getLightFromSky() < MIN_SKYLIGHT) return Stall.LIGHT;
        return null;
    }

    @Override
    public Duration tick(final PlacedBlock placement, final Instant now) {
        final PersistentDataContainer tag = placement.getTag();
        final Instant before = FarmingKeys.GROWTH_START.getInstant(tag);
        advance(placement, now, false);
        return GrowthClock.cooldown(tag, before, now, Duration.ofMinutes(1));
    }

    @Override
    public void cheatGrowth(final PlacedBlock placement, final Instant now) {
        advance(placement, now, true);
    }

    private void advance(final PlacedBlock placement, final Instant now, final boolean forced) {
        final Block soil = placement.block();
        if (!soil.equals(placement.root()) || !soil.getChunk().isEntitiesLoaded()) return;
        final int size = substrate(soil) ? height(soil) : 0;
        if (size == 0) {
            trim(soil, 0, now);
            return;
        }
        final PersistentDataContainer tag = placement.getTag();
        if (size < FarmingKeys.GROWTH_STAGE.getInt(tag, 1)) {
            trim(soil, size, now);
            return;
        }
        if (FarmingKeys.LOCKED.getBoolean(tag)) return;
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) return;
        final Climate climate = Climate.of(soil);
        final SeaweedProgress progress = new SeaweedProgress(rules, tag);
        final boolean growing = rules.growingSeason().allows(climate, season.season());
        final boolean changed = FarmingKeys.LAST_SEASON_CHECK.getLong(tag, -1) != season.startsAt().toEpochMilli();
        if (!growing || (changed && progress.skippedOffSeason(Farming.seasons(), climate, now))) {
            if (size > 1) trim(soil, 1, now);
            if (FarmingKeys.LAST_SEASON_CHECK.has(tag)) {
                progress.resetSeason();
                placement.save();
            }
            return;
        }
        if (changed) {
            FarmingKeys.LAST_SEASON_CHECK.setInstant(tag, season.startsAt());
            placement.save();
        }
        if (stalled(soil, size, progress) != null) {
            if (FarmingKeys.GROWTH_START.has(tag)) {
                FarmingKeys.GROWTH_START.remove(tag);
                placement.save();
            }
            return;
        }
        if (!forced && !FarmingKeys.GROWTH_START.has(tag)) {
            FarmingKeys.GROWTH_START.setInstant(tag, now);
            placement.save();
            return;
        }
        if (!forced && !GrowthClock.due(tag, now)) return;
        if (progress.advanceDay()) {
            placements.place(soil.getRelative(0, size + 1, 0), soil, type);
            render(soil, size, size + 1);
            render(soil, size + 1, size + 1);
            FarmingKeys.GROWTH_STAGE.setInt(tag, size + 1);
        }
        FarmingKeys.GROWTH_START.setInstant(tag, forced ? now : GrowthClock.advance(tag, now));
        placement.save();
    }

    private void render(final Block soil, final int level, final int size) {
        final Block block = soil.getRelative(0, level, 0);
        PlantSegments.render(placements.findAt(block), rules.model(level, size));
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block soil = placement.root();
        if (soil == null || soil.equals(placement.block())) return;
        final int size = height(soil);
        final int level = placement.block().getY() - soil.getY();
        if (level > 0 && level <= size) render(soil, level, size);
    }

    private void trim(final Block soil, final int keep, final Instant now) {
        for (int level = rules.height(); level > keep; level -= 1) {
            if (soil.getY() + level >= soil.getWorld().getMaxHeight()) continue;
            final Block block = soil.getRelative(0, level, 0);
            if (!owns(soil, block)) continue;
            PlantSegments.render(placements.findAt(block), null);
            placements.remove(block, type);
        }
        if (keep == 0) {
            placements.remove(soil, type);
        } else {
            render(soil, keep, keep);
            placements.editTag(soil, tag -> {
                    new SeaweedProgress(rules, tag).trimmed(keep, now);
                    return true;
                });
        }
    }

    @Override
    public void useSegment(final Player player, final PlacedBlock part, final boolean attack) {
        if (!attack) return;
        final Block soil = part.root();
        if (soil == null || !soil.getChunk().isEntitiesLoaded() || !substrate(soil)) return;
        final int size = height(soil);
        final boolean locked = GrowthLock.isLocked(soil);
        final int keep = Math.max(locked ? 0 : 1, part.block().getY() - soil.getY() - 1);
        if (keep >= size || !PlayerBlockAbilityQuery.Action.BUILD.query(player, soil)) return;
        for (int level = keep + 1; level <= size; level += 1) {
            if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, soil.getRelative(0, level, 0))) return;
        }
        final Instant now = Instant.now();
        if (!locked) {
            final SeasonCycle.Window season = Farming.seasons().current(now);
            final Climate climate = Climate.of(soil);
            final SeaweedProgress progress = new SeaweedProgress(rules, placements.getTag(soil));
            if (season == null || !rules.growingSeason().allows(climate, season.season())
                || progress.skippedOffSeason(Farming.seasons(), climate, now)) return;
        }
        trim(soil, keep, now);
        if (!locked && player.getGameMode() != GameMode.CREATIVE) {
            soil.getWorld().dropItem(soil.getLocation().add(0.5, keep + 1.5, 0.5), variety.getHarvestItem().createItemStack(size - keep));
        }
        soil.getWorld().playSound(part.block().getLocation(), Sound.BLOCK_WET_GRASS_BREAK, SoundCategory.MASTER, 1f, 1f);
    }

    @Override
    public void onBlockBreak(final BlockBreakEvent event, final PlacedBlock placement) {
        if (!placement.block().equals(placement.root()) || !placement.block().getChunk().isEntitiesLoaded()
            || !PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), placement.block())) event.setCancelled(true);
    }

    @Override
    public void onBlockBreakAllowed(final BlockBreakEvent event, final PlacedBlock placement) {
        GrowthLock.suppressDrops(event, placement);
        trim(placement.block(), 0, Instant.now());
    }

    @Override
    public PlantOverview overview(final PlacedBlock part, final Instant now) {
        final PlantOverview overview = new PlantOverview(variety);
        final Block soil = part.root();
        if (soil == null || !substrate(soil)) return overview.problem("The seabed is out of reach");
        final int size = height(soil);
        if (size == 0) return overview.problem("Needs source water");
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) return overview.idle("Waiting for the season");
        final Climate climate = Climate.of(soil);
        if (!rules.growingSeason().allows(climate, season.season())) {
            return overview.resting(rules.growingSeason().next(climate, season.season()));
        }
        final SeaweedProgress progress = new SeaweedProgress(rules, placements.getTag(soil));
        if (progress.skippedOffSeason(Farming.seasons(), climate, now)) return overview.idle("Adjusting to the season");
        final boolean harvestable = size > 1;
        final Stall stall = stalled(soil, size, progress);
        if (stall == null) return harvestable ? overview.note("Tall enough to cut") : overview;
        return switch (stall) {
        case FINISHED -> harvestable ? overview.ready().note("Done growing for this season") : overview.idle("Done growing for this season");
        case FULL, PROTECTED -> harvestable ? overview.ready() : overview.problem(stall.description);
        case WATER, LIGHT -> overview.problem(stall.description);
        };
    }

    @Override
    public PlantDebug debug(final PlacedBlock part, final Instant now) {
        final PlantDebug debug = new PlantDebug(variety.getDisplayName());
        final Block soil = part.root();
        if (soil == null || !substrate(soil)) return debug.note("The seabed is unavailable.");
        final int size = height(soil);
        if (size == 0) return debug.note("The base needs source water.");
        final SeaweedProgress progress = new SeaweedProgress(rules, placements.getTag(soil));
        debug.row(field("Height", size + "/" + rules.height()), field("Planting limit", FarmingKeys.SEAWEED_LIMIT.getInt(progress.tag(), 0)),
                  field("Harvestable", size - 1));
        debug.row(field("Days toward next segment", FarmingKeys.AGE.getInt(progress.tag(), 0) + "/" + progress.daysNeeded()),
                  field("Produced this season", progress.produced() + "/" + rules.maxSegments()));
        debug.row(field("Skylight", soil.getRelative(0, size, 0).getLightFromSky()), field("Minimum", MIN_SKYLIGHT));
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) return debug.note("Waiting for the authoritative farming season.");
        final Climate climate = Climate.of(soil);
        debug.row(field("Climate", climate.getDisplayName()), field("Season", season.season().getDisplayName()));
        debug.row(field("Local growing season", rules.growingSeason().describe(climate)));
        if (!rules.growingSeason().allows(climate, season.season())) return debug.note("Dormant");
        if (progress.skippedOffSeason(Farming.seasons(), climate, now)) return debug.note("Waiting for the next seasonal update.");
        final Stall stall = stalled(soil, size, progress);
        return stall == null ? debug : debug.note(stall.description);
    }
}
