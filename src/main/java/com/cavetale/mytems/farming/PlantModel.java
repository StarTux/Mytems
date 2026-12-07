package com.cavetale.mytems.farming;

import java.util.Locale;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.NamespacedKey;
import static com.cavetale.mytems.MytemsPlugin.namespacedKey;

/** Resource-pack models used by plant renderers. */
@Getter
@RequiredArgsConstructor
public enum PlantModel {
    KING_RICHARD_LEEK_0("king_richard_leek", Shape.X),
    KING_RICHARD_LEEK_1("king_richard_leek", Shape.X),
    KING_RICHARD_LEEK_2("king_richard_leek", Shape.X),
    KING_RICHARD_LEEK_3("king_richard_leek", Shape.X),

    BLUE_POPCORN_0("blue_popcorn", Shape.X),
    BLUE_POPCORN_1("blue_popcorn", Shape.X),
    BLUE_POPCORN_2("blue_popcorn", Shape.XTALL),
    BLUE_POPCORN_3("blue_popcorn", Shape.XTALL),
    BLUE_POPCORN_4("blue_popcorn", Shape.X3TALL),
    BLUE_POPCORN_5("blue_popcorn", Shape.X3TALL),

    ASHEN_NETHER_WART_0("ashen_nether_wart", Shape.X),
    ASHEN_NETHER_WART_1("ashen_nether_wart", Shape.X),
    ASHEN_NETHER_WART_2("ashen_nether_wart", Shape.X),
    ASHEN_NETHER_WART_3("ashen_nether_wart", Shape.X),

    GLOOMROT_NETHER_WART_0("gloomrot_nether_wart", Shape.X),
    GLOOMROT_NETHER_WART_1("gloomrot_nether_wart", Shape.X),
    GLOOMROT_NETHER_WART_2("gloomrot_nether_wart", Shape.X),
    GLOOMROT_NETHER_WART_3("gloomrot_nether_wart", Shape.X),

    INFERNAL_NETHER_WART_0("infernal_nether_wart", Shape.X),
    INFERNAL_NETHER_WART_1("infernal_nether_wart", Shape.X),
    INFERNAL_NETHER_WART_2("infernal_nether_wart", Shape.X),
    INFERNAL_NETHER_WART_3("infernal_nether_wart", Shape.X),

    GREEN_CABBAGE_0("green_cabbage", Shape.X),
    GREEN_CABBAGE_1("green_cabbage", Shape.X),
    GREEN_CABBAGE_2("green_cabbage", Shape.X),
    GREEN_CABBAGE_3("green_cabbage", Shape.X),
    GREEN_CABBAGE_4("green_cabbage", Shape.X),
    GREEN_CABBAGE_5("green_cabbage", Shape.X),

    YELLOW_PITAYA_0("yellow_pitaya", Shape.X),
    YELLOW_PITAYA_1("yellow_pitaya", Shape.X),
    YELLOW_PITAYA_2("yellow_pitaya", Shape.XTALL),
    YELLOW_PITAYA_3("yellow_pitaya", Shape.XTALL),
    YELLOW_PITAYA_4("yellow_pitaya", Shape.XTALL),
    YELLOW_PITAYA_5("yellow_pitaya", Shape.XTALL),
    YELLOW_PITAYA_6("yellow_pitaya", Shape.XTALL),
    YELLOW_PITAYA_7("yellow_pitaya", Shape.XTALL),

    CAMELIA_TEA_0("camelia_tea", Shape.X),
    CAMELIA_TEA_1("camelia_tea", Shape.X),
    CAMELIA_TEA_2("camelia_tea", Shape.X),
    CAMELIA_TEA_3("camelia_tea", Shape.X),

    CANTALOUPE_0("cantaloupe", Shape.X),
    CANTALOUPE_1("cantaloupe", Shape.X),
    CANTALOUPE_2("cantaloupe", Shape.X),
    CANTALOUPE_3("cantaloupe", Shape.X),

    RUSSET_POTATO_0("russet_potato", Shape.X),
    RUSSET_POTATO_1("russet_potato", Shape.X),
    RUSSET_POTATO_2("russet_potato", Shape.X),
    RUSSET_POTATO_3("russet_potato", Shape.X),

    SWEET_POTATO_0("sweet_potato", Shape.X),
    SWEET_POTATO_1("sweet_potato", Shape.X),
    SWEET_POTATO_2("sweet_potato", Shape.X),
    SWEET_POTATO_3("sweet_potato", Shape.X),

    RED_POTATO_0("red_potato", Shape.X),
    RED_POTATO_1("red_potato", Shape.X),
    RED_POTATO_2("red_potato", Shape.X),
    RED_POTATO_3("red_potato", Shape.X),

    RED_GARDEN_BEET_0("red_garden_beet", Shape.X),
    RED_GARDEN_BEET_1("red_garden_beet", Shape.X),
    RED_GARDEN_BEET_2("red_garden_beet", Shape.X),
    RED_GARDEN_BEET_3("red_garden_beet", Shape.X),

    COMMON_OAT_0("common_oat", Shape.X),
    COMMON_OAT_1("common_oat", Shape.X),
    COMMON_OAT_2("common_oat", Shape.X),
    COMMON_OAT_3("common_oat", Shape.X),
    COMMON_OAT_4("common_oat", Shape.X),
    COMMON_OAT_5("common_oat", Shape.X),
    COMMON_OAT_6("common_oat", Shape.X),
    COMMON_OAT_7("common_oat", Shape.X),

    HARD_WHEAT_0("hard_wheat", Shape.X),
    HARD_WHEAT_1("hard_wheat", Shape.X),
    HARD_WHEAT_2("hard_wheat", Shape.X),
    HARD_WHEAT_3("hard_wheat", Shape.X),
    HARD_WHEAT_4("hard_wheat", Shape.X),
    HARD_WHEAT_5("hard_wheat", Shape.X),
    HARD_WHEAT_6("hard_wheat", Shape.X),
    HARD_WHEAT_7("hard_wheat", Shape.X),

    SILVERSKIN_GARLIC_0("silverskin_garlic", Shape.X),
    SILVERSKIN_GARLIC_1("silverskin_garlic", Shape.X),
    SILVERSKIN_GARLIC_2("silverskin_garlic", Shape.X),
    SILVERSKIN_GARLIC_3("silverskin_garlic", Shape.X),

    DENT_CORN_0("dent_corn", Shape.X),
    DENT_CORN_1("dent_corn", Shape.X),
    DENT_CORN_2("dent_corn", Shape.XTALL),
    DENT_CORN_3("dent_corn", Shape.XTALL),
    DENT_CORN_4("dent_corn", Shape.X3TALL),
    DENT_CORN_5("dent_corn", Shape.X3TALL),

    SWEET_CORN_0("sweet_corn", Shape.X),
    SWEET_CORN_1("sweet_corn", Shape.X),
    SWEET_CORN_2("sweet_corn", Shape.XTALL),
    SWEET_CORN_3("sweet_corn", Shape.XTALL),
    SWEET_CORN_4("sweet_corn", Shape.X3TALL),
    SWEET_CORN_5("sweet_corn", Shape.X3TALL),

    GLOWROOT_0("glowroot", Shape.X),
    GLOWROOT_1("glowroot", Shape.X),
    GLOWROOT_2("glowroot", Shape.X),
    GLOWROOT_3("glowroot", Shape.X),
    GLOWROOT_4("glowroot", Shape.X),
    GLOWROOT_5("glowroot", Shape.X),

    SUNSET_TEA_0("sunset_tea", Shape.X),
    SUNSET_TEA_1("sunset_tea", Shape.X),
    SUNSET_TEA_2("sunset_tea", Shape.X),
    SUNSET_TEA_3("sunset_tea", Shape.X),

    CRIOLLO_COCOA_0("criollo_cocoa", Shape.X),
    CRIOLLO_COCOA_1("criollo_cocoa", Shape.X),
    CRIOLLO_COCOA_2("criollo_cocoa", Shape.X),

    HERITAGE_RASPBERRY_0("heritage_raspberry", Shape.XTALL),
    HERITAGE_RASPBERRY_1("heritage_raspberry", Shape.XTALL),
    HERITAGE_RASPBERRY_2("heritage_raspberry", Shape.XTALL),
    HERITAGE_RASPBERRY_3("heritage_raspberry", Shape.XTALL),

    WATERMELON_0("watermelon", Shape.X),
    WATERMELON_1("watermelon", Shape.X),
    WATERMELON_2("watermelon", Shape.X),
    WATERMELON_3("watermelon", Shape.X),

    NORTHERN_BLUEBERRIES_0("northern_blueberry", Shape.X),
    NORTHERN_BLUEBERRIES_1("northern_blueberry", Shape.X),
    NORTHERN_BLUEBERRIES_2("northern_blueberry", Shape.X),
    NORTHERN_BLUEBERRIES_3("northern_blueberry", Shape.X),

    WARPAL_BERRIES_0("warpal_berry", Shape.X),
    WARPAL_BERRIES_1("warpal_berry", Shape.X),
    WARPAL_BERRIES_2("warpal_berry", Shape.X),
    WARPAL_BERRIES_3("warpal_berry", Shape.X),

    JASMINE_RICE_0("jasmine_rice", Shape.X),
    JASMINE_RICE_1("jasmine_rice", Shape.X),
    JASMINE_RICE_2("jasmine_rice", Shape.X),
    JASMINE_RICE_3("jasmine_rice", Shape.X),
    JASMINE_RICE_4("jasmine_rice", Shape.X),
    JASMINE_RICE_5("jasmine_rice", Shape.X),
    JASMINE_RICE_6("jasmine_rice", Shape.X),
    JASMINE_RICE_7("jasmine_rice", Shape.X),

    WAKAME_BOTTOM_0("wakame", Shape.X),
    WAKAME_BOTTOM_1("wakame", Shape.X),
    WAKAME_MIDDLE("wakame", Shape.X),
    WAKAME_TOP("wakame", Shape.X),

    HEIRLOOM_TOMATO_0("heirloom_tomato", Shape.X),
    HEIRLOOM_TOMATO_1("heirloom_tomato", Shape.X),
    HEIRLOOM_TOMATO_2("heirloom_tomato", Shape.X),
    HEIRLOOM_TOMATO_3("heirloom_tomato", Shape.X),
    HEIRLOOM_TOMATO_4("heirloom_tomato", Shape.X),
    HEIRLOOM_TOMATO_5("heirloom_tomato", Shape.X),
    HEIRLOOM_TOMATO_6("heirloom_tomato", Shape.X),
    HEIRLOOM_TOMATO_7("heirloom_tomato", Shape.X),

    GARDEN_CUCUMBER_0("garden_cucumber", Shape.X),
    GARDEN_CUCUMBER_1("garden_cucumber", Shape.X),
    GARDEN_CUCUMBER_2("garden_cucumber", Shape.X),
    GARDEN_CUCUMBER_3("garden_cucumber", Shape.X),

    GOLD_KIWI_0("gold_kiwi", Shape.X),
    GOLD_KIWI_1("gold_kiwi", Shape.X),
    GOLD_KIWI_2("gold_kiwi", Shape.X),
    GOLD_KIWI_3("gold_kiwi", Shape.X),
    GOLD_KIWI_4("gold_kiwi", Shape.X),

    HOSS_AVOCADO_0("hass_avocado", Shape.X),

    ETHEREAL_CHORUS_FRUIT_0("ethereal_chorus_fruit", Shape.X),
    ETHEREAL_CHORUS_FRUIT_1("ethereal_chorus_fruit", Shape.X),
    ETHEREAL_CHORUS_FRUIT_2("ethereal_chorus_fruit", Shape.X),
    ETHEREAL_CHORUS_FRUIT_3("ethereal_chorus_fruit", Shape.X),
    ETHEREAL_CHORUS_FRUIT_4("ethereal_chorus_fruit", Shape.X),
    ETHEREAL_CHORUS_FRUIT_5("ethereal_chorus_fruit", Shape.X),
    ETHEREAL_CHORUS_FRUIT_6("ethereal_chorus_fruit", Shape.X),
    ETHEREAL_CHORUS_FRUIT_7("ethereal_chorus_fruit", Shape.X),

    PORTOBELLO_MUSHROOM_0("portobello_mushroom", Shape.X),
    PORTOBELLO_MUSHROOM_1("portobello_mushroom", Shape.X),
    PORTOBELLO_MUSHROOM_2("portobello_mushroom", Shape.X),
    PORTOBELLO_MUSHROOM_3("portobello_mushroom", Shape.X),

    FALSE_PICKLE_0("false_pickle", Shape.X),
    FALSE_PICKLE_1("false_pickle", Shape.X),
    FALSE_PICKLE_2("false_pickle", Shape.X),
    FALSE_PICKLE_3("false_pickle", Shape.X),

    GREEN_BELL_PEPPER_0("green_bell_pepper", Shape.X),
    GREEN_BELL_PEPPER_1("green_bell_pepper", Shape.X),
    GREEN_BELL_PEPPER_2("green_bell_pepper", Shape.X),
    GREEN_BELL_PEPPER_3("green_bell_pepper", Shape.X),
    GREEN_BELL_PEPPER_4("green_bell_pepper", Shape.X),
    GREEN_BELL_PEPPER_5("green_bell_pepper", Shape.X),
    GREEN_BELL_PEPPER_6("green_bell_pepper", Shape.X),
    GREEN_BELL_PEPPER_7("green_bell_pepper", Shape.X),

    RED_PITAYA_0("red_pitaya", Shape.X),
    RED_PITAYA_1("red_pitaya", Shape.X),
    RED_PITAYA_2("red_pitaya", Shape.XTALL),
    RED_PITAYA_3("red_pitaya", Shape.XTALL),
    RED_PITAYA_4("red_pitaya", Shape.XTALL),
    RED_PITAYA_5("red_pitaya", Shape.XTALL),
    RED_PITAYA_6("red_pitaya", Shape.XTALL),
    RED_PITAYA_7("red_pitaya", Shape.XTALL),

    HOLLOW_CROWN_PARSNIP_0("hollow_crown_parsnip", Shape.X),
    HOLLOW_CROWN_PARSNIP_1("hollow_crown_parsnip", Shape.X),
    HOLLOW_CROWN_PARSNIP_2("hollow_crown_parsnip", Shape.X),
    HOLLOW_CROWN_PARSNIP_3("hollow_crown_parsnip", Shape.X),

    PICUAL_OLIVE_0("picual_olive", Shape.XTALL),
    PICUAL_OLIVE_1("picual_olive", Shape.XTALL),
    PICUAL_OLIVE_2("picual_olive", Shape.XTALL),

    ARABICA_COFFEE_0("arabica_coffee", Shape.X),
    ARABICA_COFFEE_1("arabica_coffee", Shape.X),
    ARABICA_COFFEE_2("arabica_coffee", Shape.X),
    ARABICA_COFFEE_3("arabica_coffee", Shape.X),

    DWARF_COCONUT_0("dwarf_coconut", Shape.X),
    DWARF_COCONUT_1("dwarf_coconut", Shape.X),
    DWARF_COCONUT_2("dwarf_coconut", Shape.X),
    DWARF_COCONUT_3("dwarf_coconut", Shape.X),
    DWARF_COCONUT_4("dwarf_coconut", Shape.X),
    DWARF_COCONUT_5("dwarf_coconut", Shape.X),
    DWARF_COCONUT_6("dwarf_coconut", Shape.X),
    DWARF_COCONUT_7("dwarf_coconut", Shape.X),

    RADISH_0("cherry_belle_radish", Shape.X),
    RADISH_1("cherry_belle_radish", Shape.X),
    RADISH_2("cherry_belle_radish", Shape.X),
    RADISH_3("cherry_belle_radish", Shape.X),

    HONEYDEW_0("honeydew", Shape.X),
    HONEYDEW_1("honeydew", Shape.X),
    HONEYDEW_2("honeydew", Shape.X),
    HONEYDEW_3("honeydew", Shape.X),

    GOOSEBERRY_0("gooseberry", Shape.XTALL),
    GOOSEBERRY_1("gooseberry", Shape.XTALL),
    GOOSEBERRY_3("gooseberry", Shape.XTALL),
    GOOSEBERRY_4("gooseberry", Shape.XTALL),

    SUGAR_PIE_PUMPKIN_0("sugar_pie_pumpkin", Shape.X),
    SUGAR_PIE_PUMPKIN_1("sugar_pie_pumpkin", Shape.X),
    SUGAR_PIE_PUMPKIN_2("sugar_pie_pumpkin", Shape.X),
    SUGAR_PIE_PUMPKIN_3("sugar_pie_pumpkin", Shape.X),
    SUGAR_PIE_PUMPKIN_4("sugar_pie_pumpkin", Shape.X),
    SUGAR_PIE_PUMPKIN_5("sugar_pie_pumpkin", Shape.X),
    SUGAR_PIE_PUMPKIN_6("sugar_pie_pumpkin", Shape.X),

    CAMAROSA_STRAWBERRY_0("camarosa_strawberry", Shape.X),
    CAMAROSA_STRAWBERRY_1("camarosa_strawberry", Shape.X),
    CAMAROSA_STRAWBERRY_2("camarosa_strawberry", Shape.X),
    CAMAROSA_STRAWBERRY_3("camarosa_strawberry", Shape.X),

    SPICY_FIG_0("spicy_fig", Shape.X),
    SPICY_FIG_1("spicy_fig", Shape.X),
    SPICY_FIG_2("spicy_fig", Shape.X),
    SPICY_FIG_3("spicy_fig", Shape.X),

    MOREL_MUSHROOM_0("morel_mushroom", Shape.X),
    MOREL_MUSHROOM_1("morel_mushroom", Shape.X),
    MOREL_MUSHROOM_2("morel_mushroom", Shape.X),
    MOREL_MUSHROOM_3("morel_mushroom", Shape.X),

    NAVEL_ORANGE_0("navel_orange", Shape.X),

    PURPLE_CARROT0("purple_carrot", Shape.X),
    PURPLE_CARROT1("purple_carrot", Shape.X),
    PURPLE_CARROT2("purple_carrot", Shape.X),
    PURPLE_CARROT3("purple_carrot", Shape.X),

    MIDNIGHT_DRAGONBLOOM_0("midnight_dragonbloom", Shape.X),
    MIDNIGHT_DRAGONBLOOM_1("midnight_dragonbloom", Shape.X),
    MIDNIGHT_DRAGONBLOOM_2("midnight_dragonbloom", Shape.XTALL),
    MIDNIGHT_DRAGONBLOOM_3("midnight_dragonbloom", Shape.XTALL),
    MIDNIGHT_DRAGONBLOOM_4("midnight_dragonbloom", Shape.XTALL),
    MIDNIGHT_DRAGONBLOOM_5("midnight_dragonbloom", Shape.XTALL),
    MIDNIGHT_DRAGONBLOOM_6("midnight_dragonbloom", Shape.XTALL),
    MIDNIGHT_DRAGONBLOOM_7("midnight_dragonbloom", Shape.XTALL),

    HERBAL_TEA_0("herbal_tea", Shape.X),
    HERBAL_TEA_1("herbal_tea", Shape.X),
    HERBAL_TEA_2("herbal_tea", Shape.X),
    HERBAL_TEA_3("herbal_tea", Shape.X),

    CONCORD_GRAPE_1("concord_grape", Shape.XTALL),
    CONCORD_GRAPE_2("concord_grape", Shape.XTALL),
    CONCORD_GRAPE_3("concord_grape", Shape.XTALL),
    CONCORD_GRAPE_4("concord_grape", Shape.XTALL),
    CONCORD_GRAPE_5("concord_grape", Shape.XTALL),

    IMPERATOR_CARROT_0("imperator_carrot", Shape.X),
    IMPERATOR_CARROT_1("imperator_carrot", Shape.X),
    IMPERATOR_CARROT_2("imperator_carrot", Shape.X),
    IMPERATOR_CARROT_3("imperator_carrot", Shape.X),

    NORI_BOTTOM_0("nori", Shape.X),
    NORI_BOTTOM_1("nori", Shape.X),
    NORI_MIDDLE("nori", Shape.X),
    NORI_TOP("nori", Shape.X),

    BRIGHT_GLOW_BERRY_0("bright_glow_berry", Shape.X),
    BRIGHT_GLOW_BERRY_1("bright_glow_berry", Shape.X),
    BRIGHT_GLOW_BERRY_2("bright_glow_berry", Shape.X),

    GLOBE_EGGPLANT_0("globe_eggplant", Shape.X),
    GLOBE_EGGPLANT_1("globe_eggplant", Shape.X),
    GLOBE_EGGPLANT_2("globe_eggplant", Shape.X),
    GLOBE_EGGPLANT_3("globe_eggplant", Shape.X),
    GLOBE_EGGPLANT_4("globe_eggplant", Shape.X),
    GLOBE_EGGPLANT_5("globe_eggplant", Shape.X),
    GLOBE_EGGPLANT_6("globe_eggplant", Shape.X),
    GLOBE_EGGPLANT_7("globe_eggplant", Shape.X),

    FLY_AGARIC_MUSHROOM_0("fly_agaric_mushroom", Shape.X),
    FLY_AGARIC_MUSHROOM_1("fly_agaric_mushroom", Shape.X),
    FLY_AGARIC_MUSHROOM_2("fly_agaric_mushroom", Shape.X),
    FLY_AGARIC_MUSHROOM_3("fly_agaric_mushroom", Shape.X),

    YELLOW_ONION_0("yellow_onion", Shape.X),
    YELLOW_ONION_1("yellow_onion", Shape.X),
    YELLOW_ONION_2("yellow_onion", Shape.X),
    YELLOW_ONION_3("yellow_onion", Shape.X),

    BLACKBERRY_0("blackberry", Shape.XTALL),
    BLACKBERRY_1("blackberry", Shape.XTALL),
    BLACKBERRY_2("blackberry", Shape.XTALL),
    BLACKBERRY_3("blackberry", Shape.XTALL),

    GREEN_SQUASH_0("green_squash", Shape.X),
    GREEN_SQUASH_1("green_squash", Shape.X),
    GREEN_SQUASH_2("green_squash", Shape.X),
    GREEN_SQUASH_3("green_squash", Shape.X),
    GREEN_SQUASH_4("green_squash", Shape.X),
    GREEN_SQUASH_5("green_squash", Shape.X),
    GREEN_SQUASH_6("green_squash", Shape.X),

    CANDY_GRAPE_1("candy_grape", Shape.XTALL),
    CANDY_GRAPE_2("candy_grape", Shape.XTALL),
    CANDY_GRAPE_3("candy_grape", Shape.XTALL),
    CANDY_GRAPE_4("candy_grape", Shape.XTALL),
    CANDY_GRAPE_5("candy_grape", Shape.XTALL),


    TURBO_COFFEE_0("turbo_coffee", Shape.X),
    TURBO_COFFEE_1("turbo_coffee", Shape.X),
    TURBO_COFFEE_2("turbo_coffee", Shape.X),
    TURBO_COFFEE_3("turbo_coffee", Shape.X),

    WHITE_GRAPE_1("white_grape", Shape.XTALL),
    WHITE_GRAPE_2("white_grape", Shape.XTALL),
    WHITE_GRAPE_3("white_grape", Shape.XTALL),
    WHITE_GRAPE_4("white_grape", Shape.XTALL),
    WHITE_GRAPE_5("white_grape", Shape.XTALL),

    PLAINTAIN_0("plantain", Shape.X),

    YELLOW_SQUASH_0("yellow_squash", Shape.X),
    YELLOW_SQUASH_1("yellow_squash", Shape.X),
    YELLOW_SQUASH_2("yellow_squash", Shape.X),
    YELLOW_SQUASH_3("yellow_squash", Shape.X),
    YELLOW_SQUASH_4("yellow_squash", Shape.X),
    YELLOW_SQUASH_5("yellow_squash", Shape.X),
    YELLOW_SQUASH_6("yellow_squash", Shape.X),

    FORASTERO_COCOA_0("forastero_cocoa", Shape.X),
    FORASTERO_COCOA_1("forastero_cocoa", Shape.X),
    FORASTERO_COCOA_2("forastero_cocoa", Shape.X),

    QUEEN_PINEAPPLE_0("queen_pineapple", Shape.X),
    QUEEN_PINEAPPLE_1("queen_pineapple", Shape.X),
    QUEEN_PINEAPPLE_2("queen_pineapple", Shape.X),
    QUEEN_PINEAPPLE_3("queen_pineapple", Shape.X),
    QUEEN_PINEAPPLE_4("queen_pineapple", Shape.X),
    QUEEN_PINEAPPLE_5("queen_pineapple", Shape.X),
    QUEEN_PINEAPPLE_6("queen_pineapple", Shape.X),
    QUEEN_PINEAPPLE_7("queen_pineapple", Shape.X),

    ROMAINE_LETTUCE_0("romaine_lettuce", Shape.X),
    ROMAINE_LETTUCE_1("romaine_lettuce", Shape.X),
    ROMAINE_LETTUCE_2("romaine_lettuce", Shape.X),
    ROMAINE_LETTUCE_3("romaine_lettuce", Shape.X),
    ROMAINE_LETTUCE_4("romaine_lettuce", Shape.X),
    ROMAINE_LETTUCE_5("romaine_lettuce", Shape.X),

    CAVENDISH_BANANA_SAPLING("cavendish_banana", Shape.X),

    EUREKA_LEMON_SAPLING("eureka_lemon", Shape.X),

    GIANT_COCONUT_SAPLING("giant_coconut", Shape.X),

    BLUESHELL_BANANA_SAPLING("blueshell_banana", Shape.X),

    SIMCA_PLUM_SAPLING("simca_plum", Shape.X),

    PIRI_PEPPER_1("piri_pepper", Shape.X),
    PIRI_PEPPER_2("piri_pepper", Shape.X),
    PIRI_PEPPER_3("piri_pepper", Shape.X),

    KIWI_0("kiwi", Shape.X),
    KIWI_1("kiwi", Shape.X),
    KIWI_2("kiwi", Shape.X),
    KIWI_3("kiwi", Shape.X),
    KIWI_4("kiwi", Shape.X),

    JALAPENO_PEPPER_1("jalapeno_pepper", Shape.X),
    JALAPENO_PEPPER_2("jalapeno_pepper", Shape.X),
    JALAPENO_PEPPER_3("jalapeno_pepper", Shape.X),

    SUGAR_BEET_0("sugar_beet", Shape.X),
    SUGAR_BEET_1("sugar_beet", Shape.X),
    SUGAR_BEET_2("sugar_beet", Shape.X),
    SUGAR_BEET_3("sugar_beet", Shape.X),
    ;

    private final String textureFolder;
    private final Shape shape;

    @Getter
    @RequiredArgsConstructor
    public enum Shape {
        X(1, 0.0),
        XTALL(2, 0.0),
        X3TALL(3, 1.0),
        ;

        private final int height;
        private final double offsetY;
    }

    public String getAssetKey() {
        return name().toLowerCase(Locale.ROOT);
    }

    public NamespacedKey getNamespacedKey() {
        return namespacedKey(getAssetKey());
    }
}
