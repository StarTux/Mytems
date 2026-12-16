package com.cavetale.mytems.farming;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.farming.crop.CropRules;
import com.cavetale.mytems.farming.fruiting.BlueshellBanana;
import com.cavetale.mytems.farming.fruiting.CandyGrape;
import com.cavetale.mytems.farming.fruiting.FruitingRequirement;
import com.cavetale.mytems.farming.fruiting.SunsetTea;
import com.cavetale.mytems.farming.fruiting.TurboCoffee;
import com.cavetale.mytems.farming.segment.GlowBerryRules;
import com.cavetale.mytems.farming.segment.SeaweedRules;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.Getter;
import static com.cavetale.core.util.CamelCase.toCamelCase;

/** The named varieties and their immutable item, growth, and rendering definitions. */
@Getter
public enum PlantVariety {
    ARABICA_COFFEE(CropGroup.COFFEE, Mytems.ARABICA_COFFEE_BEAN, Mytems.ARABICA_COFFEE_SEEDS, PlantRulePresets.COFFEE,
         PlantModel.ARABICA_COFFEE_0, PlantModel.ARABICA_COFFEE_1, PlantModel.ARABICA_COFFEE_2,
         PlantModel.ARABICA_COFFEE_3),
    ASHEN_NETHER_WART(CropGroup.NETHER_WART, Mytems.ASHEN_NETHER_WART, Mytems.ASHEN_NETHER_WART_SEEDS, PlantRulePresets.ASHEN_NETHER_WART,
         PlantModel.ASHEN_NETHER_WART_0, PlantModel.ASHEN_NETHER_WART_1,
         PlantModel.ASHEN_NETHER_WART_2, PlantModel.ASHEN_NETHER_WART_3),
    BLACKBERRY(CropGroup.BLACKBERRY, Mytems.BLACKBERRY, Mytems.BLACKBERRY_SEEDS, PlantRulePresets.BLACKBERRY,
         PlantModel.BLACKBERRY_0, PlantModel.BLACKBERRY_1, PlantModel.BLACKBERRY_2,
         PlantModel.BLACKBERRY_3),
    BLACK_CHERRY(CropGroup.CHERRY, Mytems.BLACK_CHERRIES, Mytems.BLACK_CHERRY_SEEDS, PlantRulePresets.BLACK_CHERRY),
    BLUESHELL_BANANA(CropGroup.BANANA, Mytems.BLUESHELL_BANANA, Mytems.BLUESHELL_BANANA_SEEDS, PlantRulePresets.BLUESHELL_BANANA, new BlueshellBanana(),
         PlantModel.BLUESHELL_BANANA_SAPLING),
    BLUE_POPCORN(CropGroup.CORN, Mytems.BLUE_POPCORN, Mytems.BLUE_POPCORN_SEEDS, PlantRulePresets.BLUE_POPCORN,
         PlantModel.BLUE_POPCORN_0, PlantModel.BLUE_POPCORN_1, PlantModel.BLUE_POPCORN_2,
         PlantModel.BLUE_POPCORN_3, PlantModel.BLUE_POPCORN_4, PlantModel.BLUE_POPCORN_5),
    BRIGHT_GLOW_BERRY(CropGroup.GLOW_BERRY, Mytems.BRIGHT_GLOW_BERRIES, Mytems.BRIGHT_GLOW_BERRY_SEEDS, GlowBerryRules.BRIGHT),
    CAMAROSA_STRAWBERRY(CropGroup.STRAWBERRY, Mytems.CAMAROSA_STRAWBERRY, Mytems.CAMAROSA_STRAWBERRY_SEEDS, PlantRulePresets.STRAWBERRY,
         PlantModel.CAMAROSA_STRAWBERRY_0, PlantModel.CAMAROSA_STRAWBERRY_1, PlantModel.CAMAROSA_STRAWBERRY_2,
         PlantModel.CAMAROSA_STRAWBERRY_3),
    CAMELIA_TEA(CropGroup.TEA, Mytems.CAMELIA_TEA_LEAVES, Mytems.CAMELIA_TEA_SEEDS, PlantRulePresets.TEA,
         PlantModel.CAMELIA_TEA_0, PlantModel.CAMELIA_TEA_1, PlantModel.CAMELIA_TEA_2,
         PlantModel.CAMELIA_TEA_3),
    CANDY_GRAPE(CropGroup.GRAPE, Mytems.CANDY_GRAPES, Mytems.CANDY_GRAPE_SEEDS, PlantRulePresets.CANDY_GRAPE, new CandyGrape(),
         PlantModel.CANDY_GRAPE_1, PlantModel.CANDY_GRAPE_2, PlantModel.CANDY_GRAPE_3,
         PlantModel.CANDY_GRAPE_4, PlantModel.CANDY_GRAPE_5),
    CANTALOUPE(CropGroup.MELON, Mytems.CANTALOUPE, Mytems.CANTALOUPE_SEEDS, PlantRulePresets.CANTALOUPE,
         PlantModel.CANTALOUPE_0, PlantModel.CANTALOUPE_1, PlantModel.CANTALOUPE_2,
         PlantModel.CANTALOUPE_3),
    CAVENDISH_BANANA(CropGroup.BANANA, Mytems.CAVENDISH_BANANA, Mytems.CAVENDISH_BANANA_SEEDS, PlantRulePresets.BANANA,
         PlantModel.CAVENDISH_BANANA_SAPLING),
    CHERRY_BELLE_RADISH(CropGroup.RADISH, Mytems.CHERRY_BELLE_RADISH, Mytems.CHERRY_BELLE_RADISH_SEEDS, PlantRulePresets.RADISH,
         PlantModel.RADISH_0, PlantModel.RADISH_1, PlantModel.RADISH_2,
         PlantModel.RADISH_3),
    COMMON_OAT(CropGroup.OAT, Mytems.COMMON_OAT, Mytems.COMMON_OAT_SEEDS, PlantRulePresets.OAT,
         PlantModel.COMMON_OAT_0, PlantModel.COMMON_OAT_1, PlantModel.COMMON_OAT_2,
         PlantModel.COMMON_OAT_3, PlantModel.COMMON_OAT_4, PlantModel.COMMON_OAT_5,
         PlantModel.COMMON_OAT_6, PlantModel.COMMON_OAT_7),
    CONCORD_GRAPE(CropGroup.GRAPE, Mytems.CONCORD_GRAPES, Mytems.CONCORD_GRAPE_SEEDS, PlantRulePresets.CONCORD_GRAPE,
         PlantModel.CONCORD_GRAPE_1, PlantModel.CONCORD_GRAPE_2, PlantModel.CONCORD_GRAPE_3,
         PlantModel.CONCORD_GRAPE_4, PlantModel.CONCORD_GRAPE_5),
    CRIOLLO_COCOA(CropGroup.COCOA, Mytems.CRIOLLO_COCOA, Mytems.CRIOLLO_COCOA_SEEDS, PlantRulePresets.CRIOLLO_COCOA),
    DENT_CORN(CropGroup.CORN, Mytems.DENT_CORN, Mytems.DENT_CORN_SEEDS, PlantRulePresets.DENT_CORN,
         PlantModel.DENT_CORN_0, PlantModel.DENT_CORN_1, PlantModel.DENT_CORN_2,
         PlantModel.DENT_CORN_3, PlantModel.DENT_CORN_4, PlantModel.DENT_CORN_5),
    DWARF_COCONUT(CropGroup.COCONUT, Mytems.DWARF_COCONUT, Mytems.DWARF_COCONUT_SEEDS, PlantRulePresets.DWARF_COCONUT),
    ETHEREAL_CHORUS_FRUIT(CropGroup.CHORUS, Mytems.ETHEREAL_CHORUS_FRUIT, Mytems.ETHEREAL_CHORUS_FRUIT_SEEDS, PlantRulePresets.ETHEREAL_CHORUS_FRUIT,
         PlantModel.ETHEREAL_CHORUS_FRUIT_0, PlantModel.ETHEREAL_CHORUS_FRUIT_1,
         PlantModel.ETHEREAL_CHORUS_FRUIT_2, PlantModel.ETHEREAL_CHORUS_FRUIT_3,
         PlantModel.ETHEREAL_CHORUS_FRUIT_4, PlantModel.ETHEREAL_CHORUS_FRUIT_5,
         PlantModel.ETHEREAL_CHORUS_FRUIT_6, PlantModel.ETHEREAL_CHORUS_FRUIT_7),
    EUREKA_LEMON(CropGroup.LEMON, Mytems.EUREKA_LEMON, Mytems.EUREKA_LEMON_SEEDS, PlantRulePresets.LEMON,
         PlantModel.EUREKA_LEMON_SAPLING),
    FALSE_PICKLE(CropGroup.CUCUMBER, Mytems.FALSE_PICKLE, Mytems.FALSE_PICKLE_SEEDS, PlantRulePresets.FALSE_PICKLE,
         PlantModel.FALSE_PICKLE_0, PlantModel.FALSE_PICKLE_1, PlantModel.FALSE_PICKLE_2,
         PlantModel.FALSE_PICKLE_3),
    FLY_AGARIC_MUSHROOM(CropGroup.MUSHROOM, Mytems.FLY_AGARIC_MUSHROOM, Mytems.FLY_AGARIC_MUSHROOM_SPORES, PlantRulePresets.FLY_AGARIC_MUSHROOM,
         PlantModel.FLY_AGARIC_MUSHROOM_0, PlantModel.FLY_AGARIC_MUSHROOM_1,
         PlantModel.FLY_AGARIC_MUSHROOM_2, PlantModel.FLY_AGARIC_MUSHROOM_3),
    FORASTERO_COCOA(CropGroup.COCOA, Mytems.FORASTERO_COCOA, Mytems.FORASTERO_COCOA_SEEDS, PlantRulePresets.FORASTERO_COCOA),
    GARDEN_CUCUMBER(CropGroup.CUCUMBER, Mytems.GARDEN_CUCUMBER, Mytems.GARDEN_CUCUMBER_SEEDS, PlantRulePresets.CUCUMBER,
         PlantModel.GARDEN_CUCUMBER_0, PlantModel.GARDEN_CUCUMBER_1, PlantModel.GARDEN_CUCUMBER_2,
         PlantModel.GARDEN_CUCUMBER_3),
    GIANT_COCONUT(CropGroup.COCONUT, Mytems.GIANT_COCONUT, Mytems.GIANT_COCONUT_SEEDS, PlantRulePresets.GIANT_COCONUT,
         PlantModel.GIANT_COCONUT_SAPLING),
    GLOBE_EGGPLANT(CropGroup.EGGPLANT, Mytems.GLOBE_EGGPLANT, Mytems.GLOBE_EGGPLANT_SEEDS, PlantRulePresets.EGGPLANT,
         PlantModel.GLOBE_EGGPLANT_0, PlantModel.GLOBE_EGGPLANT_1, PlantModel.GLOBE_EGGPLANT_2,
         PlantModel.GLOBE_EGGPLANT_3, PlantModel.GLOBE_EGGPLANT_4, PlantModel.GLOBE_EGGPLANT_5,
         PlantModel.GLOBE_EGGPLANT_6, PlantModel.GLOBE_EGGPLANT_7),
    GLOOMROT_NETHER_WART(CropGroup.NETHER_WART, Mytems.GLOOMROT_NETHER_WART, Mytems.GLOOMROT_NETHER_WART_SEEDS, PlantRulePresets.GLOOMROT_NETHER_WART,
         PlantModel.GLOOMROT_NETHER_WART_0, PlantModel.GLOOMROT_NETHER_WART_1,
         PlantModel.GLOOMROT_NETHER_WART_2, PlantModel.GLOOMROT_NETHER_WART_3),
    GLOWROOT(CropGroup.GLOWROOT, Mytems.GLOWROOT, Mytems.GLOWROOT_SEEDS, PlantRulePresets.GLOWROOT,
         PlantModel.GLOWROOT_0, PlantModel.GLOWROOT_1, PlantModel.GLOWROOT_2,
         PlantModel.GLOWROOT_3, PlantModel.GLOWROOT_4, PlantModel.GLOWROOT_5),
    GOLD_KIWI(CropGroup.KIWI, Mytems.GOLD_KIWI, Mytems.GOLD_KIWI_SEEDS, PlantRulePresets.GOLD_KIWI, PlantModel.GOLD_KIWI_0),
    GOOSEBERRY(CropGroup.GOOSEBERRY, Mytems.GOOSEBERRY, Mytems.GOOSEBERRY_SEEDS, PlantRulePresets.GOOSEBERRY,
         PlantModel.GOOSEBERRY_0, PlantModel.GOOSEBERRY_1, PlantModel.GOOSEBERRY_3,
         PlantModel.GOOSEBERRY_4),
    GRANNY_SMITH_APPLE(CropGroup.APPLE, Mytems.GRANNY_SMITH_APPLE, Mytems.GRANNY_SMITH_APPLE_SEEDS, PlantRulePresets.GRANNY_SMITH_APPLE),
    GREEN_BELL_PEPPER(CropGroup.PEPPER, Mytems.GREEN_BELL_PEPPER, Mytems.GREEN_BELL_PEPPER_SEEDS, PlantRulePresets.BELL_PEPPER,
         PlantModel.GREEN_BELL_PEPPER_0, PlantModel.GREEN_BELL_PEPPER_1, PlantModel.GREEN_BELL_PEPPER_2,
         PlantModel.GREEN_BELL_PEPPER_3, PlantModel.GREEN_BELL_PEPPER_4, PlantModel.GREEN_BELL_PEPPER_5,
         PlantModel.GREEN_BELL_PEPPER_6, PlantModel.GREEN_BELL_PEPPER_7),
    GREEN_CABBAGE(CropGroup.CABBAGE, Mytems.GREEN_CABBAGE, Mytems.GREEN_CABBAGE_SEEDS, PlantRulePresets.CABBAGE,
         PlantModel.GREEN_CABBAGE_0, PlantModel.GREEN_CABBAGE_1, PlantModel.GREEN_CABBAGE_2,
         PlantModel.GREEN_CABBAGE_3, PlantModel.GREEN_CABBAGE_4, PlantModel.GREEN_CABBAGE_5),
    GREEN_SQUASH(CropGroup.SQUASH, Mytems.GREEN_SQUASH, Mytems.GREEN_SQUASH_SEEDS, PlantRulePresets.SQUASH,
         PlantModel.GREEN_SQUASH_0, PlantModel.GREEN_SQUASH_1, PlantModel.GREEN_SQUASH_2,
         PlantModel.GREEN_SQUASH_3, PlantModel.GREEN_SQUASH_4, PlantModel.GREEN_SQUASH_5,
         PlantModel.GREEN_SQUASH_6),
    HARD_WHEAT(CropGroup.WHEAT, Mytems.HARD_WHEAT, Mytems.HARD_WHEAT_SEEDS, PlantRulePresets.WHEAT,
         PlantModel.HARD_WHEAT_0, PlantModel.HARD_WHEAT_1, PlantModel.HARD_WHEAT_2,
         PlantModel.HARD_WHEAT_3, PlantModel.HARD_WHEAT_4, PlantModel.HARD_WHEAT_5,
         PlantModel.HARD_WHEAT_6, PlantModel.HARD_WHEAT_7),
    HASS_AVOCADO(CropGroup.AVOCADO, Mytems.HASS_AVOCADO, Mytems.HASS_AVOCADO_SEEDS, PlantRulePresets.AVOCADO),
    HEIRLOOM_TOMATO(CropGroup.TOMATO, Mytems.HEIRLOOM_TOMATO, Mytems.HEIRLOOM_TOMATO_SEEDS, PlantRulePresets.TOMATO,
         PlantModel.HEIRLOOM_TOMATO_0, PlantModel.HEIRLOOM_TOMATO_1, PlantModel.HEIRLOOM_TOMATO_2,
         PlantModel.HEIRLOOM_TOMATO_3, PlantModel.HEIRLOOM_TOMATO_4, PlantModel.HEIRLOOM_TOMATO_5,
         PlantModel.HEIRLOOM_TOMATO_6, PlantModel.HEIRLOOM_TOMATO_7),
    HERBAL_TEA(CropGroup.TEA, Mytems.HERBAL_TEA_LEAVES, Mytems.HERBAL_TEA_SEEDS, PlantRulePresets.TEA,
         PlantModel.HERBAL_TEA_0, PlantModel.HERBAL_TEA_1, PlantModel.HERBAL_TEA_2,
         PlantModel.HERBAL_TEA_3),
    HERITAGE_RASPBERRY(CropGroup.RASPBERRY, Mytems.HERITAGE_RASPBERRY, Mytems.HERITAGE_RASPBERRY_SEEDS, PlantRulePresets.RASPBERRY,
         PlantModel.HERITAGE_RASPBERRY_0, PlantModel.HERITAGE_RASPBERRY_1, PlantModel.HERITAGE_RASPBERRY_2,
         PlantModel.HERITAGE_RASPBERRY_3),
    HOLLOW_CROWN_PARSNIP(CropGroup.PARSNIP, Mytems.HOLLOW_CROWN_PARSNIP, Mytems.HOLLOW_CROWN_PARSNIP_SEEDS, PlantRulePresets.PARSNIP,
         PlantModel.HOLLOW_CROWN_PARSNIP_0, PlantModel.HOLLOW_CROWN_PARSNIP_1, PlantModel.HOLLOW_CROWN_PARSNIP_2,
         PlantModel.HOLLOW_CROWN_PARSNIP_3),
    HONEYCRISP_APPLE(CropGroup.APPLE, Mytems.HONEYCRISP_APPLE, Mytems.HONEYCRISP_APPLE_SEEDS, PlantRulePresets.HONEYCRISP_APPLE),
    HONEYDEW(CropGroup.HONEYDEW, Mytems.HONEYDEW, Mytems.HONEYDEW_SEEDS, PlantRulePresets.HONEYDEW,
         PlantModel.HONEYDEW_0, PlantModel.HONEYDEW_1, PlantModel.HONEYDEW_2,
         PlantModel.HONEYDEW_3),
    IMPERATOR_CARROT(CropGroup.CARROT, Mytems.IMPERATOR_CARROT, Mytems.IMPERATOR_CARROT_SEEDS, PlantRulePresets.IMPERATOR_CARROT,
         PlantModel.IMPERATOR_CARROT_0, PlantModel.IMPERATOR_CARROT_1, PlantModel.IMPERATOR_CARROT_2,
         PlantModel.IMPERATOR_CARROT_3),
    INFERNAL_NETHER_WART(CropGroup.NETHER_WART, Mytems.INFERNAL_NETHER_WART, Mytems.INFERNAL_NETHER_WART_SEEDS, PlantRulePresets.INFERNAL_NETHER_WART,
         PlantModel.INFERNAL_NETHER_WART_0, PlantModel.INFERNAL_NETHER_WART_1,
         PlantModel.INFERNAL_NETHER_WART_2, PlantModel.INFERNAL_NETHER_WART_3),
    JALAPENO_PEPPER(CropGroup.PEPPER, Mytems.JALAPENO_PEPPER, Mytems.JALAPENO_PEPPER_SEEDS, PlantRulePresets.PEPPER,
         PlantModel.JALAPENO_PEPPER_1, PlantModel.JALAPENO_PEPPER_2, PlantModel.JALAPENO_PEPPER_3),
    JASMINE_RICE(CropGroup.RICE, Mytems.JASMINE_RICE, Mytems.JASMINE_RICE_SEEDS, PlantRulePresets.RICE,
         PlantModel.JASMINE_RICE_0, PlantModel.JASMINE_RICE_1, PlantModel.JASMINE_RICE_2,
         PlantModel.JASMINE_RICE_3, PlantModel.JASMINE_RICE_4, PlantModel.JASMINE_RICE_5,
         PlantModel.JASMINE_RICE_6, PlantModel.JASMINE_RICE_7),
    KING_RICHARD_LEEK(CropGroup.LEEK, Mytems.KING_RICHARD_LEEK, Mytems.KING_RICHARD_LEEK_SEEDS, PlantRulePresets.LEEK,
         PlantModel.KING_RICHARD_LEEK_0, PlantModel.KING_RICHARD_LEEK_1, PlantModel.KING_RICHARD_LEEK_2,
         PlantModel.KING_RICHARD_LEEK_3),
    KIWI(CropGroup.KIWI, Mytems.KIWI, Mytems.KIWI_SEEDS, PlantRulePresets.KIWI, PlantModel.KIWI_0),
    MIDNIGHT_DRAGONBLOOM(CropGroup.DRAGONBLOOM, Mytems.MIDNIGHT_DRAGONBLOOM, Mytems.MIDNIGHT_DRAGONBLOOM_SEEDS, PlantRulePresets.MIDNIGHT_DRAGONBLOOM,
         PlantModel.MIDNIGHT_DRAGONBLOOM_0, PlantModel.MIDNIGHT_DRAGONBLOOM_1,
         PlantModel.MIDNIGHT_DRAGONBLOOM_2, PlantModel.MIDNIGHT_DRAGONBLOOM_3,
         PlantModel.MIDNIGHT_DRAGONBLOOM_4, PlantModel.MIDNIGHT_DRAGONBLOOM_5,
         PlantModel.MIDNIGHT_DRAGONBLOOM_6, PlantModel.MIDNIGHT_DRAGONBLOOM_7),
    MORELLO_CHERRY(CropGroup.CHERRY, Mytems.MORELLO_CHERRIES, Mytems.MORELLO_CHERRY_SEEDS, PlantRulePresets.MORELLO_CHERRY),
    MOREL_MUSHROOM(CropGroup.MUSHROOM, Mytems.MOREL_MUSHROOM, Mytems.MOREL_MUSHROOM_SPORES, PlantRulePresets.MOREL_MUSHROOM,
         PlantModel.MOREL_MUSHROOM_0, PlantModel.MOREL_MUSHROOM_1,
         PlantModel.MOREL_MUSHROOM_2, PlantModel.MOREL_MUSHROOM_3),
    NAVEL_ORANGE(CropGroup.ORANGE, Mytems.NAVEL_ORANGE, Mytems.NAVEL_ORANGE_SEEDS, PlantRulePresets.ORANGE),
    NORI(CropGroup.NORI, Mytems.NORI, Mytems.NORI_SEEDS, SeaweedRules.NORI),
    NORTHERN_BLUEBERRY(CropGroup.BLUEBERRY, Mytems.NORTHERN_BLUEBERRIES, Mytems.NORTHERN_BLUEBERRY_SEEDS, PlantRulePresets.BLUEBERRY,
         PlantModel.NORTHERN_BLUEBERRIES_0, PlantModel.NORTHERN_BLUEBERRIES_1, PlantModel.NORTHERN_BLUEBERRIES_2,
         PlantModel.NORTHERN_BLUEBERRIES_3),
    PICUAL_OLIVE(CropGroup.OLIVE, Mytems.PICUAL_OLIVE, Mytems.PICUAL_OLIVE_SEEDS, PlantRulePresets.OLIVE),
    PIRI_PEPPER(CropGroup.PEPPER, Mytems.PIRI_PEPPER, Mytems.PIRI_PEPPER_SEEDS, PlantRulePresets.PIRI_PEPPER,
         PlantModel.PIRI_PEPPER_1, PlantModel.PIRI_PEPPER_2, PlantModel.PIRI_PEPPER_3),
    PLANTAIN(CropGroup.BANANA, Mytems.PLANTAIN, Mytems.PLANTAIN_SEEDS, PlantRulePresets.BANANA,
         PlantModel.PLAINTAIN_0),
    PORTOBELLO_MUSHROOM(CropGroup.MUSHROOM, Mytems.PORTOBELLO_MUSHROOM, Mytems.PORTOBELLO_MUSHROOM_SPORES, PlantRulePresets.PORTOBELLO_MUSHROOM,
         PlantModel.PORTOBELLO_MUSHROOM_0, PlantModel.PORTOBELLO_MUSHROOM_1,
         PlantModel.PORTOBELLO_MUSHROOM_2, PlantModel.PORTOBELLO_MUSHROOM_3),
    PURPLE_CARROT(CropGroup.CARROT, Mytems.PURPLE_CARROT, Mytems.PURPLE_CARROT_SEEDS, PlantRulePresets.PURPLE_CARROT,
         PlantModel.PURPLE_CARROT0, PlantModel.PURPLE_CARROT1, PlantModel.PURPLE_CARROT2,
         PlantModel.PURPLE_CARROT3),
    QUEEN_ANNE_CHERRY(CropGroup.CHERRY, Mytems.QUEEN_ANNE_CHERRIES, Mytems.QUEEN_ANNE_CHERRY_SEEDS, PlantRulePresets.QUEEN_ANNE_CHERRY),
    QUEEN_PINEAPPLE(CropGroup.PINEAPPLE, Mytems.QUEEN_PINEAPPLE, Mytems.QUEEN_PINEAPPLE_SEEDS, PlantRulePresets.PINEAPPLE,
         PlantModel.QUEEN_PINEAPPLE_0, PlantModel.QUEEN_PINEAPPLE_1, PlantModel.QUEEN_PINEAPPLE_2,
         PlantModel.QUEEN_PINEAPPLE_3, PlantModel.QUEEN_PINEAPPLE_4, PlantModel.QUEEN_PINEAPPLE_5,
         PlantModel.QUEEN_PINEAPPLE_6, PlantModel.QUEEN_PINEAPPLE_7),
    RED_DELICIOUS_APPLE(CropGroup.APPLE, Mytems.RED_DELICIOUS_APPLE, Mytems.RED_DELICIOUS_APPLE_SEEDS, PlantRulePresets.RED_DELICIOUS_APPLE),
    RED_GARDEN_BEET(CropGroup.BEET, Mytems.RED_GARDEN_BEET, Mytems.RED_GARDEN_BEET_SEEDS, PlantRulePresets.RED_GARDEN_BEET,
         PlantModel.RED_GARDEN_BEET_0, PlantModel.RED_GARDEN_BEET_1, PlantModel.RED_GARDEN_BEET_2,
         PlantModel.RED_GARDEN_BEET_3),
    RED_PITAYA(CropGroup.PITAYA, Mytems.RED_PITAYA, Mytems.RED_PITAYA_SEEDS, PlantRulePresets.RED_PITAYA,
         PlantModel.RED_PITAYA_0, PlantModel.RED_PITAYA_1, PlantModel.RED_PITAYA_2,
         PlantModel.RED_PITAYA_3, PlantModel.RED_PITAYA_4, PlantModel.RED_PITAYA_5,
         PlantModel.RED_PITAYA_6, PlantModel.RED_PITAYA_7),
    RED_POTATO(CropGroup.POTATO, Mytems.RED_POTATO, Mytems.RED_POTATO_SEEDS, PlantRulePresets.RED_POTATO,
         PlantModel.RED_POTATO_0, PlantModel.RED_POTATO_1, PlantModel.RED_POTATO_2,
         PlantModel.RED_POTATO_3),
    ROMAINE_LETTUCE(CropGroup.LETTUCE, Mytems.ROMAINE_LETTUCE, Mytems.ROMAINE_LETTUCE_SEEDS, PlantRulePresets.LETTUCE,
         PlantModel.ROMAINE_LETTUCE_0, PlantModel.ROMAINE_LETTUCE_1, PlantModel.ROMAINE_LETTUCE_2,
         PlantModel.ROMAINE_LETTUCE_3, PlantModel.ROMAINE_LETTUCE_4, PlantModel.ROMAINE_LETTUCE_5),
    RUSSET_POTATO(CropGroup.POTATO, Mytems.RUSSET_POTATO, Mytems.RUSSET_POTATO_SEEDS, PlantRulePresets.RUSSET_POTATO,
         PlantModel.RUSSET_POTATO_0, PlantModel.RUSSET_POTATO_1, PlantModel.RUSSET_POTATO_2,
         PlantModel.RUSSET_POTATO_3),
    SILVERSKIN_GARLIC(CropGroup.GARLIC, Mytems.SILVERSKIN_GARLIC, Mytems.SILVERSKIN_GARLIC_SEEDS, PlantRulePresets.GARLIC,
         PlantModel.SILVERSKIN_GARLIC_0, PlantModel.SILVERSKIN_GARLIC_1, PlantModel.SILVERSKIN_GARLIC_2,
         PlantModel.SILVERSKIN_GARLIC_3),
    SIMCA_PLUM(CropGroup.PLUM, Mytems.SIMCA_PLUM, Mytems.SIMCA_PLUM_SEEDS, PlantRulePresets.PLUM,
         PlantModel.SIMCA_PLUM_SAPLING),
    SPICY_FIG(CropGroup.FIG, Mytems.SPICY_FIG, Mytems.SPICY_FIG_SEEDS, PlantRulePresets.SPICY_FIG,
         PlantModel.SPICY_FIG_0, PlantModel.SPICY_FIG_1, PlantModel.SPICY_FIG_2, PlantModel.SPICY_FIG_3),
    SUGAR_PIE_PUMPKIN(CropGroup.PUMPKIN, Mytems.SUGAR_PIE_PUMPKIN, Mytems.SUGAR_PIE_PUMPKIN_SEEDS, PlantRulePresets.PUMPKIN,
         PlantModel.SUGAR_PIE_PUMPKIN_0, PlantModel.SUGAR_PIE_PUMPKIN_1, PlantModel.SUGAR_PIE_PUMPKIN_2,
         PlantModel.SUGAR_PIE_PUMPKIN_3, PlantModel.SUGAR_PIE_PUMPKIN_4, PlantModel.SUGAR_PIE_PUMPKIN_5,
         PlantModel.SUGAR_PIE_PUMPKIN_6),
    SUNSET_TEA(CropGroup.TEA, Mytems.SUNSET_TEA_LEAVES, Mytems.SUNSET_TEA_SEEDS, PlantRulePresets.TEA, new SunsetTea(),
         PlantModel.SUNSET_TEA_0, PlantModel.SUNSET_TEA_1, PlantModel.SUNSET_TEA_2,
         PlantModel.SUNSET_TEA_3),
    SWEET_CORN(CropGroup.CORN, Mytems.SWEET_CORN, Mytems.SWEET_CORN_SEEDS, PlantRulePresets.SWEET_CORN,
         PlantModel.SWEET_CORN_0, PlantModel.SWEET_CORN_1, PlantModel.SWEET_CORN_2,
         PlantModel.SWEET_CORN_3, PlantModel.SWEET_CORN_4, PlantModel.SWEET_CORN_5),
    SWEET_POTATO(CropGroup.POTATO, Mytems.SWEET_POTATO, Mytems.SWEET_POTATO_SEEDS, PlantRulePresets.SWEET_POTATO,
         PlantModel.SWEET_POTATO_0, PlantModel.SWEET_POTATO_1, PlantModel.SWEET_POTATO_2,
         PlantModel.SWEET_POTATO_3),
    TURBO_COFFEE(CropGroup.COFFEE, Mytems.TURBO_COFFEE_BEAN, Mytems.TURBO_COFFEE_SEEDS, PlantRulePresets.COFFEE, new TurboCoffee(),
         PlantModel.TURBO_COFFEE_0, PlantModel.TURBO_COFFEE_1, PlantModel.TURBO_COFFEE_2,
         PlantModel.TURBO_COFFEE_3),
    WAKAME(CropGroup.WAKAME, Mytems.WAKAME, Mytems.WAKAME_SEEDS, SeaweedRules.WAKAME),
    WARPAL_BERRY(CropGroup.BERRY, Mytems.WARPAL_BERRIES, Mytems.WARPAL_BERRY_SEEDS, PlantRulePresets.WARPAL_BERRY,
         PlantModel.WARPAL_BERRIES_0, PlantModel.WARPAL_BERRIES_1, PlantModel.WARPAL_BERRIES_2,
         PlantModel.WARPAL_BERRIES_3),
    WATERMELON(CropGroup.MELON, Mytems.WATERMELON, Mytems.WATERMELON_SEEDS, PlantRulePresets.WATERMELON,
         PlantModel.WATERMELON_0, PlantModel.WATERMELON_1, PlantModel.WATERMELON_2,
         PlantModel.WATERMELON_3),
    WHITE_GRAPE(CropGroup.GRAPE, Mytems.WHITE_GRAPES, Mytems.WHITE_GRAPE_SEEDS, PlantRulePresets.WHITE_GRAPE,
         PlantModel.WHITE_GRAPE_1, PlantModel.WHITE_GRAPE_2, PlantModel.WHITE_GRAPE_3,
         PlantModel.WHITE_GRAPE_4, PlantModel.WHITE_GRAPE_5),
    YELLOW_ONION(CropGroup.ONION, Mytems.YELLOW_ONION, Mytems.YELLOW_ONION_SEEDS, PlantRulePresets.ONION,
         PlantModel.YELLOW_ONION_0, PlantModel.YELLOW_ONION_1, PlantModel.YELLOW_ONION_2,
         PlantModel.YELLOW_ONION_3),
    YELLOW_PITAYA(CropGroup.PITAYA, Mytems.YELLOW_PITAYA, Mytems.YELLOW_PITAYA_SEEDS, PlantRulePresets.YELLOW_PITAYA,
         PlantModel.YELLOW_PITAYA_0, PlantModel.YELLOW_PITAYA_1, PlantModel.YELLOW_PITAYA_2,
         PlantModel.YELLOW_PITAYA_3, PlantModel.YELLOW_PITAYA_4, PlantModel.YELLOW_PITAYA_5,
         PlantModel.YELLOW_PITAYA_6, PlantModel.YELLOW_PITAYA_7),
    YELLOW_SQUASH(CropGroup.SQUASH, Mytems.YELLOW_SQUASH, Mytems.YELLOW_SQUASH_SEEDS, PlantRulePresets.SQUASH,
         PlantModel.YELLOW_SQUASH_0, PlantModel.YELLOW_SQUASH_1, PlantModel.YELLOW_SQUASH_2,
         PlantModel.YELLOW_SQUASH_3, PlantModel.YELLOW_SQUASH_4, PlantModel.YELLOW_SQUASH_5,
         PlantModel.YELLOW_SQUASH_6),
    SUGAR_BEET(CropGroup.BEET, Mytems.SUGAR_BEET, Mytems.SUGAR_BEET_SEEDS, PlantRulePresets.SUGAR_BEET,
         PlantModel.SUGAR_BEET_0, PlantModel.SUGAR_BEET_1, PlantModel.SUGAR_BEET_2,
         PlantModel.SUGAR_BEET_3),
    ;

    private static final Map<Mytems, PlantVariety> BY_PLANTING_ITEM = new EnumMap<>(Mytems.class);

    static {
        for (PlantVariety variety : values()) {
            if (BY_PLANTING_ITEM.putIfAbsent(variety.plantingItem, variety) != null) {
                throw new IllegalStateException("Duplicate planting item: " + variety.plantingItem);
            }
        }
    }

    private final CropGroup cropGroup;
    private final Mytems harvestItem;
    private final Mytems plantingItem;
    private final PlantRules rules;
    private final FruitingRequirement fruiting;
    // The order of crop stages is stored in existing placements.
    private final List<PlantModel> cropModels;
    private final List<PlantModel> saplingModels;

    PlantVariety(final CropGroup cropGroup, final Mytems harvestItem, final Mytems plantingItem, final PlantRules rules,
                 final PlantModel... models) {
        this(cropGroup, harvestItem, plantingItem, rules, FruitingRequirement.NONE, models);
    }

    PlantVariety(final CropGroup cropGroup, final Mytems harvestItem, final Mytems plantingItem, final PlantRules rules,
                 final FruitingRequirement fruiting, final PlantModel... models) {
        this.fruiting = fruiting;
        this.cropGroup = cropGroup;
        this.harvestItem = harvestItem;
        this.plantingItem = plantingItem;
        this.rules = rules;
        this.cropModels = rules instanceof CropRules ? List.of(models) : List.of();
        this.saplingModels = rules instanceof FruitTreeRules ? List.of(models) : List.of();
        if (rules instanceof CropRules && cropModels.isEmpty()) throw new IllegalArgumentException("Missing crop models for " + name());
        if (rules == null) throw new IllegalArgumentException("Missing plant rules for " + name());
    }

    public static PlantVariety find(final String name) {
        try {
            return valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException iae) {
            return null;
        }
    }

    public static PlantVariety ofPlantingItem(final Mytems item) {
        return BY_PLANTING_ITEM.get(item);
    }

    public String getDisplayName() {
        return toCamelCase(" ", this);
    }
}
