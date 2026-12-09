package com.cavetale.mytems.farming;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockPlacements;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.block.PlacedBlock;
import com.cavetale.worldmarker.block.BlockMarker;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.type.Farmland;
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
import org.bukkit.util.Transformation;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.farming.AppleTreePlan.SOIL;
import static com.cavetale.mytems.farming.FarmlandTick.MINIMUM_SKY_LIGHT;

/** A seed and sapling become an oak trunk with independently owned branches, leaves, and fruit. */
@RequiredArgsConstructor
public final class AppleTree implements GrowthTestable, BlockBehavior.RenderedParts {
    private static final int GERMINATION_DAY = 3;
    private static final int FIRST_LOG_DAY = 14;
    private static final WateringNeed WATERING = WateringNeed.MODERATE;
    private static final NamespacedKey TREE = NamespacedKey.fromString("mytems:tree_id");
    private static final NamespacedKey NODE = NamespacedKey.fromString("mytems:tree_node");
    private static final NamespacedKey PRUNED = NamespacedKey.fromString("mytems:tree_pruned");
    private static final NamespacedKey LEAF_YEAR = NamespacedKey.fromString("mytems:leaf_year");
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

    String plant(final Player player, final Block soil, final Instant now) {
        if (soil.getType() != Material.FARMLAND || placements().isMarked(soil)) return "Plant on empty farmland.";
        if (!rules.tree().planting().allows(Climate.of(soil), now)) return "It is outside the planting season.";
        if (!soil.getChunk().isEntitiesLoaded() || !isFree(soil.getRelative(BlockFace.UP))) return "Leave space above the farmland.";
        if (soil.getRelative(BlockFace.UP).getLightFromSky() < MINIMUM_SKY_LIGHT) return "Apple seeds need daylight.";
        for (AppleTreePlan.Node node : NODES) {
            final Block block = node.block(soil);
            if (block.getY() >= soil.getWorld().getMaxHeight() || block.getY() < soil.getWorld().getMinHeight()) {
                return "The tree needs more vertical room.";
            }
            if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, block)) return "The tree would grow into a protected plot.";
            if (node.part() == AppleTreePlan.Part.ROOT && block.getY() > soil.getWorld().getMinHeight()
                && !PlayerBlockAbilityQuery.Action.BUILD.query(player, block.getRelative(BlockFace.DOWN))) {
                return "The roots would grow into a protected plot.";
            }
        }
        placements().place(soil, blockType);
        writeNode(soil, UUID.randomUUID().toString(), SOIL);
        return null;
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
        final Block soil = placement.block();
        if (!soil.getChunk().isEntitiesLoaded()) return;
        final PersistentDataContainer tag = BlockMarker.getTag(soil);
        if (isNode(tag, 0) && placement.parent() == null) {
            migrate(placement, tag);
            return;
        }
        if (!isNode(tag, SOIL.index())) return;
        final String tree = tag.get(TREE, PersistentDataType.STRING);
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        if (age < FIRST_LOG_DAY && soil.getBlockData() instanceof Farmland farmland) {
            advanceSeedling(placement, tree, farmland, age, now, forced);
        } else if (age >= FIRST_LOG_DAY && soil.getType() == Material.DIRT) {
            if (forced || !now.isBefore(FarmingKeys.GROWTH_START.getInstant(tag).plus(FarmlandTick.GROWTH_DAY))) {
                advanceWood(soil, tree, tag, age, now);
            }
        } else {
            removeSubtree(soil, tree, SOIL, soil);
        }
    }

    private boolean growingSeason(final Block soil, final Instant now) {
        return rules.tree().planting().allows(Climate.of(soil), now)
            && Season.getCurrentSeason(now) != Season.WINTER && !SeasonWindow.active(now).contains(SeasonWindow.LATE_FALL);
    }

    private void advanceSeedling(final PlacedBlock placement, final String tree, final Farmland farmland,
                                 final int age, final Instant now, final boolean forced) {
        final Block soil = placement.block();
        final Block above = NODES.getFirst().block(soil);
        final boolean room = above.isEmpty() && (!placements().isMarked(above) || matches(above, tree, NODES.getFirst()));
        final boolean inSeason = growingSeason(soil, now);
        final boolean suitable = inSeason && room && above.getLightFromSky() >= MINIMUM_SKY_LIGHT;
        final PersistentDataContainer tag = BlockMarker.getTag(soil);
        final Instant started = FarmingKeys.GROWTH_START.getInstant(tag);
        final Instant due = started.plus(FarmlandTick.GROWTH_DAY);
        final boolean currentYear = Season.year(started) == Season.year(now);
        final boolean completed = suitable && currentYear && FarmingKeys.HYDRATED.getBoolean(tag)
            && !now.isBefore(due) && !due.isAfter(FarmingKeys.LAST_DRINK.getInstant(tag).plus(WATERING.getDrinkInterval()));
        final PersistentDataContainer updated = BlockMarker.getTag(soil, false, writable -> {
                final boolean drank = inSeason && FarmlandWater.drink(soil, farmland, writable, now, WATERING);
                final boolean growing = suitable && FarmingKeys.HYDRATED.getBoolean(writable);
                if (growing == FarmingKeys.GROWTH_START.has(writable) && (!growing || (currentYear && !drank))) return drank;
                if (growing) FarmingKeys.GROWTH_START.setInstant(writable, now);
                else FarmingKeys.GROWTH_START.remove(writable);
                return true;
            });
        final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(updated);
        if (!completed && !(forced && suitable && hydrated)) return;
        final int nextAge = age + 1;
        if (nextAge == FIRST_LOG_DAY) {
            final AppleTreePlan.Node shoot = NODES.get(1);
            final AppleTreePlan.Node firstRoot = nextRoot(soil, new TreeState());
            if (!isFree(shoot.block(soil)) || firstRoot == null) return;
            reconcileDisplay(placement, null, true);
            soil.setType(Material.DIRT, false);
            setPart(soil, tree, NODES.getFirst(), Material.OAK_LOG);
            growLeaf(soil, tree, shoot, now);
            growRoot(soil, tree, firstRoot);
        } else if (nextAge >= GERMINATION_DAY) {
            if (age < GERMINATION_DAY) markPart(soil, tree, NODES.getFirst());
            reconcileDisplay(placement, saplingItem(nextAge), true);
        }
        BlockMarker.getTag(soil, false, writable -> {
                FarmingKeys.AGE.setInt(writable, nextAge);
                if (hydrated || nextAge == FIRST_LOG_DAY) FarmingKeys.GROWTH_START.setInstant(writable, now);
                return true;
            });
    }

    private ItemStack saplingItem(final int age) {
        final List<PlantModel> models = variety.getSaplingModels();
        if (models.isEmpty()) return new ItemStack(Material.OAK_SAPLING);
        final int index = (age - GERMINATION_DAY) * models.size() / (FIRST_LOG_DAY - GERMINATION_DAY);
        final ItemStack item = new ItemStack(Material.SHORT_GRASS);
        item.setData(DataComponentTypes.ITEM_MODEL, models.get(index).getNamespacedKey());
        return item;
    }

    private static boolean rootable(final Material material) {
        return switch (material) {
        case DIRT, GRASS_BLOCK, COARSE_DIRT, PODZOL, ROOTED_DIRT, MYCELIUM -> true;
        default -> false;
        };
    }

    /** Count only nodes connected to the soil through their actual, living parents. */
    private static final class TreeState {
        private final BitSet connected = new BitSet();
        private final BitSet shoots = new BitSet();
        private boolean incomplete;
        private int roots;
        private int leaves;
        private int logs;

        boolean hasParent(final AppleTreePlan.Node node) {
            return node.parent() == SOIL.index() || (connected.get(node.parent()) && !shoots.get(node.parent()));
        }

        int requiredRoots() {
            return 1 + logs / 12;
        }

        int requiredLeaves() {
            return 1 + logs / 8;
        }

        boolean healthy() {
            return !incomplete && roots >= requiredRoots() && leaves >= requiredLeaves();
        }
    }

    private TreeState survey(final Block soil, final String tree) {
        final TreeState state = new TreeState();
        for (AppleTreePlan.Node node : NODES) {
            if (!state.hasParent(node)) continue;
            final Block block = node.block(soil);
            if (!isLoaded(block)) {
                state.incomplete = true;
                continue;
            }
            final Material material = block.getType();
            if (material.isAir() || !matches(block, tree, node)) continue;
            if (node.part() == AppleTreePlan.Part.ROOT && material == Material.ROOTED_DIRT) {
                state.roots += 1;
            } else if (node.index() < PLAN.logCount() && material == Material.OAK_LOG) {
                state.logs += 1;
            } else if (node.part() != AppleTreePlan.Part.ROOT && material == Material.OAK_LEAVES) {
                if (!node.isLeaf()) state.shoots.set(node.index());
                if (block.getLightFromSky() >= MINIMUM_SKY_LIGHT) state.leaves += 1;
            } else {
                continue;
            }
            state.connected.set(node.index());
        }
        return state;
    }

    private AppleTreePlan.Node nextRoot(final Block soil, final TreeState state) {
        for (AppleTreePlan.Node node : PLAN.roots()) {
            if (!state.hasParent(node) || state.connected.get(node.index())) continue;
            final Block block = node.block(soil);
            if (isLoaded(block) && rootable(block.getType()) && !placements().isMarked(block)) return node;
        }
        return null;
    }

    private void growRoot(final Block soil, final String tree, final AppleTreePlan.Node node) {
        setPart(soil, tree, node, Material.ROOTED_DIRT);
        // The extra dirt is scenery. Only the marked, connected root counts toward health.
        final Block block = node.block(soil);
        if (block.getY() <= soil.getWorld().getMinHeight()) return;
        final Block fringe = block.getRelative(BlockFace.DOWN);
        if (fringe.getType() == Material.DIRT && !placements().isMarked(fringe)) fringe.setType(Material.ROOTED_DIRT, false);
    }

    private void advanceWood(final Block soil, final String tree, final PersistentDataContainer tag, final int age, final Instant now) {
        final boolean growing = growingSeason(soil, now);
        final boolean missedWinter = Season.year(FarmingKeys.GROWTH_START.getInstant(tag)) < Season.year(now);
        if (!growing || missedWinter) {
            for (int i = NODES.size() - 1; i >= 0; i -= 1) {
                final AppleTreePlan.Node node = NODES.get(i);
                final Block block = node.block(soil);
                if (isLoaded(block) && block.getType() == Material.OAK_LEAVES) removePart(block, tree, node, null);
            }
            if (!growing) {
                saveGrowth(soil, age, now, 0);
                return;
            }
        }

        final TreeState state = survey(soil, tree);
        final AppleTreePlan.Node root = nextRoot(soil, state);
        if (root != null) growRoot(soil, tree, root);
        final BitSet pruned = pruned(tag);
        sproutLeaves(soil, tree, state, pruned, now);
        int nextAge = age;
        int fruitAge = missedWinter ? 0 : tag.getOrDefault(FRUIT_AGE, PersistentDataType.INTEGER, 0);
        if (state.healthy()) {
            final int maturity = rules.tree().maturationDays();
            nextAge = Math.min(age + 1, maturity);
            final int target = 1 + (nextAge - FIRST_LOG_DAY) * (PLAN.logCount() - 1) / (maturity - FIRST_LOG_DAY);
            final AppleTreePlan.Node next = nextWood(state, pruned);
            if (next != null && state.logs < target) {
                if (state.shoots.get(next.index())) {
                    setPart(soil, tree, next, Material.OAK_LOG);
                } else {
                    nextAge = age;
                }
            }
            if (age >= maturity && next == null && rules.fruit().ripening().allows(Climate.of(soil), now)) {
                fruitAge += 1;
                if (fruitAge >= rules.fruit().ripeningDays()) {
                    growFruit(soil, tree, state);
                    fruitAge = 0;
                }
            }
        }
        saveGrowth(soil, nextAge, now, fruitAge);
    }

    private AppleTreePlan.Node nextWood(final TreeState state, final BitSet pruned) {
        for (int i = 0; i < PLAN.logCount(); i += 1) {
            if (!pruned.get(i) && (!state.connected.get(i) || state.shoots.get(i))) return NODES.get(i);
        }
        return null;
    }

    private void sproutLeaves(final Block soil, final String tree, final TreeState state, final BitSet pruned, final Instant now) {
        int added = 0;
        for (AppleTreePlan.Node node : NODES) {
            if (node.part() == AppleTreePlan.Part.ROOT || pruned.get(node.index())
                || state.connected.get(node.index()) || !state.hasParent(node)) continue;
            final Block block = node.block(soil);
            if (!isLoaded(block) || !isFree(block)) continue;
            growLeaf(soil, tree, node, now);
            added += 1;
            if (added == 4) return;
        }
    }

    private void growLeaf(final Block soil, final String tree, final AppleTreePlan.Node node, final Instant now) {
        setPart(soil, tree, node, Material.OAK_LEAVES);
        BlockMarker.getTag(node.block(soil), false, tag -> {
                tag.set(LEAF_YEAR, PersistentDataType.LONG, Season.year(now));
                return true;
            });
    }

    private void markPart(final Block soil, final String tree, final AppleTreePlan.Node node) {
        final Block parent = node.parent() == SOIL.index() ? soil : NODES.get(node.parent()).block(soil);
        final Block block = node.block(soil);
        placements().placeWithParent(block, parent, blockType);
        writeNode(block, tree, node);
    }

    private void setPart(final Block soil, final String tree, final AppleTreePlan.Node node, final Material material) {
        final Block block = node.block(soil);
        if (!matches(block, tree, node)) markPart(soil, tree, node);
        if (material == Material.OAK_LEAVES) {
            final Leaves data = (Leaves) material.createBlockData();
            data.setPersistent(true);
            block.setBlockData(data, false);
        } else if (material == Material.OAK_LOG) {
            final Orientable data = (Orientable) material.createBlockData();
            data.setAxis(node.axis());
            block.setBlockData(data, false);
        } else {
            block.setType(material, false);
        }
    }

    private void growFruit(final Block root, final String tree, final TreeState state) {
        final List<Block> emptySites = new ArrayList<>();
        for (AppleTreePlan.Node node : NODES) {
            if (node.part() != AppleTreePlan.Part.FRUIT_LEAF || !state.connected.get(node.index())) continue;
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
        final int index = tag.getOrDefault(NODE, PersistentDataType.INTEGER, Integer.MIN_VALUE);
        final String tree = tag.get(TREE, PersistentDataType.STRING);
        if (index < SOIL.index() || index >= NODES.size() || tree == null) return;
        final AppleTreePlan.Node node = index == SOIL.index() ? SOIL : NODES.get(index);
        final Block soil = block.getRelative(-node.offset().x, -node.offset().y, -node.offset().z);
        removeSubtree(soil, tree, node, block);
    }

    private void removeSubtree(final Block soil, final String tree, final AppleTreePlan.Node cut, final Block brokenByPlayer) {
        final BitSet subtree = new BitSet(NODES.size());
        for (AppleTreePlan.Node node : NODES) {
            if (cut == SOIL || node == cut || (node.parent() >= 0 && subtree.get(node.parent()))) subtree.set(node.index());
        }
        if (cut.part() == AppleTreePlan.Part.BRANCH && cut.block(soil).getType() == Material.OAK_LOG) {
            BlockMarker.getTag(soil, false, tag -> {
                    if (!belongsTo(tag, tree, SOIL.index())) return false;
                    final BitSet pruned = pruned(tag);
                    pruned.or(subtree);
                    tag.set(PRUNED, PersistentDataType.BYTE_ARRAY, pruned.toByteArray());
                    return true;
                });
        }
        // Unlink children first, including those in already-generated neighboring chunks.
        for (int i = subtree.length() - 1; i >= 0; i = subtree.previousSetBit(i - 1)) {
            final AppleTreePlan.Node node = NODES.get(i);
            final Block block = node.block(soil);
            if (isLoaded(block) || block.getWorld().isChunkGenerated(block.getX() >> 4, block.getZ() >> 4)) {
                removePart(block, tree, node, brokenByPlayer);
            }
        }
        if (cut == SOIL) removePart(soil, tree, SOIL, brokenByPlayer);
    }

    private void removePart(final Block block, final String tree, final AppleTreePlan.Node node, final Block brokenByPlayer) {
        if (!matches(block, tree, node)) return;
        if (block.getChunk().isEntitiesLoaded() && (node == SOIL || node.part() == AppleTreePlan.Part.FRUIT_LEAF)) {
            reconcileDisplay(new PlacedBlock(block, blockType), null, node == SOIL);
        }
        placements().remove(block, blockType);
        if (block.equals(brokenByPlayer) || node == SOIL) return;
        final Material material = block.getType();
        final boolean ownedMaterial = switch (node.part()) {
        case ROOT -> material == Material.ROOTED_DIRT;
        case TRUNK, BRANCH -> material == Material.OAK_LEAVES || material == Material.OAK_LOG;
        case LEAF, FRUIT_LEAF -> material == Material.OAK_LEAVES;
        case SOIL -> false;
        };
        if (ownedMaterial) block.breakNaturally();
    }

    /** Move the prototype's root one block down. Existing branch links and saved node IDs still fit. */
    private void migrate(final PlacedBlock old, final PersistentDataContainer tag) {
        final Block base = old.block();
        final Block soil = base.getRelative(BlockFace.DOWN);
        if (placements().isMarked(soil) || !(rootable(soil.getType()) || soil.getType() == Material.MOSS_BLOCK
                                             || soil.getType() == Material.FARMLAND)) return;
        final String tree = tag.get(TREE, PersistentDataType.STRING);
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final Material expected = age < GERMINATION_DAY ? Material.AIR : age < FIRST_LOG_DAY ? Material.OAK_SAPLING : Material.OAK_LOG;
        if (base.getType() != expected) {
            removeSubtree(soil, tree, NODES.getFirst(), base);
            return;
        }
        placements().getRenderers().findItemDisplays(base, base.getLocation().add(0.5, 0.2, 0.5), ignored -> false)
            .forEach(ItemDisplay::remove);
        placements().place(soil, blockType);
        writeNode(soil, tree, SOIL);
        saveGrowth(soil, age, FarmingKeys.GROWTH_START.getInstant(tag), tag.getOrDefault(FRUIT_AGE, PersistentDataType.INTEGER, 0));
        if (tag.has(PRUNED)) {
            BlockMarker.getTag(soil, false, writable -> {
                    writable.set(PRUNED, PersistentDataType.BYTE_ARRAY, tag.get(PRUNED, PersistentDataType.BYTE_ARRAY));
                    return true;
                });
        }
        placements().remove(base, blockType);
        soil.setType(age < FIRST_LOG_DAY ? Material.FARMLAND : Material.DIRT, false);
        if (age >= GERMINATION_DAY) markPart(soil, tree, NODES.getFirst());
        if (expected == Material.OAK_SAPLING) {
            base.setType(Material.AIR, false);
            reconcileDisplay(new PlacedBlock(soil, blockType), saplingItem(age), true);
        }
    }

    @Override
    public void onRenderersLoad(final PlacedBlock placement) {
        final Block block = placement.block();
        final PersistentDataContainer tag = BlockMarker.getTag(block);
        if (isNode(tag, SOIL.index())) {
            final int age = FarmingKeys.AGE.getInt(tag, 0);
            final ItemStack sapling = age >= GERMINATION_DAY && age < FIRST_LOG_DAY ? saplingItem(age) : null;
            reconcileDisplay(placement, sapling, true);
        } else if (tag != null && block.getType() == Material.OAK_LEAVES) {
            final int index = tag.getOrDefault(NODE, PersistentDataType.INTEGER, -1);
            if (index < 0 || index >= NODES.size() || !tag.has(TREE)) return;
            final AppleTreePlan.Node node = NODES.get(index);
            final Instant now = Instant.now();
            final Block soil = block.getRelative(-node.offset().x, -node.offset().y, -node.offset().z);
            if (tag.getOrDefault(LEAF_YEAR, PersistentDataType.LONG, Season.year(now)) < Season.year(now)
                || (isLoaded(soil) && !growingSeason(soil, now))) {
                removePart(block, tag.get(TREE, PersistentDataType.STRING), node, null);
            } else if (tag.has(FRUIT)) {
                reconcileDisplay(placement, variety.getHarvestItem().createItemStack(), false);
            }
        }
    }

    private void reconcileDisplay(final PlacedBlock placement, final ItemStack item, final boolean sapling) {
        final Block block = placement.block();
        final Location location = displayLocation(block, sapling);
        final List<ItemDisplay> displays = placements().getRenderers().findItemDisplays(block, location, ignored -> false);
        final int keep = item != null ? 1 : 0;
        for (int i = keep; i < displays.size(); i += 1) displays.get(i).remove();
        if (item == null) return;
        if (!displays.isEmpty()) {
            if (!item.equals(displays.getFirst().getItemStack())) displays.getFirst().setItemStack(item);
            return;
        }
        block.getWorld().spawn(location, ItemDisplay.class, display -> {
                display.setItemStack(item);
                if (sapling) {
                    if (variety.getSaplingModels().isEmpty()) display.setBillboard(Display.Billboard.VERTICAL);
                    placements().getRenderers().bind(display, block);
                } else {
                    display.setBillboard(Display.Billboard.CENTER);
                    final Transformation transformation = display.getTransformation();
                    transformation.getScale().set(0.6f);
                    display.setTransformation(transformation);
                    placements().getRenderers().bindPart(display, placement);
                }
            });
    }

    private static Location displayLocation(final Block block, final boolean sapling) {
        return block.getLocation().add(0.5, sapling ? 1.5 - 0.0625 : -0.15, 0.5);
    }

    public List<String> inspect(final PlacedBlock part, final Instant now) {
        final Block soil = part.root();
        if (soil == null) return List.of("The tree's root is unavailable.");
        final PersistentDataContainer tag = BlockMarker.getTag(soil);
        if (!isNode(tag, SOIL.index())) return List.of("Prototype apple tree. Its next root tick will try to move it into the soil.");
        final int age = FarmingKeys.AGE.getInt(tag, 0);
        final String stage = age < GERMINATION_DAY ? "SEED" : age < FIRST_LOG_DAY ? "SAPLING" : "LOG";
        final List<String> lines = new ArrayList<>();
        lines.add(variety.getDisplayName() + " · " + stage + " · " + age + " growth days");
        final boolean inSeason = growingSeason(soil, now);
        lines.add(Climate.of(soil).getDisplayName() + " · " + Season.getCurrentSeason(now).getDisplayName()
                  + (inSeason ? " · Growing season" : " · Dormant"));
        if (age < FIRST_LOG_DAY) {
            final Block above = soil.getRelative(BlockFace.UP);
            final boolean hydrated = FarmingKeys.HYDRATED.getBoolean(tag)
                && now.isBefore(FarmingKeys.LAST_DRINK.getInstant(tag).plus(WATERING.getDrinkInterval()));
            final boolean watered = soil.getBlockData() instanceof Farmland farmland && farmland.getMoisture() == farmland.getMaximumMoisture();
            lines.add((hydrated ? "Hydrated" : watered ? "Water available" : "Needs water") + " · Skylight "
                      + above.getLightFromSky() + " (needs " + MINIMUM_SKY_LIGHT + ")");
            if (!above.isEmpty()) lines.add("Clear the block above the farmland.");
            if (age == FIRST_LOG_DAY - 1) {
                if (!isFree(NODES.get(1).block(soil))) lines.add("The first leaves need room above the trunk.");
                if (nextRoot(soil, new TreeState()) == null) lines.add("The first root needs adjacent dirt.");
            }
        } else {
            final TreeState state = survey(soil, tag.get(TREE, PersistentDataType.STRING));
            lines.add(state.logs + " logs · " + state.roots + "/" + state.requiredRoots() + " root blocks · "
                      + state.leaves + "/" + state.requiredLeaves() + " daylit leaves");
            if (state.incomplete) lines.add("Some of the tree is in unloaded chunks.");
            final AppleTreePlan.Node next = nextWood(state, pruned(tag));
            if (next != null) {
                final Block site = next.block(soil);
                if (isLoaded(site) && !state.shoots.get(next.index()) && !isFree(site)) {
                    lines.add("Wood growth is blocked at " + site.getX() + ", " + site.getY() + ", " + site.getZ() + ".");
                }
            }
            if (age >= rules.tree().maturationDays()) {
                lines.add("Fruit ripening: " + tag.getOrDefault(FRUIT_AGE, PersistentDataType.INTEGER, 0)
                          + "/" + rules.fruit().ripeningDays() + " growth days.");
            }
        }
        return lines;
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
        return tag != null && tag.getOrDefault(NODE, PersistentDataType.INTEGER, Integer.MIN_VALUE) == index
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
