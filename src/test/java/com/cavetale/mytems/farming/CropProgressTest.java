package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.crop.CropLifetime;
import com.cavetale.mytems.farming.crop.CropPhase;
import com.cavetale.mytems.farming.crop.CropProductionRules;
import com.cavetale.mytems.farming.crop.CropProgress;
import com.cavetale.mytems.farming.crop.CropRules;
import com.cavetale.mytems.farming.crop.FarmlandRules;
import com.cavetale.mytems.farming.season.GrowingSeason;
import java.time.Instant;
import org.junit.Test;
import static com.cavetale.mytems.farming.Climate.*;
import static com.cavetale.mytems.farming.season.SeasonWindow.*;
import static org.junit.Assert.*;

public final class CropProgressTest {
    @Test
    public void firstHarvestIncludesProduction() {
        for (final PlantVariety variety : PlantVariety.values()) {
            if (!(variety.getRules() instanceof CropRules rules)) continue;
            final CropProgress crop = new CropProgress(rules, FarmingTestData.tag());
            for (int day = 0; day < rules.growthDays(); day += 1) {
                assertFalse(variety.name(), crop.ripe());
                crop.advance();
            }
            assertTrue(variety.name(), crop.ripe());
            assertEquals(rules.maturityDays(), crop.age());
            assertEquals(rules.regrowthDays(), crop.fruitAge());
            assertEquals(rules.doesRegrow(), crop.survivesHarvest());
        }
    }

    @Test
    public void portobelloBedEndsAfterThreeFlushes() {
        final CropProgress crop = new CropProgress(PlantRulePresets.PORTOBELLO_MUSHROOM, FarmingTestData.tag());
        assertEquals(3, crop.wateringDays(crop.phase(TEMPERATE, HIGH_WINTER)));
        advance(crop, 10);
        for (int pick = 1; pick <= 3; pick += 1) {
            assertEquals(2, crop.wateringDays(crop.phase(TEMPERATE, HIGH_WINTER)));
            advance(crop, 8);
            assertTrue(crop.ripe());
            assertEquals(pick < 3, crop.survivesHarvest());
            if (pick < 3) crop.harvest();
        }
    }

    @Test
    public void morelsReturnEachSpring() {
        final CropProgress crop = new CropProgress(PlantRulePresets.MOREL_MUSHROOM, FarmingTestData.tag());
        advance(crop, 40);
        for (int pick = 0; pick < 2; pick += 1) {
            advance(crop, 15);
            assertTrue(crop.ripe());
            assertTrue(crop.survivesHarvest());
            crop.harvest();
        }
        assertEquals(CropPhase.EXHAUSTED, crop.phase(TEMPERATE, HIGH_SPRING));
        crop.enterDormancy();
        assertEquals(CropPhase.FRUITING, crop.phase(TEMPERATE, EARLY_SPRING));
    }

    @Test
    public void flyAgaricWaitsForLateSummer() {
        final CropProgress crop = new CropProgress(PlantRulePresets.FLY_AGARIC_MUSHROOM, FarmingTestData.tag());
        assertEquals(5, crop.wateringDays(crop.phase(TEMPERATE, EARLY_SUMMER)));
        advance(crop, 16);
        assertEquals(CropPhase.MATURE, crop.phase(TEMPERATE, HIGH_SUMMER));
        assertEquals(CropPhase.FRUITING, crop.phase(COOL, HIGH_SUMMER));
        assertEquals(3, crop.wateringDays(crop.phase(TEMPERATE, LATE_SUMMER)));
        assertEquals(CropPhase.FRUITING, crop.phase(TEMPERATE, EARLY_WINTER));
        assertEquals(CropPhase.DORMANT, crop.phase(TEMPERATE, HIGH_WINTER));
    }

    @Test
    public void tomatoKeepsMaturityUntilFinalPick() {
        final CropProgress crop = new CropProgress(PlantRulePresets.TOMATO, FarmingTestData.tag());
        advance(crop, 113);
        for (int pick = 1; pick <= 6; pick += 1) {
            assertEquals(113, crop.age());
            assertEquals(CropPhase.FRUITING, crop.phase(TEMPERATE, HIGH_SUMMER));
            advance(crop, 7);
            assertTrue(crop.ripe());
            assertEquals(pick < 6, crop.survivesHarvest());
            if (pick < 6) crop.harvest();
        }
        crop.enterDormancy();
        assertEquals(0, crop.age());
        assertEquals(0, crop.harvests());
    }

    @Test
    public void blueberryRestsBetweenSeasons() {
        final CropProgress crop = new CropProgress(PlantRulePresets.BLUEBERRY, FarmingTestData.tag());
        assertEquals(4, crop.wateringDays(crop.phase(TEMPERATE, HIGH_SPRING)));
        advance(crop, 716);
        assertEquals(CropPhase.MATURE, crop.phase(TEMPERATE, HIGH_SPRING));
        assertEquals(0, crop.wateringDays(crop.phase(TEMPERATE, HIGH_SPRING)));
        assertEquals(CropPhase.FRUITING, crop.phase(COOL, LATE_SPRING));
        for (int i = 0; i < 6; i += 1) {
            assertEquals(7, crop.wateringDays(crop.phase(TEMPERATE, HIGH_SUMMER)));
            advance(crop, 14);
            assertEquals(CropPhase.RIPE, crop.phase(TEMPERATE, HIGH_SUMMER));
            assertTrue(crop.survivesHarvest());
            crop.harvest();
        }
        assertEquals(CropPhase.EXHAUSTED, crop.phase(TEMPERATE, HIGH_SUMMER));
        assertEquals(0, crop.wateringDays(crop.phase(TEMPERATE, HIGH_SUMMER)));
        assertEquals(CropPhase.DORMANT, crop.phase(TEMPERATE, HIGH_WINTER));
        crop.enterDormancy();
        assertEquals(0, crop.harvests());
        assertEquals(716, crop.age());
        assertEquals(CropPhase.FRUITING, crop.phase(TEMPERATE, EARLY_SUMMER));
    }

    @Test
    public void strawberriesOverwinterAndFruitInSpring() {
        final FarmlandRules rules = PlantRulePresets.STRAWBERRY;
        final CropProgress crop = new CropProgress(rules, FarmingTestData.tag());
        assertEquals(CropPhase.GROWING, crop.phase(COOL, HIGH_FALL));
        assertEquals(CropPhase.GROWING, crop.phase(COOL, HIGH_WINTER));
        assertEquals(CropPhase.DORMANT, crop.phase(COOL, HIGH_SUMMER));
        // Even the favorite climate needs an off-season to age the plant and reset its picks.
        assertEquals(CropPhase.DORMANT, crop.phase(TEMPERATE, LATE_SUMMER));
        advance(crop, 173);
        assertEquals(CropPhase.MATURE, crop.phase(COOL, HIGH_WINTER));
        assertEquals(0, crop.wateringDays(crop.phase(COOL, HIGH_WINTER)));
        for (int i = 0; i < 6; i += 1) {
            assertEquals(CropPhase.FRUITING, crop.phase(COOL, EARLY_SPRING));
            advance(crop, 7);
            assertTrue(crop.survivesHarvest());
            crop.harvest();
        }
        assertEquals(CropPhase.EXHAUSTED, crop.phase(COOL, EARLY_SUMMER));
        crop.enterDormancy();
        assertEquals(173, crop.age());
        assertEquals(CropPhase.MATURE, crop.phase(COOL, HIGH_FALL));
        assertEquals(CropPhase.FRUITING, crop.phase(COOL, EARLY_SPRING));
        assertTrue(rules.lifetime().canSurviveDormancy(2));
        assertFalse(rules.lifetime().canSurviveDormancy(3));
    }

    @Test
    public void endOfProductionDiscardsUnpickedFruitAndPartialDays() {
        final CropProgress crop = new CropProgress(PlantRulePresets.BLACKBERRY, FarmingTestData.tag());
        advance(crop, 365);
        crop.harvest();
        for (final int days : new int[] {7, 14}) {
            advance(crop, days);
            FarmingKeys.GROWTH_START.setInstant(crop.tag(), Instant.now());
            assertEquals(CropPhase.MATURE, crop.phase(HOT, HIGH_FALL));
            crop.clearFruit();
            assertFalse(FarmingKeys.GROWTH_START.has(crop.tag()));
            assertEquals(0, crop.fruitAge());
            assertEquals(1, crop.harvests());
            assertTrue(crop.mature());
        }
    }

    @Test
    public void grapevinesStopDrinkingAndSurviveTheirOnlyPick() {
        for (final PlantVariety variety : new PlantVariety[] {PlantVariety.CONCORD_GRAPE, PlantVariety.WHITE_GRAPE}) {
            final FarmlandRules rules = (FarmlandRules) variety.getRules();
            final CropProgress crop = new CropProgress(rules, FarmingTestData.tag());
            assertEquals(7, crop.wateringDays(crop.phase(TEMPERATE, EARLY_SPRING)));
            advance(crop, 630);
            for (int year = 0; year < 2; year += 1) {
                assertEquals(CropPhase.FRUITING, crop.phase(TEMPERATE, LATE_SUMMER));
                assertEquals(0, crop.wateringDays(crop.phase(TEMPERATE, LATE_SUMMER)));
                advance(crop, variety == PlantVariety.CONCORD_GRAPE ? 100 : 75);
                assertTrue(crop.ripe());
                assertTrue(crop.survivesHarvest());
                crop.harvest();
                assertEquals(CropPhase.EXHAUSTED, crop.phase(TEMPERATE, LATE_SUMMER));
                crop.enterDormancy();
                assertEquals(630, crop.age());
            }
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void climateBonusCannotExtendProductionOutsideGrowth() {
        final GrowingSeason season = new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, COOL);
        final GrowingSeason fruit = new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, HOT);
        new FarmlandRules(season, 3, 5, new CropProductionRules(fruit, 2, 0, 3),
                          CropLifetime.PERENNIAL, new HarvestYield(1, 1));
    }

    private void advance(final CropProgress crop, final int days) {
        for (int day = 0; day < days; day += 1) crop.advance();
    }
}
