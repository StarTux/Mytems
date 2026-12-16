package com.cavetale.mytems.farming.crop;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.Farming;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.GrowthClock;
import com.cavetale.mytems.farming.GrowthLock;
import com.cavetale.mytems.farming.PlantBehavior;
import com.cavetale.mytems.farming.PlantModel;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.inspection.PlantDebug;
import com.cavetale.mytems.farming.inspection.PlantOverview;
import com.cavetale.mytems.farming.season.SeasonCycle;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;
import lombok.Getter;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.plugin.Plugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

/** A soil block and the marked space reserved for its crop. */
@Getter
public final class CropBlock implements PlantBehavior, BlockBehavior.Rendered {
    private final PlantVariety variety;
    private final CropRules rules;
    private final List<CropStage> stages;
    private final BlockType blockType;

    public CropBlock(final Plugin owner, final BlockRegistry registry, final PlantVariety variety, final CropRules rules) {
        this.variety = variety;
        this.rules = rules;
        final List<PlantModel> models = variety.getCropModels();
        this.stages = IntStream.range(0, models.size())
            .mapToObj(index -> new CropStage(models.get(index), variety.getHarvestItem(), rules.emittedLight(index)))
            .toList();
        blockType = registry.register(owner, variety.getHarvestItem().getId(), this, BlockType.EditPolicy.PROTECT_EXCEPT_BREAK);
    }

    @Override
    public boolean needsSeason() {
        return rules instanceof SeasonalCropRules;
    }

    @Override
    public PlantOverview overview(final PlacedBlock part, final Instant now) {
        return CropInspection.overview(this, part.root(), now);
    }

    @Override
    public PlantDebug debug(final PlacedBlock part, final Instant now) {
        return CropInspection.debug(this, part.root(), now);
    }

    @Override
    public String plant(final Player player, final Block block, final Instant now) {
        if (!rules.accepts(block.getType())) return "Unsuitable soil.";
        final String problem = rules.plantingProblem(block, now);
        if (problem != null) return problem;
        final CropStage stage = stages.getFirst();
        if (!block.getChunk().isEntitiesLoaded() || !stage.canPlace(block)) return "Leave space above the soil.";
        final int height = stages.stream().mapToInt(s -> s.model().getShape().getHeight()).max().orElseThrow();
        for (int dy = 1; dy <= height; dy += 1) {
            if (block.getY() + dy >= block.getWorld().getMaxHeight()
                || !PlayerBlockAbilityQuery.Action.BUILD.query(player, block.getRelative(0, dy, 0))) {
                return "This crop needs room to grow outside protected areas.";
            }
        }
        blockRegistry().getPlacements().place(block, blockType);
        stage.placeParts(block, blockType);
        stage.ensureDisplay(block);
        return null;
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        final PersistentDataContainer tag = placement.getTag();
        if (tag == null || !rules.accepts(block.getType())) return;
        if (updateFlower(block, tag)) return;
        final CropStage stage = stages.get(stageIndex(tag));
        if (stage.canPlace(block)) {
            stage.placeParts(block, blockType);
            stage.ensureDisplay(block);
        }
    }

    @Override
    public Duration tick(final PlacedBlock placement, final Instant now) {
        final Block block = placement.block();
        if (!block.equals(placement.root()) || !block.getChunk().isEntitiesLoaded()) return Duration.ZERO;
        final PersistentDataContainer tag = placement.getTag();
        if (tag == null) return Duration.ZERO;
        final Instant before = FarmingKeys.GROWTH_START.getInstant(tag);
        final int index = stageIndex(tag);
        if (!rules.accepts(block.getType()) || !stages.get(index).canPlace(block)) {
            removePlant(block, index);
            return Duration.ZERO;
        }
        if (!FarmingKeys.LOCKED.getBoolean(tag)) {
            if (expired(tag, block, now)) {
                removePlant(block, index);
            } else {
                new CropTick(this, placement, now, index).run();
            }
        }
        return rules instanceof DragonbloomRules ? Duration.ZERO : GrowthClock.cooldown(tag, before, now, Duration.ofMinutes(1));
    }

    @Override
    public void cheatGrowth(final PlacedBlock placement, final Instant now) {
        if (GrowthLock.isLocked(placement)) return;
        if (rules instanceof SeasonalCropRules && Farming.seasons().current(now) == null) return;
        placement.editTag(tag -> {
                FarmingKeys.GROWTH_START.setInstant(tag, now.minus(CropTick.GROWTH_DAY));
                return true;
            });
        tick(placement, now);
    }

    int stageIndex(final PersistentDataContainer tag) {
        return Math.clamp(FarmingKeys.GROWTH_STAGE.getInt(tag, 0), 0, stages.size() - 1);
    }

    public int stageForAge(final Block block, final int age) {
        if (rules instanceof DragonbloomRules && age >= rules.growthDays()) {
            return flowerStage(DragonbloomRules.blooms(block.getWorld()));
        }
        return age * (stages.size() - 1) / rules.growthDays();
    }

    private int flowerStage(final boolean open) {
        return stages.size() - (open ? 1 : 2);
    }

    /** Reconcile the display independently of the growth timer. */
    public boolean updateFlower(final Block block, final PersistentDataContainer tag) {
        if (!(rules instanceof DragonbloomRules)) return false;
        if (tag == null || !isRipe(tag) || FarmingKeys.LOCKED.getBoolean(tag) || !rules.accepts(block.getType())) {
            return false;
        }
        final boolean open = DragonbloomRules.blooms(block.getWorld());
        final int index = stageIndex(tag);
        final int next = flowerStage(open);
        if (index == next || !stages.get(next).canPlace(block)) return false;
        blockRegistry().getPlacements().editTag(block, writable -> {
                FarmingKeys.GROWTH_STAGE.setInt(writable, next);
                return true;
            });
        replaceStage(block, index, next);
        return true;
    }

    boolean isRipe(final PersistentDataContainer tag) {
        return new CropProgress(rules, tag).ripe();
    }

    void replaceStage(final Block block, final int oldIndex, final int newIndex) {
        if (oldIndex == newIndex) return;
        stages.get(oldIndex).remove(block, blockType);
        final CropStage newStage = stages.get(newIndex);
        newStage.placeParts(block, blockType);
        newStage.ensureDisplay(block);
    }

    private void removePlant(final Block block, final int index) {
        stages.get(index).remove(block, blockType);
        blockRegistry().getPlacements().remove(block, blockType);
    }

    @Override
    public void onBlockBreak(final BlockBreakEvent event, final PlacedBlock placement) {
        final Block block = placement.block();
        if (!block.equals(placement.root()) || !block.getChunk().isEntitiesLoaded()
            || !PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), block)) {
            event.setCancelled(true);
        }
    }

    @Override
    public void onBlockBreakAllowed(final BlockBreakEvent event, final PlacedBlock placement) {
        final Block block = placement.block();
        final PersistentDataContainer tag = placement.getTag();
        if (tag == null) return;
        GrowthLock.suppressDrops(event, placement);
        removePlant(block, stageIndex(tag));
        if (rules.accepts(block.getType()) && event.isDropItems()
            && event.getPlayer().getGameMode() != GameMode.CREATIVE && canHarvest(tag, block, Instant.now())) {
            dropCrop(block);
        }
    }

    @Override
    public void onPlayerInteract(final PlayerInteractEvent event, final PlacedBlock placement) {
        if (event.getHand() != EquipmentSlot.HAND || event.useInteractedBlock() == Event.Result.DENY) return;
        if (!rules.doesRegrow() && event.getAction() == Action.LEFT_CLICK_BLOCK) interact(event, placement);
    }

    @Override
    public void onUnhandledRightClick(final PlayerInteractEvent event, final PlacedBlock placement) {
        if (event.getHand() == EquipmentSlot.HAND && rules.doesRegrow()) interact(event, placement);
    }

    @Override
    public boolean onWater(final PlacedBlock placement) {
        return PlantWater.waterCrop(placement, rules);
    }

    private void interact(final PlayerInteractEvent event, final PlacedBlock placement) {
        final Block block = placement.root();
        if (block == null || !block.getChunk().isEntitiesLoaded() || !rules.accepts(block.getType())) return;
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), block)) return;
        final PlacedBlock root = PlacedBlock.at(block);
        if (root == null || root.type() != blockType) return;
        final PersistentDataContainer tag = root.getTag();
        if (!isRipe(tag) && !FarmingKeys.LOCKED.getBoolean(tag)) {
            variety.getFruiting().feed(event, root);
            return;
        }
        if (!canHarvest(tag, block, Instant.now())) return;
        final int oldIndex = stageIndex(tag);
        final CropProgress progress = new CropProgress(rules, tag);
        if (progress.survivesHarvest()) {
            final int newIndex = stageForAge(block, progress.age());
            if (!stages.get(newIndex).canPlace(block)) return;
            blockRegistry().getPlacements().editTag(block, writable -> {
                    new CropProgress(rules, writable).harvest();
                    FarmingKeys.GROWTH_STAGE.setInt(writable, newIndex);
                    return true;
                });
            replaceStage(block, oldIndex, newIndex);
        } else {
            removePlant(block, oldIndex);
        }
        event.setCancelled(true);
        dropCrop(block);
    }

    boolean expired(final PersistentDataContainer tag, final Block block, final Instant now) {
        if (!(rules instanceof SeasonalCropRules seasonal) || !seasonal.lifetime().limitedPerennial()) return false;
        if (seasonal.lifetime().canSurviveDormancy(FarmingKeys.DORMANCIES.getInt(tag, 0))) return false;
        final SeasonCycle.Window season = Farming.seasons().current(now);
        if (season == null) return false;
        final Climate climate = Climate.of(block);
        return !seasonal.canGrow(climate, season.season()) || skippedOffSeason(tag, climate, now);
    }

    boolean canHarvest(final PersistentDataContainer tag, final Block block, final Instant now) {
        if (FarmingKeys.LOCKED.getBoolean(tag) || !isRipe(tag) || expired(tag, block, now)) return false;
        if (rules instanceof DragonbloomRules) return DragonbloomRules.blooms(block.getWorld());
        if (!(rules instanceof SeasonalCropRules seasonal)) return true;
        final Climate climate = Climate.of(block);
        final SeasonCycle.Window season = Farming.seasons().current(now);
        return season != null && new CropProgress(rules, tag).phase(climate, season.season()) == CropPhase.RIPE
            && !skippedOffSeason(tag, climate, now) && !skippedProductionGap(tag, climate, now);
    }

    boolean skippedOffSeason(final PersistentDataContainer tag, final Climate climate, final Instant now) {
        return rules instanceof SeasonalCropRules seasonal && FarmingKeys.LAST_SEASON_CHECK.has(tag)
            && Farming.seasons().endedAfter(FarmingKeys.LAST_SEASON_CHECK.getInstant(tag), now,
                                           window -> !seasonal.canGrow(climate, window));
    }

    boolean skippedProductionGap(final PersistentDataContainer tag, final Climate climate, final Instant now) {
        return rules instanceof SeasonalCropRules field && field.production() != null
            && !field.production().season().equals(field.growingSeason()) && FarmingKeys.LAST_SEASON_CHECK.has(tag)
            && Farming.seasons().endedAfter(FarmingKeys.LAST_SEASON_CHECK.getInstant(tag), now,
                                           window -> !field.production().season().allows(climate, window));
    }

    private void dropCrop(final Block block) {
        final Location location = block.getLocation().add(0.5, 1.0, 0.5);
        block.getWorld().dropItem(location, variety.getHarvestItem().createItemStack(rules.yield().roll()));
        block.getWorld().playSound(location, Sound.BLOCK_ROOTED_DIRT_BREAK, SoundCategory.MASTER, 2f, 0.8f);
        block.getWorld().playSound(location, Sound.ENTITY_SNIFFER_DROP_SEED, SoundCategory.MASTER, 0.5f, 0.5f);
        block.getWorld().spawnParticle(Particle.BLOCK, location, 16, 0.125, 0.125, 0.125, 0.0, block.getBlockData());
    }
}
