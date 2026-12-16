package com.cavetale.mytems.farming;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.farming.crop.CropBlock;
import com.cavetale.mytems.farming.crop.CropLifetime;
import com.cavetale.mytems.farming.crop.CropRules;
import com.cavetale.mytems.farming.crop.CropTick;
import com.cavetale.mytems.farming.crop.DragonbloomRules;
import com.cavetale.mytems.farming.crop.EndStoneRules;
import com.cavetale.mytems.farming.crop.FarmlandRules;
import com.cavetale.mytems.farming.crop.MushroomRules;
import com.cavetale.mytems.farming.crop.PitayaRules;
import com.cavetale.mytems.farming.crop.PlantWater;
import com.cavetale.mytems.farming.crop.SeasonalCropRules;
import com.cavetale.mytems.farming.fruiting.FruitTimer;
import com.cavetale.mytems.farming.season.GrowingSeason;
import com.cavetale.mytems.farming.season.Season;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.segment.SeaweedRules;
import com.cavetale.mytems.farming.tree.FruitTree;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import com.cavetale.mytems.farming.tree.TreeGrowthRules;
import io.papermc.paper.world.MoonPhase;
import com.cavetale.mytems.item.PlainItem;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public final class FarmingTest {
    @Test
    public void growthAndWateringUseMinecraftDays() {
        assertEquals(Duration.ofMinutes(20), CropTick.GROWTH_DAY);
        assertEquals(Duration.ofMinutes(20), PlantWater.drinkInterval(1));
        assertEquals(Duration.ofMinutes(60), PlantWater.drinkInterval(3));
        assertEquals(Duration.ofMinutes(140), PlantWater.drinkInterval(7));
        assertEquals("1 day", PlantLore.growthTime(1));
        assertEquals("2 days", PlantLore.growthTime(2));
    }

    @Test
    public void fruitAttemptsStayHourlyUnlessForced() {
        final PersistentDataContainer tag = FarmingTestData.tag();
        final Instant start = Instant.parse("2026-01-01T00:00:00Z");
        FruitTimer.reset(tag, start);
        assertFalse(FruitTimer.tryAttempt(tag, start.plus(CropTick.GROWTH_DAY), false));
        assertFalse(FruitTimer.tryAttempt(tag, start.plusSeconds(3599), false));
        assertTrue(FruitTimer.tryAttempt(tag, start.plusSeconds(3600), false));
        assertFalse(FruitTimer.tryAttempt(tag, start.plusSeconds(3600), false));
        assertTrue(FruitTimer.tryAttempt(tag, start.plusSeconds(3600), true));
    }

    @Test
    public void dragonbloomOpensOnlyDuringTheFullMoonMidnightHour() {
        assertFalse(DragonbloomRules.blooms(MoonPhase.FULL_MOON, 17999));
        assertTrue(DragonbloomRules.blooms(MoonPhase.FULL_MOON, 18000));
        assertTrue(DragonbloomRules.blooms(MoonPhase.FULL_MOON, 18999));
        assertFalse(DragonbloomRules.blooms(MoonPhase.FULL_MOON, 19000));
        for (final MoonPhase phase : MoonPhase.values()) {
            assertEquals(phase == MoonPhase.FULL_MOON, DragonbloomRules.blooms(phase, 18000));
        }
    }

    @Test
    public void perennialLifetimeIsIndependentOfHarvestCount() {
        final CropLifetime lifetime = new CropLifetime(2);
        assertTrue(lifetime.limitedPerennial());
        assertTrue(lifetime.canSurviveDormancy(1));
        assertFalse(lifetime.canSurviveDormancy(2));
        assertFalse(CropLifetime.ANNUAL.canSurviveDormancy(0));
        assertTrue(CropLifetime.PERENNIAL.canSurviveDormancy(100));
    }

    @Test
    public void seasonalHarvestsIncludeFirstPick() {
        final Map<PlantVariety, Integer> harvests = Map.of(PlantVariety.GREEN_CABBAGE, 2,
                                                           PlantVariety.GARDEN_CUCUMBER, 5,
                                                           PlantVariety.GREEN_SQUASH, 8,
                                                           PlantVariety.YELLOW_SQUASH, 8);
        harvests.forEach((variety, count) -> {
            final FarmlandRules rules = (FarmlandRules) variety.getRules();
            assertTrue(rules.doesRegrow());
            assertEquals(count.intValue(), rules.maxHarvests());
        });
        assertFalse(PlantRulePresets.LETTUCE.doesRegrow());
        assertTrue(PlantRulePresets.PINEAPPLE.doesRegrow());
        assertTrue(PlantRulePresets.FALSE_PICKLE.maxHarvests() > 1);
    }

    @Test
    public void allGrowingSeasonIntervalsWrapAndOnlyExtendInFavoriteClimate() {
        for (final SeasonWindow start : SeasonWindow.values()) {
            final Set<SeasonWindow> base = EnumSet.noneOf(SeasonWindow.class);
            SeasonWindow end = start;
            do {
                base.add(end);
                final GrowingSeason season = new GrowingSeason(start, end, Climate.HOT);
                final Set<SeasonWindow> extended = EnumSet.copyOf(base);
                extended.add(start.previous());
                extended.add(end.next());
                for (final SeasonWindow window : SeasonWindow.values()) {
                    assertEquals(base.contains(window), season.allows(Climate.COOL, window));
                    assertEquals(base.contains(window), season.allows(Climate.TEMPERATE, window));
                    assertEquals(extended.contains(window), season.allows(Climate.HOT, window));
                }
                assertEquals(extended.size() == SeasonWindow.values().length, season.describe(Climate.HOT).equals("Year-round"));
                end = end.next();
            } while (end != start);
        }
    }

    @Test
    public void treeSeasonsRespectLeafShedding() {
        for (final PlantVariety variety : PlantVariety.values()) {
            if (!(variety.getRules() instanceof FruitTreeRules rules)) continue;
            for (final Climate climate : Climate.values()) {
                for (final SeasonWindow window : SeasonWindow.values()) {
                    final boolean shedding = rules.tree().shedding() != null && rules.tree().shedding().active(window);
                    assertEquals(variety.name(), !shedding && rules.tree().growingSeason().allows(climate, window),
                                 rules.tree().canGrow(climate, window));
                    assertEquals(variety.name(), !shedding && rules.fruit().ripening().allows(climate, window),
                                 rules.canRipen(climate, window));
                }
            }
        }
    }

    @Test
    public void pitayasGrowOnWateredSand() {
        for (PlantVariety variety : EnumSet.of(PlantVariety.RED_PITAYA, PlantVariety.YELLOW_PITAYA)) {
            final PitayaRules rules = (PitayaRules) variety.getRules();
            assertEquals(14, rules.wateringDays());
            assertEquals(7, rules.production().wateringDays());
            assertEquals(variety == PlantVariety.RED_PITAYA ? 270 : 425, rules.growthDays());
            assertEquals(variety == PlantVariety.RED_PITAYA ? 5 : 3, rules.maxHarvests());
            assertTrue(rules.accepts(Material.SAND));
            assertTrue(rules.accepts(Material.RED_SAND));
            assertFalse(rules.accepts(Material.FARMLAND));
            assertTrue(rules.growingSeason().allows(Climate.HOT, SeasonWindow.EARLY_SPRING));
            assertFalse(rules.growingSeason().allows(Climate.TEMPERATE, SeasonWindow.EARLY_SPRING));
            assertFalse(rules.canGrow(Climate.HOT, SeasonWindow.HIGH_WINTER));
            assertFalse(rules.allowsLight(0, 15));
            assertTrue(rules.allowsLight(15, 0));
            assertTrue(rules.perennial());
            assertTrue(rules.doesRegrow());
        }
    }

    @Test
    public void onlyWarpalBerriesRegrowOnEndStone() {
        final Farming farming = new Farming(null);
        farming.registerBlocks(new BlockRegistry());
        final CropBlock bush = farming.getCrop(PlantVariety.WARPAL_BERRY);
        final CropRules rules = bush.getRules();
        assertTrue(rules instanceof EndStoneRules);
        assertTrue(rules.accepts(Material.END_STONE));
        assertFalse(rules.accepts(Material.FARMLAND));
        assertEquals(new HarvestYield(1, 3), rules.yield());
        assertEquals(PlantModel.WARPAL_BERRIES_3, bush.getStages().get(bush.stageForAge(null, rules.growthDays())).model());
        final int afterHarvest = rules.growthDays() - rules.regrowthDays();
        assertEquals(PlantModel.WARPAL_BERRIES_1, bush.getStages().get(bush.stageForAge(null, afterHarvest)).model());
        final CropRules chorus = farming.getCrop(PlantVariety.ETHEREAL_CHORUS_FRUIT).getRules();
        assertTrue(chorus.accepts(Material.END_STONE));
        assertFalse(chorus.doesRegrow());
    }

    @Test
    public void spicyFigGrowsOnNyliumAndRegrowsFromItsThirdStage() {
        final Farming farming = new Farming(null);
        farming.registerBlocks(new BlockRegistry());
        final CropBlock fig = farming.getCrop(PlantVariety.SPICY_FIG);
        final CropRules rules = fig.getRules();
        assertTrue(rules.accepts(Material.CRIMSON_NYLIUM));
        assertTrue(rules.accepts(Material.WARPED_NYLIUM));
        assertFalse(rules.accepts(Material.FARMLAND));
        assertFalse(rules.accepts(Material.NETHERRACK));
        assertEquals(4, fig.getStages().size());
        assertEquals(PlantModel.SPICY_FIG_3, fig.getStages().get(fig.stageForAge(null, rules.growthDays())).model());
        final int afterHarvest = rules.growthDays() - rules.regrowthDays();
        assertEquals(PlantModel.SPICY_FIG_2, fig.getStages().get(fig.stageForAge(null, afterHarvest)).model());
        assertEquals(new HarvestYield(1, 1), rules.yield());
    }

    @Test
    public void treesHaveSaplingModelsAndCropsHaveGrowthStages() {
        final Map<PlantVariety, PlantModel> expected = Map.of(
            PlantVariety.BLUESHELL_BANANA, PlantModel.BLUESHELL_BANANA_SAPLING,
            PlantVariety.CAVENDISH_BANANA, PlantModel.CAVENDISH_BANANA_SAPLING,
            PlantVariety.EUREKA_LEMON, PlantModel.EUREKA_LEMON_SAPLING,
            PlantVariety.GIANT_COCONUT, PlantModel.GIANT_COCONUT_SAPLING,
            PlantVariety.PLANTAIN, PlantModel.PLAINTAIN_0,
            PlantVariety.SIMCA_PLUM, PlantModel.SIMCA_PLUM_SAPLING);
        for (PlantVariety variety : PlantVariety.values()) {
            if (variety.getRules() instanceof FruitTreeRules) {
                assertTrue(variety.getCropModels().isEmpty());
            } else {
                assertTrue(variety.getSaplingModels().isEmpty());
                if (variety.getRules() instanceof CropRules) {
                    assertTrue(variety.name(), variety.getCropModels().size() > 1);
                }
            }
        }
        expected.forEach((variety, model) -> assertTrue(variety.getSaplingModels().contains(model)));
    }

    @Test
    public void seasonWindowsAdvanceInOrderAndWrap() {
        final Instant start = Instant.parse("2025-01-01T11:00:00Z");
        final SeasonCycle cycle = new SeasonCycle(start);
        SeasonCycle.Window current = cycle.current(start);
        for (SeasonWindow window : SeasonWindow.values()) {
            assertEquals(window, current.season());
            final long days = Duration.between(current.startsAt(), current.endsAt()).toDays();
            assertTrue(days == 2 || days == 3);
            assertEquals(window, cycle.current(current.endsAt().minusMillis(1)).season());
            final Instant boundary = current.endsAt();
            current = cycle.current(boundary);
            assertEquals(boundary, current.startsAt());
        }
        assertEquals(SeasonWindow.EARLY_SPRING, current.season());
    }

    @Test
    public void manualSeasonStartsFreshAndRecordsElapsedWindows() {
        final Instant start = Instant.parse("2025-01-01T11:00:00Z");
        final SeasonCycle cycle = new SeasonCycle(start);
        final Instant winter = start.plusSeconds(60);
        final Instant spring = winter.plusSeconds(30);
        assertEquals(SeasonWindow.HIGH_WINTER, cycle.set(SeasonWindow.HIGH_WINTER, winter).season());
        assertEquals(SeasonWindow.HIGH_WINTER, cycle.current(spring).season());
        assertFalse(cycle.endedAfter(start, spring, w -> w.getSeason() == Season.WINTER));
        cycle.set(SeasonWindow.EARLY_SPRING, spring);
        assertTrue(cycle.endedAfter(start, spring, w -> w.getSeason() == Season.WINTER));
        assertFalse(cycle.endedAfter(spring, spring, w -> w.getSeason() == Season.WINTER));
    }

    @Test
    public void tomatoesGainOneWindowOnEachSideInHotClimates() {
        final FarmlandRules rules = (FarmlandRules) PlantVariety.HEIRLOOM_TOMATO.getRules();
        assertEquals("Late Spring – Late Summer", rules.growingSeason().describe());
        assertEquals("High Spring – Early Fall", rules.growingSeason().describe(Climate.HOT));
        assertEquals(SeasonWindow.LATE_SPRING, rules.growingSeason().next(Climate.COOL, SeasonWindow.EARLY_WINTER));
        assertEquals(SeasonWindow.HIGH_SPRING, rules.growingSeason().next(Climate.HOT, SeasonWindow.EARLY_WINTER));
        assertTrue(rules.canGrow(Climate.COOL, SeasonWindow.LATE_SPRING));
        assertFalse(rules.canGrow(Climate.COOL, SeasonWindow.HIGH_SPRING));
        assertTrue(rules.canGrow(Climate.HOT, SeasonWindow.HIGH_SPRING));
        assertTrue(rules.canGrow(Climate.HOT, SeasonWindow.EARLY_FALL));
        assertFalse(rules.canGrow(Climate.HOT, SeasonWindow.HIGH_FALL));
    }

    @Test
    public void mushroomsLimitBothLightSourcesIndependently() {
        final Map<PlantVariety, Integer> limits = Map.of(
            PlantVariety.PORTOBELLO_MUSHROOM, 7,
            PlantVariety.FLY_AGARIC_MUSHROOM, 5,
            PlantVariety.MOREL_MUSHROOM, 3);
        limits.forEach((variety, limit) -> {
                final MushroomRules rules = (MushroomRules) variety.getRules();
                assertTrue(rules.allowsLight(0, 0));
                assertTrue(rules.allowsLight(limit, limit));
                assertFalse(rules.allowsLight(limit + 1, 0));
                assertFalse(rules.allowsLight(0, limit + 1));
                assertEquals(4, variety.getCropModels().size());
            });
    }

    @Test
    public void potatoesUseTheSameSeasonForPlantingAndGrowth() {
        final FarmlandRules rules = (FarmlandRules) PlantVariety.RUSSET_POTATO.getRules();
        assertTrue(rules.growingSeason().allows(Climate.TEMPERATE, SeasonWindow.HIGH_FALL));
        assertTrue(rules.canGrow(Climate.TEMPERATE, SeasonWindow.HIGH_FALL));
        assertFalse(rules.canGrow(Climate.TEMPERATE, SeasonWindow.LATE_FALL));
        assertFalse(rules.canGrow(Climate.HOT, SeasonWindow.HIGH_FALL));
    }

    @Test
    public void everyVarietyDescribesPlantingBeforeRegistration() {
        for (final PlantVariety variety : PlantVariety.values()) {
            final Component name = Component.text(variety.getDisplayName());
            final PlantLore lore = new PlantLore(name);
            variety.getRules().addLore(lore);
            final int size = lore.lines().size();
            assertTrue(variety.name(), size > 2);
            variety.getFruiting().addLore(lore);
            assertSame(name, lore.lines().getFirst());
            assertTrue(variety.name(), lore.lines().size() >= size);
        }
    }

    @Test
    public void eachVarietyHasItsOwnBehavior() {
        final Farming farming = new Farming(null);
        farming.registerBlocks(new BlockRegistry());
        final Set<PlantBehavior> plants = new HashSet<>();
        for (final PlantVariety variety : PlantVariety.values()) {
            final PlantBehavior plant = farming.getPlant(variety);
            assertTrue(variety.name(), plant != null && plants.add(plant));
            assertEquals(variety.name(), variety.getRules() instanceof SeasonalCropRules
                         || variety.getRules() instanceof SeaweedRules
                         || variety.getRules() instanceof FruitTreeRules, plant.needsSeason());
        }
    }

    @Test
    public void eachImplementedTreeVarietyRegistersItsOwnTree() {
        final Farming farming = new Farming(null);
        farming.registerBlocks(new BlockRegistry());
        final Set<FruitTree> trees = new HashSet<>();
        for (PlantVariety variety : PlantVariety.values()) {
            final FruitTree tree = farming.getFruitTree(variety);
            final boolean implemented = switch (variety.getCropGroup()) {
            case APPLE, CHERRY, PLUM, LEMON, ORANGE, AVOCADO, OLIVE, COCONUT, BANANA, COCOA, KIWI -> true;
            default -> false;
            };
            assertEquals(implemented, tree != null);
            if (tree != null) assertTrue(trees.add(tree));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void maturityMustFollowTheFirstLog() {
        new TreeGrowthRules(PlantRulePresets.APPLE_TREE.growingSeason(), TreeGrowthRules.FIRST_LOG_DAY);
    }

    @Test
    public void fruitCapacityIncreasesWithSunlitLeaves() {
        final FruitTreeRules rules = (FruitTreeRules) PlantVariety.HONEYCRISP_APPLE.getRules();
        assertEquals(1, rules.fruit().capacity(7));
        assertEquals(2, rules.fruit().capacity(8));
        assertEquals(6, rules.fruit().capacity(40));
    }

    @Test
    public void catalogIsIndependentOfPluginStartup() {
        final Set<CropGroup> groups = EnumSet.noneOf(CropGroup.class);
        for (PlantVariety variety : PlantVariety.values()) {
            groups.add(variety.getCropGroup());
            assertSame(variety, PlantVariety.ofPlantingItem(variety.getPlantingItem()));
            // Items must work without this package. Farming adds the behavior.
            assertSame(PlainItem.class, variety.getPlantingItem().mytemClass);
            assertSame(PlainItem.class, variety.getHarvestItem().mytemClass);
        }
        assertEquals(EnumSet.allOf(CropGroup.class), groups);
        final FruitTreeRules rules = (FruitTreeRules) PlantVariety.HONEYCRISP_APPLE.getRules();
        assertEquals(180, rules.tree().structuralGrowthDays());
        assertEquals(1095, rules.tree().bearingAgeDays());
        assertSame(PlantVariety.DENT_CORN, PlantVariety.ofPlantingItem(Mytems.DENT_CORN_SEEDS));
        assertEquals(PlantModel.DENT_CORN_2, PlantVariety.DENT_CORN.getCropModels().get(2));
    }

    @Test
    public void temperatureUsesReadableBands() {
        assertEquals(Climate.COOL, Climate.ofTemperature(-0.2));
        assertEquals(Climate.TEMPERATE, Climate.ofTemperature(0.8));
        assertEquals(Climate.HOT, Climate.ofTemperature(1.0));
    }
}
