package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.farming.FarmingKeys;
import com.cavetale.mytems.farming.FarmingTestData;
import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.season.GrowingSeason;
import com.cavetale.mytems.farming.season.SeasonWindow;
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
        assertEquals("Early Fall", honeycrisp.fruit().ripening().describe(COOL, honeycrisp.tree()::leafySeason));
        assertEquals("Early Fall – High Fall", red.fruit().ripening().describe(COOL, red.tree()::leafySeason));
        assertEquals("High Fall", granny.fruit().ripening().describe(COOL, granny.tree()::leafySeason));
        assertEquals("Late Summer – High Fall", honeycrisp.fruit().ripening().describe(TEMPERATE, honeycrisp.tree()::leafySeason));
        assertEquals("Late Summer – High Fall", red.fruit().ripening().describe(TEMPERATE, red.tree()::leafySeason));
        assertEquals("Early Fall – High Fall", granny.fruit().ripening().describe(TEMPERATE, granny.tree()::leafySeason));
        assertTrue(granny.tree().canGrow(TEMPERATE, EARLY_SPRING));
        assertTrue(granny.tree().canGrow(TEMPERATE, HIGH_FALL));
        assertFalse(granny.tree().canGrow(TEMPERATE, LATE_FALL));
    }

    @Test
    public void sheddingHasGradualAndBarePhases() {
        final LeafShedding shedding = LeafShedding.DECIDUOUS;
        assertFalse(shedding.active(HIGH_FALL));
        assertTrue(shedding.active(LATE_FALL));
        assertFalse(shedding.isBare(LATE_FALL));
        assertTrue(shedding.isBare(EARLY_WINTER));
        assertTrue(shedding.isBare(LATE_WINTER));
        assertFalse(shedding.active(EARLY_SPRING));
        final LeafShedding custom = new LeafShedding(HIGH_WINTER, LATE_WINTER, HIGH_SPRING);
        assertTrue(custom.active(HIGH_WINTER));
        assertFalse(custom.isBare(HIGH_WINTER));
        assertTrue(custom.isBare(EARLY_SPRING));
        assertTrue(custom.active(HIGH_SPRING));
        assertFalse(custom.active(LATE_SPRING));
    }

    @Test(expected = IllegalArgumentException.class)
    public void barePhaseMustBeInsideSheddingSeason() {
        new LeafShedding(LATE_FALL, EARLY_SUMMER, LATE_WINTER);
    }

    @Test
    public void summerSheddingInterruptsBothSeasons() {
        final GrowingSeason season = new GrowingSeason(HIGH_SPRING, HIGH_FALL, HOT);
        final LeafShedding shedding = new LeafShedding(EARLY_SUMMER, HIGH_SUMMER, LATE_SUMMER);
        final TreeGrowthRules tree = new TreeGrowthRules(season, 180, 365, shedding);
        final FruitTreeRules rules = new FruitTreeRules(FruitTreeProfile.OAK, tree, new FruitProductionRules(season, 8));
        assertFalse(tree.canGrow(HOT, EARLY_SUMMER));
        assertFalse(rules.canRipen(HOT, HIGH_SUMMER));
        assertTrue(tree.canGrow(HOT, LATE_FALL));
        assertTrue(rules.canRipen(HOT, LATE_FALL));
        assertEquals("Early Spring – Late Spring, Early Fall – Late Fall", season.describe(HOT, tree::leafySeason));
    }

    @Test
    public void mediterraneanFruitRipensWhileWoodRests() {
        final FruitTreeRules lemon = (FruitTreeRules) PlantVariety.EUREKA_LEMON.getRules();
        final FruitTreeRules orange = (FruitTreeRules) PlantVariety.NAVEL_ORANGE.getRules();
        final FruitTreeRules olive = (FruitTreeRules) PlantVariety.PICUAL_OLIVE.getRules();
        assertFalse(orange.tree().canGrow(HOT, HIGH_WINTER));
        assertTrue(orange.canRipen(TEMPERATE, LATE_FALL));
        assertTrue(orange.canRipen(TEMPERATE, HIGH_WINTER));
        assertFalse(orange.canRipen(TEMPERATE, LATE_WINTER));
        assertTrue(orange.canRipen(HOT, LATE_WINTER));
        assertTrue(orange.tree().canGrow(HOT, HIGH_SUMMER));
        assertFalse(orange.canRipen(HOT, HIGH_SUMMER));
        assertTrue(lemon.canRipen(TEMPERATE, LATE_WINTER));
        assertTrue(lemon.canRipen(TEMPERATE, EARLY_SUMMER));
        assertFalse(lemon.canRipen(TEMPERATE, HIGH_SUMMER));
        assertTrue(lemon.canRipen(HOT, HIGH_WINTER));
        assertTrue(olive.canRipen(TEMPERATE, HIGH_FALL));
        assertTrue(olive.canRipen(TEMPERATE, EARLY_WINTER));
        assertFalse(olive.canRipen(TEMPERATE, HIGH_WINTER));
        assertTrue(olive.canRipen(HOT, HIGH_WINTER));
    }

    @Test
    public void orchardFruitWindowsRespectSeasonBoundaries() {
        final FruitTreeRules hass = (FruitTreeRules) PlantVariety.HASS_AVOCADO.getRules();
        assertTrue(hass.canRipen(TEMPERATE, LATE_WINTER));
        assertFalse(hass.tree().canGrow(TEMPERATE, LATE_WINTER));
        assertFalse(hass.canRipen(TEMPERATE, LATE_SUMMER));
        assertTrue(hass.canRipen(HOT, LATE_SUMMER));
        final FruitTreeRules gold = (FruitTreeRules) PlantVariety.GOLD_KIWI.getRules();
        final FruitTreeRules green = (FruitTreeRules) PlantVariety.KIWI.getRules();
        assertTrue(gold.canRipen(COOL, EARLY_FALL));
        assertFalse(green.canRipen(COOL, EARLY_FALL));
        assertTrue(green.canRipen(COOL, HIGH_FALL));
        assertTrue(green.canRipen(TEMPERATE, EARLY_FALL));
        assertFalse(green.canRipen(TEMPERATE, LATE_FALL));
    }

    @Test
    public void tropicalGrowthAndHarvestHaveSeparateWindows() {
        final FruitTreeRules dwarf = (FruitTreeRules) PlantVariety.DWARF_COCONUT.getRules();
        final FruitTreeRules giant = (FruitTreeRules) PlantVariety.GIANT_COCONUT.getRules();
        assertTrue(dwarf.tree().bearingAgeDays() < giant.tree().bearingAgeDays());
        for (final SeasonWindow season : SeasonWindow.values()) {
            assertTrue(dwarf.tree().canGrow(HOT, season));
            assertTrue(giant.canRipen(HOT, season));
        }
        assertFalse(dwarf.canRipen(TEMPERATE, HIGH_WINTER));
        final FruitTreeRules criollo = (FruitTreeRules) PlantVariety.CRIOLLO_COCOA.getRules();
        final FruitTreeRules forastero = (FruitTreeRules) PlantVariety.FORASTERO_COCOA.getRules();
        assertTrue(criollo.tree().bearingAgeDays() > forastero.tree().bearingAgeDays());
        assertTrue(criollo.canRipen(TEMPERATE, HIGH_WINTER));
        assertFalse(forastero.canRipen(HOT, HIGH_SUMMER));
        final FruitTreeRules banana = (FruitTreeRules) PlantVariety.CAVENDISH_BANANA.getRules();
        final FruitTreeRules blueshell = (FruitTreeRules) PlantVariety.BLUESHELL_BANANA.getRules();
        assertTrue(banana.tree().canGrow(HOT, HIGH_WINTER));
        assertFalse(banana.canRipen(HOT, HIGH_WINTER));
        assertEquals(120, blueshell.tree().bearingAgeDays());
        assertFalse(blueshell.tree().canGrow(HOT, HIGH_WINTER));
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
