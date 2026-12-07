package com.cavetale.mytems.farming;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.worldmarker.block.BlockMarker;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.util.Transformation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

/** A seed and sapling become an oak trunk with independently owned branches, leaves, and fruit. */
@RequiredArgsConstructor
public final class AppleTree implements GrowthTestable, BlockBehavior.RenderedParts {
    private static final int GERMINATION_DAY = 3;
    private static final int FIRST_LOG_DAY = 14;
    private static final int MINIMUM_SKY_LIGHT = 8;
    private static final NamespacedKey TREE = NamespacedKey.fromString("mytems:tree_id");
    private static final NamespacedKey NODE = NamespacedKey.fromString("mytems:tree_node");
    private static final NamespacedKey PRUNED = NamespacedKey.fromString("mytems:tree_pruned");
    private static final NamespacedKey FRUIT = NamespacedKey.fromString("mytems:tree_fruit");
    private static final NamespacedKey FRUIT_AGE = NamespacedKey.fromString("mytems:tree_fruit_age");
    private static final AppleTreePlan PLAN = AppleTreePlan.STANDARD;
    private static final List<AppleTreePlan.Node> NODES = PLAN.nodes();

    private final PlantVariety variety;
    private final FruitTreeRules rules;
    private BlockType blockType;

    void register(final BlockRegistry registry) {
        blockType = registry.register(variety.getHarvestItem().getId(), this, BlockType.EditPolicy.PROTECT_EXCEPT_BREAK);
    }

    Block plantingRoot(final Block soil) {
        if (!supportsTree(soil) || soil.getY() + 1 >= soil.getWorld().getMaxHeight()) return null;
        return soil.getRelative(BlockFace.UP);
    }

    String plant(final Player player, final Block root, final Instant now) {
        if (!root.getChunk().isEntitiesLoaded() || !isFree(root)) return "The seed needs an empty block above the soil.";
        if (root.getLightFromSky() < MINIMUM_SKY_LIGHT) return "Apple seeds need daylight.";
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, root.getRelative(BlockFace.DOWN))) return "You cannot plant here.";
        for (AppleTreePlan.Node node : NODES) {
            final Block block = node.block(root);
            if (block.getY() >= root.getWorld().getMaxHeight() || block.getY() < root.getWorld().getMinHeight()) {
                return "The tree needs more vertical room.";
            }
            if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) return "The tree would grow into a protected plot.";
        }
        placements().place(root, blockType);
        writeNode(root, UUID.randomUUID().toString(), NODES.getFirst());
        saveGrowth(root, 0, now, 0);
        reconcileDisplay(new PlacedBlock(root, blockType), variety.getPlantingItem().createItemStack(), true);
        return null;
    }

    private static boolean supportsTree(final Block soil) {
        return switch (soil.getType()) {
        case DIRT, GRASS_BLOCK, COARSE_DIRT, PODZOL, ROOTED_DIRT, MOSS_BLOCK -> true;
        default -> false;
        };
    }

    @Override
    public void randomTick(final PlacedBlock placement, final Instant now) {
        advance(placement, now, false);
    }

    @Override
    public void cheatGrowth(final PlacedBlock placement, final Instant now) {
        advance(placement, now, true);
    }

    private void advance(final PlacedBlock placement, final Instant now, final boolean forced) {
        final Block root = placement.block();
        if (!root.getChunk().isEntitiesLoaded()) return;
        final PersistentDataContainer tag = BlockMarker.getTag(root);
        if (!isNode(tag, 0)) return;
        final String tree = tag.get(TREE, PersistentDataType.STRING);
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        if (!hasRootBlock(root, age)) {
            removeSubtree(root, tree, 0, null);
            return;
        }
        if (!forced && now.isBefore(FarmingKeys.GROWTH_START.getInstant(tag).plus(FarmlandTick.GROWTH_DAY))) return;

        if (age < FIRST_LOG_DAY) {
            if (root.getLightFromSky() < MINIMUM_SKY_LIGHT) return;
            if (age + 1 == GERMINATION_DAY) {
                reconcileDisplay(placement, null, true);
                root.setType(Material.OAK_SAPLING, false);
            } else if (age + 1 == FIRST_LOG_DAY) {
                root.setType(Material.OAK_LOG, false);
            }
            saveGrowth(root, age + 1, now, 0);
            return;
        }

        final BitSet pruned = pruned(tag);
        final int maturity = Math.max(FIRST_LOG_DAY + 1, rules.tree().maturationDays());
        final int nextAge = Math.min(age + 1, maturity);
        final boolean woodReady = growWood(root, tree, pruned, age, nextAge, maturity);
        final boolean leafySeason = Season.getCurrentSeason(now) != Season.WINTER
            && !SeasonWindow.active(now).contains(SeasonWindow.LATE_FALL);
        final boolean canopyReady = maintainCanopy(root, tree, pruned, leafySeason);
        if (!woodReady || !canopyReady) return;

        int fruitAge = leafySeason ? tag.getOrDefault(FRUIT_AGE, PersistentDataType.INTEGER, 0) : 0;
        if (age >= maturity && leafySeason && rules.fruit().ripening().allows(Climate.of(root), now)) {
            fruitAge += 1;
            if (fruitAge >= rules.fruit().ripeningDays()) {
                growFruit(root, tree);
                fruitAge = 0;
            }
        }
        saveGrowth(root, nextAge, now, fruitAge);
    }

    private static boolean hasRootBlock(final Block root, final int age) {
        if (age >= FIRST_LOG_DAY) return root.getType() == Material.OAK_LOG;
        if (!supportsTree(root.getRelative(BlockFace.DOWN))) return false;
        return age < GERMINATION_DAY ? root.isEmpty() : root.getType() == Material.OAK_SAPLING;
    }

    private boolean growWood(final Block root, final String tree, final BitSet pruned,
                             final int oldAge, final int newAge, final int maturity) {
        final int logCount = PLAN.logCount() - 1;
        final int days = maturity - FIRST_LOG_DAY;
        final int first = 1 + (oldAge - FIRST_LOG_DAY) * logCount / days;
        final int end = 1 + (newAge - FIRST_LOG_DAY) * logCount / days;
        for (int i = first; i < end; i += 1) {
            if (!pruned.get(i) && !addPart(root, tree, NODES.get(i))) return false;
        }
        return true;
    }

    private boolean maintainCanopy(final Block root, final String tree, final BitSet pruned, final boolean leafySeason) {
        if (!leafySeason) {
            for (int i = NODES.size() - 1; i >= PLAN.logCount(); i -= 1) {
                final AppleTreePlan.Node node = NODES.get(i);
                final Block block = node.block(root);
                if (isLoaded(block)) removePart(block, tree, node, null);
            }
            return true;
        }
        final BitSet present = new BitSet(NODES.size());
        for (int i = 0; i < NODES.size(); i += 1) {
            if (pruned.get(i)) continue;
            final AppleTreePlan.Node node = NODES.get(i);
            if (node.isLeaf()) {
                if (!present.get(node.parent())) continue;
                if (!addPart(root, tree, node)) return false;
            } else {
                final Block block = node.block(root);
                if (!isLoaded(block) || !matches(block, tree, node) || block.getType() != Material.OAK_LOG) continue;
            }
            present.set(i);
        }
        return true;
    }

    private boolean addPart(final Block root, final String tree, final AppleTreePlan.Node node) {
        final Block block = node.block(root);
        final Block parent = NODES.get(node.parent()).block(root);
        if (!isLoaded(block) || !isLoaded(parent)) return false;
        final boolean owned = matches(block, tree, node);
        final Material material = node.isLeaf() ? Material.OAK_LEAVES : Material.OAK_LOG;
        if (owned && block.getType() == material) return true;
        if (!block.isEmpty() || (!owned && placements().isMarked(block))) return false;
        if (!matches(parent, tree, NODES.get(node.parent())) || placements().findAt(parent).root() == null) return false;
        if (!owned) {
            placements().placeWithParent(block, parent, blockType);
            writeNode(block, tree, node);
        }
        if (node.isLeaf()) {
            final Leaves data = (Leaves) material.createBlockData();
            data.setPersistent(true);
            block.setBlockData(data, false);
        } else {
            final Orientable data = (Orientable) material.createBlockData();
            data.setAxis(node.axis());
            block.setBlockData(data, false);
        }
        return true;
    }

    private void growFruit(final Block root, final String tree) {
        final List<Block> emptySites = new ArrayList<>();
        for (AppleTreePlan.Node node : NODES) {
            if (node.part() != AppleTreePlan.Part.FRUIT_LEAF) continue;
            final Block block = node.block(root);
            if (!isLoaded(block) || !block.getChunk().isEntitiesLoaded() || block.getType() != Material.OAK_LEAVES) continue;
            final PersistentDataContainer tag = BlockMarker.getTag(block);
            if (belongsTo(tag, tree, node.index()) && tag.getOrDefault(FRUIT, PersistentDataType.INTEGER, 0) == 0) {
                emptySites.add(block);
            }
        }
        if (emptySites.isEmpty()) return;
        final int total = rules.fruit().yield().roll();
        final int count = Math.min(total, emptySites.size());
        for (int i = 0; i < count; i += 1) {
            final Block site = emptySites.get(i);
            final int amount = total / count + (i < total % count ? 1 : 0);
            BlockMarker.getTag(site, false, tag -> {
                    tag.set(FRUIT, PersistentDataType.INTEGER, amount);
                    return true;
                });
            reconcileDisplay(new PlacedBlock(site, blockType), variety.getHarvestItem().createItemStack(), false);
        }
    }

    @Override
    public void onPlayerInteract(final PlayerInteractEvent event, final PlacedBlock placement) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK
            || event.useInteractedBlock() == Event.Result.DENY || event.hasItem()) return;
        final Block leaf = placement.block();
        if (leaf.getType() != Material.OAK_LEAVES || !leaf.getChunk().isEntitiesLoaded()) return;
        final PersistentDataContainer tag = BlockMarker.getTag(leaf);
        final int amount = tag != null ? tag.getOrDefault(FRUIT, PersistentDataType.INTEGER, 0) : 0;
        if (amount < 1 || !PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), leaf)) return;
        BlockMarker.getTag(leaf, false, writable -> {
                writable.remove(FRUIT);
                return true;
            });
        reconcileDisplay(placement, null, false);
        leaf.getWorld().dropItemNaturally(displayLocation(leaf, false), variety.getHarvestItem().createItemStack(amount));
        event.setCancelled(true);
    }

    @Override
    public void onBlockBreak(final BlockBreakEvent event, final PlacedBlock placement) {
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(event.getPlayer(), placement.block())) event.setCancelled(true);
    }

    @Override
    public void onBlockBreakAllowed(final BlockBreakEvent event, final PlacedBlock placement) {
        final Block block = placement.block();
        final PersistentDataContainer tag = BlockMarker.getTag(block);
        if (tag == null) return;
        final int index = tag.getOrDefault(NODE, PersistentDataType.INTEGER, -1);
        final String tree = tag.get(TREE, PersistentDataType.STRING);
        if (index < 0 || index >= NODES.size() || tree == null) return;
        final AppleTreePlan.Node node = NODES.get(index);
        final Block root = block.getRelative(-node.offset().x, -node.offset().y, -node.offset().z);
        removeSubtree(root, tree, index, block);
    }

    private void removeSubtree(final Block root, final String tree, final int index, final Block brokenByPlayer) {
        final BitSet subtree = new BitSet(NODES.size());
        subtree.set(index);
        for (int i = index + 1; i < NODES.size(); i += 1) {
            if (subtree.get(NODES.get(i).parent())) subtree.set(i);
        }
        if (index > 0) {
            BlockMarker.getTag(root, false, tag -> {
                    if (!belongsTo(tag, tree, 0)) return false;
                    final BitSet pruned = pruned(tag);
                    pruned.or(subtree);
                    tag.set(PRUNED, PersistentDataType.BYTE_ARRAY, pruned.toByteArray());
                    return true;
                });
        }
        // A tree has a bounded footprint. Follow its owned parts even across unloaded chunks.
        for (int i = subtree.length() - 1; i >= 0; i = subtree.previousSetBit(i - 1)) {
            final AppleTreePlan.Node node = NODES.get(i);
            final Block block = node.block(root);
            if (isLoaded(block) || block.getWorld().isChunkGenerated(block.getX() >> 4, block.getZ() >> 4)) {
                removePart(block, tree, node, brokenByPlayer);
            }
        }
    }

    private void removePart(final Block block, final String tree, final AppleTreePlan.Node node, final Block brokenByPlayer) {
        if (!matches(block, tree, node)) return;
        if (block.getChunk().isEntitiesLoaded() && (node.index() == 0 || node.part() == AppleTreePlan.Part.FRUIT_LEAF)) {
            reconcileDisplay(new PlacedBlock(block, blockType), null, node.index() == 0);
        }
        placements().remove(block, blockType);
        if (block.equals(brokenByPlayer)) return;
        final Material material = block.getType();
        if (material == (node.isLeaf() ? Material.OAK_LEAVES : Material.OAK_LOG)
            || (node.index() == 0 && material == Material.OAK_SAPLING)) {
            block.setType(Material.AIR, false);
        }
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        final PersistentDataContainer tag = BlockMarker.getTag(block);
        if (isNode(tag, 0) && block.isEmpty() && FarmingKeys.AGE.getInt(tag, 0) < GERMINATION_DAY) {
            reconcileDisplay(placement, variety.getPlantingItem().createItemStack(), true);
        } else if (tag != null && block.getType() == Material.OAK_LEAVES && tag.has(FRUIT)) {
            reconcileDisplay(placement, variety.getHarvestItem().createItemStack(), false);
        }
    }

    private void reconcileDisplay(final PlacedBlock placement, final ItemStack item, final boolean seed) {
        final Block block = placement.block();
        final Location location = displayLocation(block, seed);
        final List<ItemDisplay> displays = placements().getRenderers().findItemDisplays(block, location, ignored -> false);
        final int keep = item != null ? 1 : 0;
        for (int i = keep; i < displays.size(); i += 1) displays.get(i).remove();
        if (item != null && displays.isEmpty()) {
            block.getWorld().spawn(location, ItemDisplay.class, display -> {
                    display.setItemStack(item);
                    display.setBillboard(Display.Billboard.CENTER);
                    final Transformation transformation = display.getTransformation();
                    transformation.getScale().set(seed ? 0.4f : 0.6f);
                    display.setTransformation(transformation);
                    if (seed) {
                        placements().getRenderers().bind(display, block);
                    } else {
                        placements().getRenderers().bindPart(display, placement);
                    }
                });
        }
    }

    private static Location displayLocation(final Block block, final boolean seed) {
        return block.getLocation().add(0.5, seed ? 0.2 : -0.15, 0.5);
    }

    private static void writeNode(final Block block, final String tree, final AppleTreePlan.Node node) {
        BlockMarker.getTag(block, false, tag -> {
                tag.set(TREE, PersistentDataType.STRING, tree);
                tag.set(NODE, PersistentDataType.INTEGER, node.index());
                return true;
            });
    }

    private static void saveGrowth(final Block root, final int age, final Instant now, final int fruitAge) {
        BlockMarker.getTag(root, false, tag -> {
                FarmingKeys.AGE.setInt(tag, age);
                FarmingKeys.GROWTH_START.setInstant(tag, now);
                tag.set(FRUIT_AGE, PersistentDataType.INTEGER, fruitAge);
                return true;
            });
    }

    private static BitSet pruned(final PersistentDataContainer tag) {
        return BitSet.valueOf(tag.getOrDefault(PRUNED, PersistentDataType.BYTE_ARRAY, new byte[0]));
    }

    private boolean matches(final Block block, final String tree, final AppleTreePlan.Node node) {
        return placements().isAt(block, blockType) && belongsTo(BlockMarker.getTag(block), tree, node.index());
    }

    private static boolean belongsTo(final PersistentDataContainer tag, final String tree, final int index) {
        return isNode(tag, index) && tree.equals(tag.get(TREE, PersistentDataType.STRING));
    }

    private static boolean isNode(final PersistentDataContainer tag, final int index) {
        return tag != null && tag.getOrDefault(NODE, PersistentDataType.INTEGER, -1) == index
            && tag.has(TREE, PersistentDataType.STRING);
    }

    private static boolean isLoaded(final Block block) {
        return block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4);
    }

    private static boolean isFree(final Block block) {
        return block.isEmpty() && !placements().isMarked(block);
    }

    private static BlockPlacements placements() {
        return blockRegistry().getPlacements();
    }
}
