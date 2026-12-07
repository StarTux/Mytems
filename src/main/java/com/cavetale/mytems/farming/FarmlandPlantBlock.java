package com.cavetale.mytems.farming;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.worldmarker.block.BlockMarker;
import java.time.Instant;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

/** A farmland root and the marked space reserved for its crop. */
public final class FarmlandPlantBlock extends AbstractPlantBlock implements BlockBehavior.RandomTicking, BlockBehavior.Rendered {
    public FarmlandPlantBlock(final FarmingPlantType type) {
        super(type);
    }

    boolean plant(final Block block) {
        final GrowthStage stage = type.getGrowthStages().getFirst();
        if (!block.getChunk().isEntitiesLoaded() || !stage.canPlace(block)) return false;
        blockRegistry().getPlacements().place(block, type.getBlockType());
        stage.placeParts(block);
        stage.ensureDisplay(block);
        return true;
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        final PersistentDataContainer tag = BlockMarker.getTag(block);
        if (tag == null || !(block.getBlockData() instanceof Farmland)) return;
        final GrowthStage stage = type.getGrowthStages().get(stageIndex(tag));
        if (stage.canPlace(block)) {
            stage.placeParts(block);
            stage.ensureDisplay(block);
        }
    }

    @Override
    public void randomTick(final PlacedBlock placement, final Instant now) {
        final Block block = placement.block();
        if (!block.equals(placement.root()) || !block.getChunk().isEntitiesLoaded()) return;
        final PersistentDataContainer tag = BlockMarker.getTag(block);
        if (tag == null) return;
        final int index = stageIndex(tag);
        if (!(block.getBlockData() instanceof Farmland farmland) || !type.getGrowthStages().get(index).canPlace(block)) {
            removePlant(block, index);
            return;
        }
        new FarmlandTick(this, block, farmland, now, index).run();
    }

    private int stageIndex(final PersistentDataContainer tag) {
        return Math.clamp(FarmingKeys.GROWTH_STAGE.getInt(tag, 0), 0, type.getGrowthStages().size() - 1);
    }

    int stageForAge(final int age) {
        return age * (type.getGrowthStages().size() - 1) / type.getGrowthTime();
    }

    boolean isRipe(final PersistentDataContainer tag) {
        return FarmingKeys.AGE.getInt(tag, 0) >= type.getGrowthTime();
    }

    void replaceStage(final Block block, final int oldIndex, final int newIndex) {
        if (oldIndex == newIndex) return;
        type.getGrowthStages().get(oldIndex).remove(block);
        final GrowthStage newStage = type.getGrowthStages().get(newIndex);
        newStage.placeParts(block);
        newStage.ensureDisplay(block);
    }

    private void removePlant(final Block block, final int index) {
        type.getGrowthStages().get(index).remove(block);
        blockRegistry().getPlacements().remove(block, type.getBlockType());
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
        final PersistentDataContainer tag = BlockMarker.getTag(block);
        if (tag == null) return;
        removePlant(block, stageIndex(tag));
        if (block.getType() == Material.FARMLAND && event.isDropItems()
            && event.getPlayer().getGameMode() != GameMode.CREATIVE && canHarvest(tag, Instant.now())) {
            dropCrop(block);
        }
    }

    @Override
    public void onPlayerInteract(final PlayerInteractEvent event, final PlacedBlock placement) {
        if (event.getHand() != EquipmentSlot.HAND || event.useInteractedBlock() == Event.Result.DENY) return;
        if (type.doesRegrow()) {
            if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.hasItem()) return;
        } else if (event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        final Block block = placement.root();
        if (block == null || !block.getChunk().isEntitiesLoaded() || block.getType() != Material.FARMLAND) return;
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), block)) return;
        final PersistentDataContainer tag = BlockMarker.getTag(block);
        final Instant now = Instant.now();
        if (tag == null || !canHarvest(tag, now)) return;
        final int oldIndex = stageIndex(tag);
        if (type.doesRegrow()) {
            final int newAge = type.getGrowthTime() - type.getRegrowthTime();
            final int newIndex = stageForAge(newAge);
            if (!type.getGrowthStages().get(newIndex).canPlace(block)) return;
            BlockMarker.getTag(block, false, writable -> {
                    FarmingKeys.RIPE.setBoolean(writable, false);
                    FarmingKeys.AGE.setInt(writable, newAge);
                    FarmingKeys.GROWTH_STAGE.setInt(writable, newIndex);
                    FarmingKeys.GROWTH_START.remove(writable);
                    return true;
                });
            replaceStage(block, oldIndex, newIndex);
        } else {
            removePlant(block, oldIndex);
        }
        event.setCancelled(true);
        dropCrop(block);
    }

    private boolean canHarvest(final PersistentDataContainer tag, final Instant now) {
        return isRipe(tag) && type.getSeasons().contains(Season.getCurrentSeason(now))
            && (type.isPerennial() || !skippedOffSeason(tag, now));
    }

    boolean skippedOffSeason(final PersistentDataContainer tag, final Instant now) {
        return FarmingKeys.NEXT_SEASON_CHECK.has(tag)
            && !Season.stayedInSeason(FarmingKeys.NEXT_SEASON_CHECK.getInstant(tag), now, type.getSeasons());
    }

    private void dropCrop(final Block block) {
        final Location location = block.getLocation().add(0.5, 1.0, 0.5);
        block.getWorld().dropItem(location, type.getCropItem().createItemStack(type.rollRandomYield()));
        block.getWorld().playSound(location, Sound.BLOCK_ROOTED_DIRT_BREAK, SoundCategory.MASTER, 2f, 0.8f);
        block.getWorld().playSound(location, Sound.ENTITY_SNIFFER_DROP_SEED, SoundCategory.MASTER, 0.5f, 0.5f);
        block.getWorld().spawnParticle(Particle.BLOCK, location, 16, 0.125, 0.125, 0.125, 0.0, Material.FARMLAND.createBlockData());
    }
}
