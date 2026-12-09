package com.cavetale.mytems.farming;

import com.cavetale.mytems.Mytems;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public final class FarmingTest {
    @Test
    public void treesHaveSaplingModelsAndFarmlandHasGrowthStages() {
        final Map<PlantVariety, PlantModel> expected = Map.of(
            PlantVariety.BLUESHELL_BANANA, PlantModel.BLUESHELL_BANANA_SAPLING,
            PlantVariety.CAVENDISH_BANANA, PlantModel.CAVENDISH_BANANA_SAPLING,
            PlantVariety.EUREKA_LEMON, PlantModel.EUREKA_LEMON_SAPLING,
            PlantVariety.GIANT_COCONUT, PlantModel.GIANT_COCONUT_SAPLING,
            PlantVariety.SIMCA_PLUM, PlantModel.SIMCA_PLUM_SAPLING);
        for (PlantVariety variety : PlantVariety.values()) {
            if (variety.getRules() instanceof FruitTreeRules) {
                assertTrue(variety.getFarmlandModels().isEmpty());
            } else {
                assertTrue(variety.getSaplingModels().isEmpty());
            }
        }
        expected.forEach((variety, model) -> assertTrue(variety.getSaplingModels().contains(model)));
    }

    @Test
    public void seasonsOverlapAtMondayMidnightUtcMinusEleven() {
        final Instant summer = Instant.parse("2025-01-06T11:00:00Z");
        assertEquals(Season.SPRING, Season.getCurrentSeason(summer.minusMillis(1)));
        assertEquals(Set.of(SeasonWindow.LATE_SPRING), SeasonWindow.active(summer.minusMillis(1)));
        assertEquals(Season.SUMMER, Season.getCurrentSeason(summer));
        assertEquals(Set.of(SeasonWindow.EARLY_SUMMER, SeasonWindow.LATE_SPRING), SeasonWindow.active(summer));
        assertEquals(Set.of(SeasonWindow.HIGH_SUMMER), SeasonWindow.active(Instant.parse("2025-01-08T11:00:00Z")));
        assertEquals(Season.WINTER, Season.getCurrentSeason(Instant.parse("2024-12-30T10:59:59Z")));
    }

    @Test
    public void tomatoesHaveDifferentPlantingWindowsByClimate() {
        final FarmlandRules rules = (FarmlandRules) PlantVariety.HEIRLOOM_TOMATO.getRules();
        final Instant spring = Instant.parse("2024-12-30T11:00:00Z");
        assertTrue(rules.planting().allows(Climate.HOT, spring));
        assertFalse(rules.planting().allows(Climate.TEMPERATE, spring));
        final Instant lateSpring = Instant.parse("2025-01-04T11:00:00Z");
        assertTrue(rules.planting().allows(Climate.HOT, lateSpring));
        assertTrue(rules.planting().allows(Climate.TEMPERATE, lateSpring));
        final Instant highSummer = Instant.parse("2025-01-08T11:00:00Z");
        assertFalse(rules.planting().allows(Climate.HOT, highSummer));
        assertTrue(rules.planting().allows(Climate.TEMPERATE, highSummer));
        assertTrue(rules.canGrow(Climate.TEMPERATE, highSummer));
        assertTrue(rules.canGrow(Climate.HOT, highSummer));
        final Instant lateSummer = Instant.parse("2025-01-11T11:00:00Z");
        assertFalse(rules.canGrow(Climate.HOT, lateSummer));
        assertTrue(rules.canGrow(Climate.TEMPERATE, lateSummer));
    }

    @Test
    public void establishedCropsHaveTimeBeforeTheOffSeason() {
        final FarmlandRules rules = (FarmlandRules) PlantVariety.RUSSET_POTATO.getRules();
        final Instant highSummer = Instant.parse("2025-01-08T11:00:00Z");
        assertFalse(rules.planting().allows(Climate.TEMPERATE, highSummer));
        assertTrue(rules.canGrow(Climate.TEMPERATE, highSummer));
        final Instant lateSummer = Instant.parse("2025-01-11T11:00:00Z");
        assertFalse(rules.canGrow(Climate.TEMPERATE, lateSummer));
        assertFalse(rules.stayedInGrowthWindow(Climate.TEMPERATE, highSummer, lateSummer));
        final Instant nextSpring = Instant.parse("2025-01-27T11:00:00Z");
        assertTrue(rules.canGrow(Climate.TEMPERATE, nextSpring));
        assertFalse(rules.stayedInGrowthWindow(Climate.TEMPERATE, highSummer, nextSpring));
    }

    @Test
    public void catalogIsIndependentOfPluginStartup() {
        final Set<CropGroup> groups = EnumSet.noneOf(CropGroup.class);
        for (PlantVariety variety : PlantVariety.values()) {
            groups.add(variety.getCropGroup());
            assertSame(variety, PlantVariety.ofPlantingItem(variety.getPlantingItem()));
        }
        assertEquals(EnumSet.allOf(CropGroup.class), groups);
        final FruitTreeRules rules = (FruitTreeRules) PlantVariety.HONEYCRISP_APPLE.getRules();
        assertEquals(180, rules.tree().maturationDays());
        assertEquals(30, rules.fruit().ripeningDays());
        assertSame(PlantVariety.DENT_CORN, PlantVariety.ofPlantingItem(Mytems.DENT_CORN_SEEDS));
        assertEquals(PlantModel.DENT_CORN_2, PlantVariety.DENT_CORN.getFarmlandModels().get(2));
    }

    @Test
    public void temperatureUsesReadableBands() {
        assertEquals(Climate.COOL, Climate.ofTemperature(-0.2));
        assertEquals(Climate.TEMPERATE, Climate.ofTemperature(0.8));
        assertEquals(Climate.HOT, Climate.ofTemperature(1.0));
    }
}
