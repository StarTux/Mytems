package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.crop.CropLifetime;
import com.cavetale.mytems.farming.crop.CropProductionRules;
import com.cavetale.mytems.farming.crop.DragonbloomRules;
import com.cavetale.mytems.farming.crop.EndStoneRules;
import com.cavetale.mytems.farming.crop.FarmlandRules;
import com.cavetale.mytems.farming.crop.GlowrootRules;
import com.cavetale.mytems.farming.crop.MushroomRules;
import com.cavetale.mytems.farming.crop.NetherWartRules;
import com.cavetale.mytems.farming.crop.PitayaRules;
import com.cavetale.mytems.farming.crop.SpicyFigRules;
import com.cavetale.mytems.farming.season.GrowingSeason;
import com.cavetale.mytems.farming.tree.FruitProductionRules;
import com.cavetale.mytems.farming.tree.FruitTreeProfile;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import com.cavetale.mytems.farming.tree.LeafShedding;
import com.cavetale.mytems.farming.tree.TreeGrowthRules;
import static com.cavetale.mytems.farming.Climate.*;
import static com.cavetale.mytems.farming.crop.CropLifetime.*;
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
        new GrowingSeason(EARLY_SPRING, LATE_WINTER, TEMPERATE), 7, 3, 10,
        new CropProductionRules(new GrowingSeason(EARLY_SPRING, LATE_WINTER, TEMPERATE), 8, 2, 3),
        ANNUAL, new HarvestYield(2, 4));

    static final MushroomRules FLY_AGARIC_MUSHROOM = new MushroomRules(
        new GrowingSeason(EARLY_SUMMER, EARLY_WINTER, COOL), 5, 5, 16,
        new CropProductionRules(new GrowingSeason(LATE_SUMMER, EARLY_WINTER, COOL), 8, 3, 3),
        PERENNIAL, new HarvestYield(2, 4));

    static final MushroomRules MOREL_MUSHROOM = new MushroomRules(
        new GrowingSeason(EARLY_SPRING, LATE_SPRING, COOL), 3, 5, 40,
        new CropProductionRules(new GrowingSeason(EARLY_SPRING, LATE_SPRING, COOL), 15, 2, 2),
        PERENNIAL, new HarvestYield(2, 4));

    static final FarmlandRules RED_GARDEN_BEET = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, HIGH_FALL, COOL), 3,
        60, new HarvestYield(1, 1));

    static final FarmlandRules SUGAR_BEET = new FarmlandRules(
        new GrowingSeason(HIGH_SPRING, LATE_FALL, TEMPERATE), 7,
        180, new HarvestYield(1, 1));

    static final FarmlandRules CABBAGE = FarmlandRules.repeating(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, COOL), 4,
        100, 35, 2, ANNUAL, new HarvestYield(1, 1));

    static final FarmlandRules IMPERATOR_CARROT = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, HIGH_FALL, COOL), 4,
        75, new HarvestYield(1, 1));

    static final FarmlandRules PURPLE_CARROT = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, HIGH_FALL, COOL), 4,
        70, new HarvestYield(1, 1));

    static final FarmlandRules GARLIC = new FarmlandRules(
        new GrowingSeason(HIGH_FALL, HIGH_SUMMER, TEMPERATE), 7,
        260, new HarvestYield(1, 1));

    static final FarmlandRules LEEK = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, HIGH_FALL, COOL), 7,
        100, new HarvestYield(1, 1));

    static final FarmlandRules LETTUCE = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, HIGH_FALL, COOL), 2,
        70, new HarvestYield(1, 1));

    static final FarmlandRules ONION = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, EARLY_FALL, TEMPERATE), 5,
        110, new HarvestYield(1, 1));

    static final FarmlandRules PARSNIP = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, COOL), 7,
        105, new HarvestYield(1, 1));

    static final FarmlandRules PINEAPPLE = new FarmlandRules(
        new GrowingSeason(HIGH_SPRING, HIGH_FALL, HOT), 10, 365,
        new CropProductionRules(new GrowingSeason(LATE_SPRING, HIGH_FALL, HOT), 150, 7, 1),
        new CropLifetime(2), new HarvestYield(1, 1));

    static final FarmlandRules RED_POTATO = new FarmlandRules(
        new GrowingSeason(HIGH_SPRING, HIGH_SUMMER, TEMPERATE), 3,
        70, new HarvestYield(6, 10));

    static final FarmlandRules RUSSET_POTATO = new FarmlandRules(
        new GrowingSeason(HIGH_SPRING, EARLY_FALL, TEMPERATE), 3,
        120, new HarvestYield(6, 10));

    static final FarmlandRules SWEET_POTATO = new FarmlandRules(
        new GrowingSeason(LATE_SPRING, EARLY_FALL, HOT), 7,
        100, new HarvestYield(3, 5));

    static final FarmlandRules RADISH = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, COOL), 3,
        25, new HarvestYield(1, 1));

    static final FarmlandRules SWEET_CORN = new FarmlandRules(
        new GrowingSeason(LATE_SPRING, LATE_SUMMER, HOT), 4,
        80, new HarvestYield(1, 2));

    static final FarmlandRules DENT_CORN = new FarmlandRules(
        new GrowingSeason(LATE_SPRING, HIGH_FALL, HOT), 4,
        115, new HarvestYield(1, 1));

    static final FarmlandRules BLUE_POPCORN = new FarmlandRules(
        new GrowingSeason(LATE_SPRING, HIGH_FALL, HOT), 4,
        125, new HarvestYield(3, 4));

    static final FarmlandRules OAT = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, HIGH_SUMMER, COOL), 6,
        88, new HarvestYield(1, 1));

    static final FarmlandRules WHEAT = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_SUMMER, TEMPERATE), 7,
        95, new HarvestYield(1, 1));

    static final FarmlandRules PUMPKIN = new FarmlandRules(
        new GrowingSeason(LATE_SPRING, HIGH_FALL, HOT), 7,
        100, new HarvestYield(4, 5));

    static final FarmlandRules SQUASH = FarmlandRules.repeating(
        new GrowingSeason(LATE_SPRING, LATE_SUMMER, HOT), 4,
        55, 3, 8, ANNUAL, new HarvestYield(1, 2));

    static final FarmlandRules CANTALOUPE = new FarmlandRules(
        new GrowingSeason(EARLY_SUMMER, EARLY_FALL, HOT), 5,
        85, new HarvestYield(3, 4));

    static final FarmlandRules WATERMELON = new FarmlandRules(
        new GrowingSeason(EARLY_SUMMER, EARLY_FALL, HOT), 7,
        90, new HarvestYield(2, 3));

    static final FarmlandRules HONEYDEW = new FarmlandRules(
        new GrowingSeason(EARLY_SUMMER, EARLY_FALL, HOT), 7,
        90, new HarvestYield(3, 4));

    static final FarmlandRules RICE = new FarmlandRules(
        new GrowingSeason(LATE_SPRING, EARLY_FALL, HOT), 2,
        115, new HarvestYield(1, 1));


    static final FarmlandRules CUCUMBER = FarmlandRules.repeating(
        new GrowingSeason(LATE_SPRING, LATE_SUMMER, HOT), 3,
        60, 5, 5, ANNUAL, new HarvestYield(2, 3));

    static final FarmlandRules FALSE_PICKLE = FarmlandRules.repeating(
        new GrowingSeason(EARLY_SPRING, LATE_SUMMER, HOT), 1,
        24, 6, CropProductionRules.UNLIMITED, ANNUAL, new HarvestYield(2, 4));

    static final PitayaRules RED_PITAYA = new PitayaRules(
        new GrowingSeason(HIGH_SPRING, HIGH_FALL, HOT), 14, 205,
        new CropProductionRules(new GrowingSeason(LATE_SPRING, EARLY_FALL, HOT), 65, 7, 5),
        new CropLifetime(19), new HarvestYield(2, 3));

    static final PitayaRules YELLOW_PITAYA = new PitayaRules(
        new GrowingSeason(HIGH_SPRING, HIGH_FALL, HOT), 14, 300,
        new CropProductionRules(new GrowingSeason(LATE_SPRING, EARLY_FALL, HOT), 125, 7, 3),
        new CropLifetime(19), new HarvestYield(2, 3));

    static final FarmlandRules CONCORD_GRAPE = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, TEMPERATE), 7, 630,
        new CropProductionRules(new GrowingSeason(LATE_SUMMER, HIGH_FALL, TEMPERATE), 100, 0, 1),
        new CropLifetime(24), new HarvestYield(16, 24));

    static final FarmlandRules WHITE_GRAPE = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, TEMPERATE), 7, 630,
        new CropProductionRules(new GrowingSeason(HIGH_SUMMER, EARLY_FALL, TEMPERATE), 75, 0, 1),
        new CropLifetime(24), new HarvestYield(16, 24));

    static final FarmlandRules CANDY_GRAPE = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, TEMPERATE), 7, 630,
        new CropProductionRules(new GrowingSeason(LATE_SUMMER, HIGH_FALL, TEMPERATE), 25, 0, 4),
        new CropLifetime(24), new HarvestYield(4, 6));

    static final FarmlandRules BLACKBERRY = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, TEMPERATE), 5, 351,
        new CropProductionRules(new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, TEMPERATE), 14, 10, 6),
        new CropLifetime(7), new HarvestYield(6, 10));

    static final FarmlandRules BLUEBERRY = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, COOL), 4, 716,
        new CropProductionRules(new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, COOL), 14, 7, 6),
        new CropLifetime(29), new HarvestYield(4, 6));

    static final FarmlandRules COFFEE = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, HOT), 7, 1080,
        new CropProductionRules(new GrowingSeason(LATE_SUMMER, LATE_FALL, HOT), 15, 7, 3),
        new CropLifetime(19), new HarvestYield(10, 15));

    static final FarmlandRules EGGPLANT = FarmlandRules.repeating(
        new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, HOT), 4,
        110, 10, 5, ANNUAL, new HarvestYield(1, 1));

    static final FarmlandRules GOOSEBERRY = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, COOL), 5, 1085,
        new CropProductionRules(new GrowingSeason(LATE_SPRING, EARLY_SUMMER, COOL), 10, 10, 4),
        new CropLifetime(14), new HarvestYield(8, 12));

    static final FarmlandRules PEPPER = FarmlandRules.repeating(
        new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, HOT), 4,
        125, 7, 6, ANNUAL, new HarvestYield(3, 5));

    static final FarmlandRules PIRI_PEPPER = FarmlandRules.repeating(
        new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, HOT), 4,
        165, 7, 8, ANNUAL, new HarvestYield(5, 8));

    static final FarmlandRules BELL_PEPPER = FarmlandRules.repeating(
        new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, HOT), 4,
        115, 14, 4, ANNUAL, new HarvestYield(1, 2));

    static final FarmlandRules RASPBERRY = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, TEMPERATE), 4, 140,
        new CropProductionRules(new GrowingSeason(HIGH_SUMMER, HIGH_FALL, TEMPERATE), 10, 7, 6),
        new CropLifetime(9), new HarvestYield(6, 10));

    static final FarmlandRules STRAWBERRY = new FarmlandRules(
        new GrowingSeason(HIGH_FALL, EARLY_SUMMER, TEMPERATE), 3, 173,
        new CropProductionRules(new GrowingSeason(EARLY_SPRING, EARLY_SUMMER, TEMPERATE), 7, 3, 6),
        new CropLifetime(3), new HarvestYield(3, 5));

    static final FarmlandRules TEA = new FarmlandRules(
        new GrowingSeason(EARLY_SPRING, LATE_FALL, TEMPERATE), 5, 526,
        new CropProductionRules(new GrowingSeason(HIGH_SPRING, EARLY_FALL, TEMPERATE), 14, 5, 12),
        new CropLifetime(29), new HarvestYield(6, 10));

    static final FarmlandRules TOMATO = FarmlandRules.repeating(
        new GrowingSeason(LATE_SPRING, LATE_SUMMER, HOT), 5,
        120, 7, 6, ANNUAL, new HarvestYield(1, 2));

    static final TreeGrowthRules APPLE_TREE = new TreeGrowthRules(
        new GrowingSeason(HIGH_SPRING, HIGH_FALL, TEMPERATE), 180, 1095, LeafShedding.DECIDUOUS);
    static final FruitTreeRules HONEYCRISP_APPLE = new FruitTreeRules(FruitTreeProfile.OAK, APPLE_TREE,
        new FruitProductionRules(new GrowingSeason(EARLY_FALL, EARLY_FALL, TEMPERATE), 8));
    static final FruitTreeRules RED_DELICIOUS_APPLE = new FruitTreeRules(FruitTreeProfile.OAK, APPLE_TREE,
        new FruitProductionRules(new GrowingSeason(EARLY_FALL, HIGH_FALL, TEMPERATE), 8));
    static final FruitTreeRules GRANNY_SMITH_APPLE = new FruitTreeRules(FruitTreeProfile.OAK, APPLE_TREE,
        new FruitProductionRules(new GrowingSeason(HIGH_FALL, HIGH_FALL, TEMPERATE), 8));

    static final FruitTreeRules AVOCADO = new FruitTreeRules(FruitTreeProfile.AVOCADO,
        new TreeGrowthRules(new GrowingSeason(HIGH_SPRING, EARLY_FALL, HOT), 270, 1095),
        new FruitProductionRules(new GrowingSeason(LATE_WINTER, HIGH_SUMMER, HOT), 8));

    static final TreeGrowthRules KIWI_ARBOR = new TreeGrowthRules(
        new GrowingSeason(HIGH_SPRING, HIGH_FALL, TEMPERATE), 120, 1095, LeafShedding.DECIDUOUS);
    static final FruitTreeRules KIWI = new FruitTreeRules(FruitTreeProfile.ARBOR, KIWI_ARBOR,
        new FruitProductionRules(new GrowingSeason(HIGH_FALL, HIGH_FALL, TEMPERATE), 8));
    static final FruitTreeRules GOLD_KIWI = new FruitTreeRules(FruitTreeProfile.ARBOR, KIWI_ARBOR,
        new FruitProductionRules(new GrowingSeason(EARLY_FALL, EARLY_FALL, TEMPERATE), 8));

    static final GrowingSeason TROPICAL = new GrowingSeason(EARLY_SPRING, EARLY_WINTER, HOT);
    static final GrowingSeason BANANA_SEASON = new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, HOT);
    static final FruitTreeRules BANANA = new FruitTreeRules(FruitTreeProfile.BANANA,
        new TreeGrowthRules(TROPICAL, 120, 365),
        new FruitProductionRules(BANANA_SEASON, 8, 3));
    static final FruitTreeRules BLUESHELL_BANANA = new FruitTreeRules(FruitTreeProfile.BANANA,
        new TreeGrowthRules(BANANA_SEASON, 120), BANANA.fruit());

    static final TreeGrowthRules SWEET_CHERRY_TREE = new TreeGrowthRules(
        new GrowingSeason(HIGH_SPRING, HIGH_FALL, TEMPERATE), 180, 1460, LeafShedding.DECIDUOUS);
    static final FruitTreeRules QUEEN_ANNE_CHERRY = new FruitTreeRules(FruitTreeProfile.CHERRY, SWEET_CHERRY_TREE,
        new FruitProductionRules(new GrowingSeason(EARLY_SUMMER, EARLY_SUMMER, TEMPERATE), 8));
    static final FruitTreeRules BLACK_CHERRY = new FruitTreeRules(FruitTreeProfile.CHERRY, SWEET_CHERRY_TREE,
        new FruitProductionRules(new GrowingSeason(EARLY_SUMMER, HIGH_SUMMER, TEMPERATE), 8));
    static final FruitTreeRules MORELLO_CHERRY = new FruitTreeRules(FruitTreeProfile.CHERRY,
        new TreeGrowthRules(new GrowingSeason(HIGH_SPRING, HIGH_FALL, COOL), 180, 1095, LeafShedding.DECIDUOUS),
        new FruitProductionRules(new GrowingSeason(HIGH_SUMMER, LATE_SUMMER, COOL), 8));

    static final FruitTreeRules DWARF_COCONUT = new FruitTreeRules(FruitTreeProfile.DWARF_PALM,
        new TreeGrowthRules(TROPICAL, 365, 1460),
        new FruitProductionRules(TROPICAL, 8));

    static final FruitTreeRules GIANT_COCONUT = new FruitTreeRules(FruitTreeProfile.GIANT_PALM,
        new TreeGrowthRules(TROPICAL, 365, 3285), DWARF_COCONUT.fruit());

    static final FruitTreeRules LEMON = new FruitTreeRules(FruitTreeProfile.CITRUS,
        new TreeGrowthRules(new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, HOT), 180, 1095),
        new FruitProductionRules(new GrowingSeason(LATE_WINTER, EARLY_SUMMER, HOT), 8));

    static final FruitTreeRules OLIVE = new FruitTreeRules(FruitTreeProfile.OLIVE,
        new TreeGrowthRules(new GrowingSeason(EARLY_SUMMER, EARLY_FALL, HOT), 270, 1095),
        new FruitProductionRules(new GrowingSeason(HIGH_FALL, EARLY_WINTER, HOT), 8));

    static final FruitTreeRules ORANGE = new FruitTreeRules(FruitTreeProfile.CITRUS,
        new TreeGrowthRules(new GrowingSeason(EARLY_SUMMER, LATE_SUMMER, HOT), 180, 1460),
        new FruitProductionRules(new GrowingSeason(LATE_FALL, HIGH_WINTER, HOT), 8));

    static final FruitTreeRules PLUM = new FruitTreeRules(FruitTreeProfile.PLUM,
        new TreeGrowthRules(new GrowingSeason(HIGH_SPRING, HIGH_FALL, TEMPERATE), 180, 1095, LeafShedding.DECIDUOUS),
        new FruitProductionRules(new GrowingSeason(HIGH_SUMMER, LATE_SUMMER, TEMPERATE), 8));

    static final FruitTreeRules FORASTERO_COCOA = new FruitTreeRules(FruitTreeProfile.COCOA,
        new TreeGrowthRules(TROPICAL, 365, 1095),
        new FruitProductionRules(new GrowingSeason(HIGH_FALL, EARLY_SPRING, HOT), 8));
    static final FruitTreeRules CRIOLLO_COCOA = new FruitTreeRules(FruitTreeProfile.COCOA,
        new TreeGrowthRules(TROPICAL, 365, 1825), FORASTERO_COCOA.fruit());

    private PlantRulePresets() { }
}
