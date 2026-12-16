package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.FarmingTestData;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.UUID;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.junit.Test;
import static com.cavetale.mytems.farming.Climate.*;
import static com.cavetale.mytems.farming.season.SeasonWindow.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class TreeLifecycleTest {
    @Test
    public void appleStructureStopsExpandingBeforeBearingAge() {
        final TreeGrowthRules tree = ((FruitTreeRules) PlantVariety.HONEYCRISP_APPLE.getRules()).tree();
        assertEquals(0, tree.targetLogs(13, 40));
        assertEquals(1, tree.targetLogs(14, 40));
        assertEquals(18, tree.targetLogs(90, 40));
        assertEquals(39, tree.targetLogs(179, 40));
        assertEquals(40, tree.targetLogs(180, 40));
        assertEquals(40, tree.targetLogs(tree.bearingAgeDays(), 40));
    }

    @Test
    public void appleSeasonsStopAtLeafDrop() {
        final FruitTreeRules honeycrisp = (FruitTreeRules) PlantVariety.HONEYCRISP_APPLE.getRules();
        final FruitTreeRules red = (FruitTreeRules) PlantVariety.RED_DELICIOUS_APPLE.getRules();
        final FruitTreeRules granny = (FruitTreeRules) PlantVariety.GRANNY_SMITH_APPLE.getRules();
        assertEquals("Early Fall", honeycrisp.fruit().ripening().describe(COOL, FruitTree::leafySeason));
        assertEquals("Early Fall – High Fall", red.fruit().ripening().describe(COOL, FruitTree::leafySeason));
        assertEquals("High Fall", granny.fruit().ripening().describe(COOL, FruitTree::leafySeason));
        assertEquals("Late Summer – High Fall", honeycrisp.fruit().ripening().describe(TEMPERATE, FruitTree::leafySeason));
        assertEquals("Late Summer – High Fall", red.fruit().ripening().describe(TEMPERATE, FruitTree::leafySeason));
        assertEquals("Early Fall – High Fall", granny.fruit().ripening().describe(TEMPERATE, FruitTree::leafySeason));
        assertTrue(granny.tree().canGrow(TEMPERATE, EARLY_SPRING));
        assertTrue(granny.tree().canGrow(TEMPERATE, HIGH_FALL));
        assertFalse(granny.tree().canGrow(TEMPERATE, LATE_FALL));
    }

    @Test
    public void saplingsRequireAnUninterruptedWateredDay() {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final Instant start = Instant.parse("2026-01-01T00:00:00Z");
        FarmingKeys.LAST_DRINK.setInstant(tag, start);
        FarmingKeys.HYDRATED.setBoolean(tag, true);
        assertFalse(TreeSapling.completedDay(tag, start));
        FarmingKeys.GROWTH_START.setInstant(tag, start);
        assertFalse(TreeSapling.completedDay(tag, start.plusSeconds(1199)));
        assertTrue(TreeSapling.completedDay(tag, start.plusSeconds(1200)));
        FarmingKeys.GROWTH_START.setInstant(tag, start.plusSeconds(2400));
        assertTrue(TreeSapling.completedDay(tag, start.plusSeconds(3600)));
        FarmingKeys.GROWTH_START.setInstant(tag, start.plusSeconds(2401));
        assertFalse(TreeSapling.completedDay(tag, start.plusSeconds(3601)));
        FarmingKeys.GROWTH_START.remove(tag);
        assertFalse(TreeSapling.completedDay(tag, start.plusSeconds(3602)));
    }

    @Test
    public void exhaustedWoodBudgetStaysAtZero() {
        final TreeSite site = new TreeSite(null, "test", new FruitTreeGrowth(8, 20, 15), new BitSet());
        final PersistentDataContainer tag = FarmingTestData.tag();
        tag.set(TreeWood.LOGS_GROWN, PersistentDataType.INTEGER, 20);
        assertEquals(5, TreeWood.logsRemaining(site, tag));
        tag.set(TreeWood.LOGS_GROWN, PersistentDataType.INTEGER, 25);
        assertEquals(0, TreeWood.logsRemaining(site, tag));
        tag.set(TreeWood.LOGS_GROWN, PersistentDataType.INTEGER, 26);
        assertEquals(0, TreeWood.logsRemaining(site, tag));
    }

    @Test
    public void onlyPruningLoadsGeneratedNeighbors() {
        final List<Integer> loads = new ArrayList<>();
        final UUID id = UUID.randomUUID();
        final World world = (World) Proxy.newProxyInstance(World.class.getClassLoader(), new Class<?>[] {World.class},
            (proxy, method, args) -> switch (method.getName()) {
            case "getUID" -> id;
            case "isChunkLoaded" -> false;
            case "isChunkGenerated" -> (int) args[0] == 1;
            case "getChunkAt" -> {
                loads.add((Integer) args[0]);
                yield null;
            }
            default -> throw new AssertionError(method);
            });
        final FruitTreeParts parts = new FruitTreeParts(new BlockRegistry().getPlacements(), null);
        for (final int x : List.of(15, 31)) {
            // Mask bit 14 is the neighbor one block east.
            final Part root = new Part(block(world, x), null, "test", Kind.TRUNK, 1 << 14, 0, 0);
            final int before = loads.size();
            assertTrue(parts.children(root, false).incomplete());
            assertEquals(before, loads.size());
            parts.children(root, true);
        }
        assertEquals(List.of(1), loads);
    }

    private static Block block(final World world, final int x) {
        return (Block) Proxy.newProxyInstance(Block.class.getClassLoader(), new Class<?>[] {Block.class},
            (proxy, method, args) -> switch (method.getName()) {
            case "getWorld" -> world;
            case "getX" -> x;
            case "getZ" -> 0;
            case "getRelative" -> block(world, x + (int) args[0]);
            default -> throw new AssertionError(method);
            });
    }
}
