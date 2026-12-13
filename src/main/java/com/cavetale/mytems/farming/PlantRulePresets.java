package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.crop.CropLifetime;
import com.cavetale.mytems.farming.crop.DragonbloomRules;
import com.cavetale.mytems.farming.crop.EndStoneRules;
import com.cavetale.mytems.farming.crop.FarmlandRules;
import com.cavetale.mytems.farming.crop.GlowrootRules;
import com.cavetale.mytems.farming.crop.MushroomRules;
import com.cavetale.mytems.farming.crop.NetherWartRules;
import com.cavetale.mytems.farming.crop.PitayaRules;
import com.cavetale.mytems.farming.crop.SpicyFigRules;
import com.cavetale.mytems.farming.crop.WateringNeed;
import com.cavetale.mytems.farming.season.SeasonSchedule;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.tree.FruitProductionRules;
import com.cavetale.mytems.farming.tree.FruitTreeProfile;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import com.cavetale.mytems.farming.tree.TreeGrowthRules;
import java.util.Map;
import java.util.Set;
import static com.cavetale.mytems.farming.Climate.*;
import static com.cavetale.mytems.farming.crop.CropLifetime.*;
import static com.cavetale.mytems.farming.season.Season.*;
import static com.cavetale.mytems.farming.season.SeasonWindow.*;

/** Shared growing rules selected explicitly by each variety. */
final class PlantRulePresets {
    static final SpicyFigRules SPICY_FIG = new SpicyFigRules(36, 12, new HarvestYield(1, 1));
    static final EndStoneRules ETHEREAL_CHORUS_FRUIT = new EndStoneRules(42, 0, new HarvestYield(2, 4));
    static final EndStoneRules WARPAL_BERRY = new EndStoneRules(30, 14, new HarvestYield(1, 3));
    static final DragonbloomRules MIDNIGHT_DRAGONBLOOM = new DragonbloomRules(84, 12, new HarvestYield(1, 2));

    static final GlowrootRules GLOWROOT = new GlowrootRules(30, 12, new HarvestYield(2, 4));

    static final NetherWartRules ASHEN_NETHER_WART = new NetherWartRules(NetherWartRules.Habitat.BASALT_DELTAS, 24, new HarvestYield(2, 4));
    static final NetherWartRules GLOOMROT_NETHER_WART = new NetherWartRules(NetherWartRules.Habitat.HOT_OVERWORLD, 24, new HarvestYield(2, 4));
    static final NetherWartRules INFERNAL_NETHER_WART = new NetherWartRules(NetherWartRules.Habitat.NETHER, 24, new HarvestYield(2, 4));

    static final MushroomRules PORTOBELLO_MUSHROOM = new MushroomRules(
        SeasonSchedule.of(Set.of(TEMPERATE, HOT), SPRING, SUMMER, FALL, WINTER), 7, 18, 6, new HarvestYield(2, 4));

    static final MushroomRules FLY_AGARIC_MUSHROOM = new MushroomRules(
        SeasonSchedule.of(Set.of(COOL, TEMPERATE), SUMMER, FALL), 5, 24, 8, new HarvestYield(2, 4));

    static final MushroomRules MOREL_MUSHROOM = new MushroomRules(
        SeasonSchedule.of(Set.of(COOL, TEMPERATE), SPRING), 3, 30, 10, new HarvestYield(2, 4));

    static final FarmlandRules BEET = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 21, 0, ANNUAL, new HarvestYield(3, 5));

    static final FarmlandRules CABBAGE = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 28, 7, new CropLifetime(1, 0), new HarvestYield(1, 1));

    static final FarmlandRules CARROT = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 21, 0, ANNUAL, new HarvestYield(3, 6));

    static final FarmlandRules GARLIC = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 30, 0, ANNUAL, new HarvestYield(4, 8));

    static final FarmlandRules LEEK = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 35, 0, ANNUAL, new HarvestYield(1, 1));

    static final FarmlandRules LETTUCE = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 14, 0, ANNUAL, new HarvestYield(1, 1));

    static final FarmlandRules ONION = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 28, 0, ANNUAL, new HarvestYield(3, 5));

    static final FarmlandRules PARSNIP = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 30, 0, ANNUAL, new HarvestYield(2, 4));

    static final FarmlandRules PINEAPPLE = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 90, 30, PERENNIAL, new HarvestYield(1, 1));

    static final FarmlandRules POTATO = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SPRING),
        SeasonSchedule.growth(SPRING), WateringNeed.MODERATE, 28, 0, ANNUAL, new HarvestYield(3, 6));

    static final FarmlandRules RADISH = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.THIRSTY, 14, 0, ANNUAL, new HarvestYield(3, 5));

    static final FarmlandRules CORN = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 30, 0, ANNUAL, new HarvestYield(2, 4));

    static final FarmlandRules OAT = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.MODERATE, 28, 0, ANNUAL, new HarvestYield(5, 10));

    static final FarmlandRules WHEAT = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SPRING, FALL),
        SeasonSchedule.growth(SPRING, FALL), WateringNeed.MODERATE, 28, 0, ANNUAL, new HarvestYield(5, 10));

    static final FarmlandRules PUMPKIN = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, HOT), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.HARDY, 45, 0, ANNUAL, new HarvestYield(1, 1));

    static final FarmlandRules SQUASH = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, HOT), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 35, 0, ANNUAL, new HarvestYield(2, 4));

    static final FarmlandRules MELON = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 35, 0, ANNUAL, new HarvestYield(1, 1));

    static final FarmlandRules HONEYDEW = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 35, 0, ANNUAL, new HarvestYield(1, 1));

    static final FarmlandRules RICE = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.THIRSTY, 30, 0, ANNUAL, new HarvestYield(10, 15));


    static final FarmlandRules CUCUMBER = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, HOT), SPRING, SUMMER),
        SeasonSchedule.growth(SPRING, SUMMER), WateringNeed.THIRSTY, 24, 6, new CropLifetime(1, 0), new HarvestYield(2, 4));

    static final FarmlandRules FALSE_PICKLE = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, HOT), SPRING, SUMMER),
        SeasonSchedule.growth(SPRING, SUMMER), WateringNeed.THIRSTY, 24, 6, ANNUAL, new HarvestYield(2, 4));

    static final PitayaRules PITAYA = new PitayaRules(
        SeasonSchedule.of(Set.of(HOT), SPRING, SUMMER),
        SeasonSchedule.growth(SPRING, SUMMER), 84, 12, new HarvestYield(1, 3));

    static final FarmlandRules GRAPE = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, HOT), SPRING),
        SeasonSchedule.of(Set.of(Climate.values()), SPRING, SUMMER, FALL), WateringNeed.MODERATE, 48, 12, PERENNIAL, new HarvestYield(3, 5));

    static final FarmlandRules BLACKBERRY = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 30, 14, PERENNIAL, new HarvestYield(5, 10));

    static final FarmlandRules BLUEBERRY = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 90, 14, PERENNIAL, new HarvestYield(5, 10));

    static final FarmlandRules COFFEE = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.HARDY, 180, 30, PERENNIAL, new HarvestYield(10, 15));

    static final FarmlandRules EGGPLANT = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 35, 10, new CropLifetime(UNLIMITED, 0, Set.of(HOT)), new HarvestYield(2, 4));

    static final FarmlandRules GOOSEBERRY = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE, COOL), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 30, 14, PERENNIAL, new HarvestYield(5, 10));

    static final FarmlandRules PEPPER = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 30, 10, new CropLifetime(UNLIMITED, 0, Set.of(TEMPERATE, HOT)), new HarvestYield(3, 6));

    static final FarmlandRules PIRI_PEPPER = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 30, 10, new CropLifetime(UNLIMITED, 0, Set.of(TEMPERATE)), new HarvestYield(3, 6));

    static final FarmlandRules BELL_PEPPER = new FarmlandRules(
        SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 30, 10, new CropLifetime(UNLIMITED, 0, Set.of(HOT)), new HarvestYield(3, 6));

    static final FarmlandRules RASPBERRY = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SUMMER),
        SeasonSchedule.growth(SUMMER), WateringNeed.MODERATE, 30, 14, PERENNIAL, new HarvestYield(5, 10));

    static final FarmlandRules STRAWBERRY = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SPRING, SUMMER),
        SeasonSchedule.growth(SPRING, SUMMER), WateringNeed.MODERATE, 30, 7, PERENNIAL, new HarvestYield(3, 8));

    static final FarmlandRules TEA = new FarmlandRules(
        SeasonSchedule.of(Set.of(TEMPERATE), SPRING, SUMMER),
        SeasonSchedule.growth(SPRING, SUMMER), WateringNeed.HARDY, 180, 30, PERENNIAL, new HarvestYield(10, 10));

    static final FarmlandRules TOMATO = new FarmlandRules(
        new SeasonSchedule(Map.of(
            TEMPERATE, Set.of(LATE_SPRING, EARLY_SUMMER, HIGH_SUMMER, LATE_SUMMER),
            HOT, Set.of(EARLY_SPRING, HIGH_SPRING, LATE_SPRING, EARLY_SUMMER))),
        new SeasonSchedule(Map.of(
            COOL, SeasonWindow.growthWindows(SPRING, SUMMER),
            TEMPERATE, SeasonWindow.growthWindows(SPRING, SUMMER),
            HOT, SeasonWindow.growthWindows(SPRING))),
        WateringNeed.MODERATE, 30, 14, PERENNIAL, new HarvestYield(3, 6));

    static final FruitTreeRules APPLE = new FruitTreeRules(FruitTreeProfile.OAK,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, SUMMER, FALL), 180),
        new FruitProductionRules(SeasonSchedule.of(Set.of(TEMPERATE, COOL), SPRING, FALL), 8));

    static final FruitTreeRules AVOCADO = new FruitTreeRules(FruitTreeProfile.AVOCADO,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(HOT), SUMMER), 270),
        new FruitProductionRules(SeasonSchedule.of(Set.of(HOT), SUMMER), 8));

    static final FruitTreeRules KIWI = new FruitTreeRules(FruitTreeProfile.ARBOR,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(TEMPERATE, HOT), SPRING, SUMMER, FALL), 120),
        new FruitProductionRules(SeasonSchedule.of(Set.of(TEMPERATE, HOT), SUMMER, FALL), 8));

    static final FruitTreeRules BANANA = new FruitTreeRules(FruitTreeProfile.BANANA,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(HOT), SUMMER), 120),
        new FruitProductionRules(SeasonSchedule.of(Set.of(HOT), SUMMER), 8, 3));

    static final FruitTreeRules CHERRY = new FruitTreeRules(FruitTreeProfile.CHERRY,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(TEMPERATE), SPRING, SUMMER), 180),
        new FruitProductionRules(SeasonSchedule.of(Set.of(TEMPERATE), SPRING, SUMMER), 8));

    static final FruitTreeRules DWARF_COCONUT = new FruitTreeRules(FruitTreeProfile.DWARF_PALM,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(HOT), SUMMER), 365),
        new FruitProductionRules(SeasonSchedule.of(Set.of(HOT), SUMMER), 8));

    static final FruitTreeRules GIANT_COCONUT = new FruitTreeRules(FruitTreeProfile.GIANT_PALM,
        DWARF_COCONUT.tree(), DWARF_COCONUT.fruit());

    static final FruitTreeRules LEMON = new FruitTreeRules(FruitTreeProfile.CITRUS,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER), 180),
        new FruitProductionRules(SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER), 8));

    static final FruitTreeRules OLIVE = new FruitTreeRules(FruitTreeProfile.OLIVE,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER, FALL), 270),
        new FruitProductionRules(SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER, FALL), 8));

    static final FruitTreeRules ORANGE = new FruitTreeRules(FruitTreeProfile.CITRUS,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER), 180),
        new FruitProductionRules(SeasonSchedule.of(Set.of(HOT, TEMPERATE), SUMMER), 8));

    static final FruitTreeRules PLUM = new FruitTreeRules(FruitTreeProfile.PLUM,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(TEMPERATE), SUMMER), 180),
        new FruitProductionRules(SeasonSchedule.of(Set.of(TEMPERATE), SUMMER), 8));

    static final FruitTreeRules COCOA = new FruitTreeRules(FruitTreeProfile.COCOA,
        new TreeGrowthRules(SeasonSchedule.of(Set.of(HOT), SUMMER), 365),
        new FruitProductionRules(SeasonSchedule.of(Set.of(HOT), SUMMER), 8));

    private PlantRulePresets() { }
}
