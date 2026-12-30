package com.cavetale.mytems;

import com.cavetale.core.item.ItemKind;
import com.cavetale.core.util.Json;
import com.cavetale.mytems.item.ArmorPart;
import com.cavetale.mytems.item.ArmorStandEditor;
import com.cavetale.mytems.item.ChristmasToken;
import com.cavetale.mytems.item.ClaimTool;
import com.cavetale.mytems.item.DiceItem;
import com.cavetale.mytems.item.DummyMytem;
import com.cavetale.mytems.item.Enderball;
import com.cavetale.mytems.item.ForbiddenMytem;
import com.cavetale.mytems.item.Ingredient;
import com.cavetale.mytems.item.KittyCoin;
import com.cavetale.mytems.item.MagicCape;
import com.cavetale.mytems.item.MagicMap;
import com.cavetale.mytems.item.Paintbrush;
import com.cavetale.mytems.item.PlainItem;
import com.cavetale.mytems.item.SnowShovel;
import com.cavetale.mytems.item.Toilet;
import com.cavetale.mytems.item.UnicornHorn;
import com.cavetale.mytems.item.WardrobeItem;
import com.cavetale.mytems.item.WeddingRing;
import com.cavetale.mytems.item.acula.BatCape;
import com.cavetale.mytems.item.acula.BatMask;
import com.cavetale.mytems.item.acula.BatPants;
import com.cavetale.mytems.item.acula.DrAculaStaff;
import com.cavetale.mytems.item.acula.FlameShield;
import com.cavetale.mytems.item.acula.GhastBow;
import com.cavetale.mytems.item.acula.Stompers;
import com.cavetale.mytems.item.arcade.Caveboy;
import com.cavetale.mytems.item.arcade.SealedCaveboy;
import com.cavetale.mytems.item.beestick.Beestick;
import com.cavetale.mytems.item.bingo.BingoBukkit;
import com.cavetale.mytems.item.binoculars.Binoculars;
import com.cavetale.mytems.item.captain.Blunderbuss;
import com.cavetale.mytems.item.captain.CaptainsCutlass;
import com.cavetale.mytems.item.coin.Coin;
import com.cavetale.mytems.item.coin.EmeraldCoin;
import com.cavetale.mytems.item.coin.Ruby;
import com.cavetale.mytems.item.craft.NetheriteParityTable;
import com.cavetale.mytems.item.deflector.DeflectorShield;
import com.cavetale.mytems.item.dividers.Dividers;
import com.cavetale.mytems.item.drink.ChocolateMilk;
import com.cavetale.mytems.item.drink.FizzyBrew;
import com.cavetale.mytems.item.drink.LovePotion;
import com.cavetale.mytems.item.dune.DuneItem;
import com.cavetale.mytems.item.dwarven.DwarvenItem;
import com.cavetale.mytems.item.easter.EasterBasket;
import com.cavetale.mytems.item.easter.EasterEgg;
import com.cavetale.mytems.item.easter.EasterGear;
import com.cavetale.mytems.item.easter.EasterToken;
import com.cavetale.mytems.item.equipment.EquipmentItem;
import com.cavetale.mytems.item.farawaymap.FarawayMap;
import com.cavetale.mytems.item.fertilizer.Fertilizer;
import com.cavetale.mytems.item.finder.Finder;
import com.cavetale.mytems.item.font.GlyphItem;
import com.cavetale.mytems.item.food.CreeperBooger;
import com.cavetale.mytems.item.furniture.Furniture;
import com.cavetale.mytems.item.garden.PlantSpray;
import com.cavetale.mytems.item.garden.Scissors;
import com.cavetale.mytems.item.garden.Scythe;
import com.cavetale.mytems.item.gem.Gem;
import com.cavetale.mytems.item.golf.GolfClub;
import com.cavetale.mytems.item.halloween.*;
import com.cavetale.mytems.item.hastypickaxe.HastyPickaxe;
import com.cavetale.mytems.item.hookshot.Hookshot;
import com.cavetale.mytems.item.hourglass.Hourglass;
import com.cavetale.mytems.item.linkportal.LinkPortalItem;
import com.cavetale.mytems.item.luminator.Luminator;
import com.cavetale.mytems.item.magnifier.Magnifier;
import com.cavetale.mytems.item.medieval.WitchBroom;
import com.cavetale.mytems.item.miner.MinerHelmet;
import com.cavetale.mytems.item.mobcostume.BeeCostume;
import com.cavetale.mytems.item.mobcostume.CactusCostume;
import com.cavetale.mytems.item.mobcostume.ChickenCostume;
import com.cavetale.mytems.item.mobcostume.CreeperCostume;
import com.cavetale.mytems.item.mobcostume.EndermanCostume;
import com.cavetale.mytems.item.mobcostume.FoxCostume;
import com.cavetale.mytems.item.mobcostume.SheepCostume;
import com.cavetale.mytems.item.mobcostume.SkeletonCostume;
import com.cavetale.mytems.item.mobcostume.SpiderCostume;
import com.cavetale.mytems.item.mobslayer.LegacyMobslayer;
import com.cavetale.mytems.item.music.HyruleInstrument;
import com.cavetale.mytems.item.music.MusicalInstrument;
import com.cavetale.mytems.item.music.MusicalNote;
import com.cavetale.mytems.item.photo.Photo;
import com.cavetale.mytems.item.pocketmob.MobCatcher;
import com.cavetale.mytems.item.pocketmob.PocketMob;
import com.cavetale.mytems.item.potion.PotionFlask;
import com.cavetale.mytems.item.santa.SantaBoots;
import com.cavetale.mytems.item.santa.SantaHat;
import com.cavetale.mytems.item.santa.SantaJacket;
import com.cavetale.mytems.item.santa.SantaPants;
import com.cavetale.mytems.item.scarlet.ScarletItem;
import com.cavetale.mytems.item.scuba.ScubaHelmet;
import com.cavetale.mytems.item.sneakers.Sneakers;
import com.cavetale.mytems.item.spleef.SpleefShovel;
import com.cavetale.mytems.item.swampy.SwampyItem;
import com.cavetale.mytems.item.tree.TreeSeed;
import com.cavetale.mytems.item.treechopper.TreeChopper;
import com.cavetale.mytems.item.trophy.Trophy;
import com.cavetale.mytems.item.util.BlindEye;
import com.cavetale.mytems.item.util.SlimeFinder;
import com.cavetale.mytems.item.vote.VoteCandy;
import com.cavetale.mytems.item.vote.VoteFirework;
import com.cavetale.mytems.item.wateringcan.EmptyWateringCan;
import com.cavetale.mytems.item.wateringcan.WateringCan;
import com.cavetale.mytems.item.wrench.MonkeyWrench;
import com.cavetale.mytems.item.yardstick.Yardstick;
import com.cavetale.mytems.util.Skull;
import com.cavetale.worldmarker.entity.EntityMarker;
import com.cavetale.worldmarker.item.ItemMarker;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.object.ObjectContents;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import static com.cavetale.mytems.MytemsCategory.*;
import static com.cavetale.mytems.MytemsFlag.*;
import static com.cavetale.mytems.util.Items.tooltip;
import static io.papermc.paper.datacomponent.item.ItemLore.lore;
import static net.kyori.adventure.text.Component.object;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText;
import static org.bukkit.Material.*;

@Getter
@SuppressWarnings("LineLength")
/**
 * List of all known Mytems.
 *
 * Their chat icon is a sprite.  CavetaleResourcePack provides it as
 * mytems:glyph/id
 *
 * Only these have a Unicode character instead:
 * - Icons which are part of a title.  They must also be listed in
 *   isEssential() because BungeeTabListPlus does not support sprites.
 * - Icons which are not square.
 * New characters must not be in the legacy font of CavetaleResourcePack,
 * see src/legacy/default.json over there.
 */
public enum Mytems implements ComponentLike, Keyed, ItemKind {
    DR_ACULA_STAFF(DrAculaStaff.class, NETHERITE_SWORD, ACULA),
    FLAME_SHIELD(FlameShield.class, SHIELD, ACULA),
    STOMPERS(Stompers.class, NETHERITE_BOOTS, ACULA),
    GHAST_BOW(GhastBow.class, BOW, ACULA),
    BAT_MASK(BatMask.class, NETHERITE_HELMET, ACULA),
    BAT_CAPE(BatCape.class, ELYTRA, ACULA),
    BAT_PANTS(BatPants.class, NETHERITE_LEGGINGS, ACULA),
    UNICORN_HORN(UnicornHorn.class, END_ROD, UTILITY, NO_ICON),
    MAGIC_CAPE(MagicCape.class, ELYTRA, chrarr(0xE238, 0xF001, 0xF002, 0xF003, 0xF004), UTILITY, Animation.MAGIC_CAPE),
    SNEAKERS(Sneakers.class, LEATHER_BOOTS, MytemsCategory.SNEAKERS),
    KITTY_COIN(KittyCoin.class, PLAYER_HEAD, 0xE200, CURRENCY),
    RAINBOW_KITTY_COIN(KittyCoin.class, PLAYER_HEAD, 0xE243, CURRENCY),
    CHRISTMAS_TOKEN(ChristmasToken.class, PLAYER_HEAD, CHRISTMAS),
    CHRISTMAS_TREE(ForbiddenMytem.class, SPRUCE_SAPLING, 0xF30E, CHRISTMAS),
    SANTA_HAT(SantaHat.class, PLAYER_HEAD, SANTA),
    SANTA_JACKET(SantaJacket.class, LEATHER_CHESTPLATE, SANTA),
    SANTA_PANTS(SantaPants.class, LEATHER_LEGGINGS, SANTA),
    SANTA_BOOTS(SantaBoots.class, LEATHER_BOOTS, SANTA),
    BLUE_CHRISTMAS_BALL(DummyMytem.class, BLUE_STAINED_GLASS, CHRISTMAS),
    GREEN_CHRISTMAS_BALL(DummyMytem.class, GREEN_STAINED_GLASS, CHRISTMAS),
    ORANGE_CHRISTMAS_BALL(DummyMytem.class, ORANGE_STAINED_GLASS, CHRISTMAS),
    PINK_CHRISTMAS_BALL(DummyMytem.class, PINK_STAINED_GLASS, CHRISTMAS),
    PURPLE_CHRISTMAS_BALL(DummyMytem.class, PURPLE_STAINED_GLASS, CHRISTMAS),
    YELLOW_CHRISTMAS_BALL(DummyMytem.class, YELLOW_STAINED_GLASS, CHRISTMAS),
    KNITTED_BEANIE(ForbiddenMytem.class, LEATHER_HELMET, CHRISTMAS),
    DUNE_HELMET(DuneItem.Helmet.class, PLAYER_HEAD, DUNE),
    DUNE_CHESTPLATE(DuneItem.Chestplate.class, GOLDEN_CHESTPLATE, DUNE),
    DUNE_LEGGINGS(DuneItem.Leggings.class, GOLDEN_LEGGINGS, DUNE),
    DUNE_BOOTS(DuneItem.Boots.class, GOLDEN_BOOTS, DUNE),
    DUNE_DIGGER(DuneItem.Weapon.class, GOLDEN_SHOVEL, DUNE, Animation.DUNE_DIGGER),
    SWAMPY_HELMET(SwampyItem.Helmet.class, PLAYER_HEAD, SWAMPY),
    SWAMPY_CHESTPLATE(SwampyItem.Chestplate.class, LEATHER_CHESTPLATE, SWAMPY),
    SWAMPY_LEGGINGS(SwampyItem.Leggings.class, LEATHER_LEGGINGS, SWAMPY),
    SWAMPY_BOOTS(SwampyItem.Boots.class, LEATHER_BOOTS, SWAMPY),
    SWAMPY_TRIDENT(SwampyItem.Weapon.class, TRIDENT, SWAMPY),
    DWARVEN_HELMET(DwarvenItem.Helmet.class, PLAYER_HEAD, DWARVEN),
    DWARVEN_CHESTPLATE(DwarvenItem.Chestplate.class, IRON_CHESTPLATE, DWARVEN),
    DWARVEN_LEGGINGS(DwarvenItem.Leggings.class, IRON_LEGGINGS, DWARVEN),
    DWARVEN_BOOTS(DwarvenItem.Boots.class, IRON_BOOTS, DWARVEN),
    DWARVEN_AXE(DwarvenItem.Weapon.class, IRON_AXE, DWARVEN),
    LOVE_LETTER(DummyMytem.class, PAPER, VALENTINE_TOKENS),
    EASTER_TOKEN(EasterToken.class, GOLDEN_CARROT, 0xE211, EASTER_TOKENS),
    BLUE_EASTER_EGG(EasterEgg.class, PLAYER_HEAD, EASTER_EGGS),
    GREEN_EASTER_EGG(EasterEgg.class, PLAYER_HEAD, EASTER_EGGS),
    ORANGE_EASTER_EGG(EasterEgg.class, PLAYER_HEAD, EASTER_EGGS),
    PINK_EASTER_EGG(EasterEgg.class, PLAYER_HEAD, EASTER_EGGS),
    PURPLE_EASTER_EGG(EasterEgg.class, PLAYER_HEAD, EASTER_EGGS),
    YELLOW_EASTER_EGG(EasterEgg.class, PLAYER_HEAD, EASTER_EGGS),
    BLUE_EASTER_BASKET(EasterBasket.class, PLAYER_HEAD, EASTER_BASKETS, NO_ICON),
    GREEN_EASTER_BASKET(EasterBasket.class, PLAYER_HEAD, EASTER_BASKETS, NO_ICON),
    ORANGE_EASTER_BASKET(EasterBasket.class, PLAYER_HEAD, EASTER_BASKETS, NO_ICON),
    PINK_EASTER_BASKET(EasterBasket.class, PLAYER_HEAD, EASTER_BASKETS, NO_ICON),
    PURPLE_EASTER_BASKET(EasterBasket.class, PLAYER_HEAD, EASTER_BASKETS, NO_ICON),
    YELLOW_EASTER_BASKET(EasterBasket.class, PLAYER_HEAD, EASTER_BASKETS, NO_ICON),
    EASTER_HELMET(EasterGear.Helmet.class, PLAYER_HEAD, EASTER),
    EASTER_CHESTPLATE(EasterGear.Chestplate.class, LEATHER_CHESTPLATE, EASTER),
    EASTER_LEGGINGS(EasterGear.Leggings.class, LEATHER_LEGGINGS, EASTER),
    EASTER_BOOTS(EasterGear.Boots.class, LEATHER_BOOTS, EASTER),
    // Furniture
    TOILET(Toilet.class, CAULDRON, CHAIR, NO_ICON),
    BOSS_CHEST(Furniture.class, CHEST, BLOCKS, NO_ICON),
    OAK_CHAIR(Furniture.class, OAK_PLANKS, CHAIR, NO_ICON),
    SPRUCE_CHAIR(Furniture.class, SPRUCE_PLANKS, CHAIR, NO_ICON),
    // Armchairs
    WHITE_WOOL_ARMCHAIR(Furniture.class, WHITE_WOOL, ARMCHAIR, NO_ICON),
    LIGHT_GRAY_WOOL_ARMCHAIR(Furniture.class, LIGHT_GRAY_WOOL, ARMCHAIR, NO_ICON),
    GRAY_WOOL_ARMCHAIR(Furniture.class, GRAY_WOOL, ARMCHAIR, NO_ICON),
    BLACK_WOOL_ARMCHAIR(Furniture.class, BLACK_WOOL, ARMCHAIR, NO_ICON),
    BROWN_WOOL_ARMCHAIR(Furniture.class, BROWN_WOOL, ARMCHAIR, NO_ICON),
    RED_WOOL_ARMCHAIR(Furniture.class, RED_WOOL, ARMCHAIR, NO_ICON),
    ORANGE_WOOL_ARMCHAIR(Furniture.class, ORANGE_WOOL, ARMCHAIR, NO_ICON),
    YELLOW_WOOL_ARMCHAIR(Furniture.class, YELLOW_WOOL, ARMCHAIR, NO_ICON),
    LIME_WOOL_ARMCHAIR(Furniture.class, LIME_WOOL, ARMCHAIR, NO_ICON),
    GREEN_WOOL_ARMCHAIR(Furniture.class, GREEN_WOOL, ARMCHAIR, NO_ICON),
    CYAN_WOOL_ARMCHAIR(Furniture.class, CYAN_WOOL, ARMCHAIR, NO_ICON),
    LIGHT_BLUE_WOOL_ARMCHAIR(Furniture.class, LIGHT_BLUE_WOOL, ARMCHAIR, NO_ICON),
    BLUE_WOOL_ARMCHAIR(Furniture.class, BLUE_WOOL, ARMCHAIR, NO_ICON),
    PURPLE_WOOL_ARMCHAIR(Furniture.class, PURPLE_WOOL, ARMCHAIR, NO_ICON),
    MAGENTA_WOOL_ARMCHAIR(Furniture.class, MAGENTA_WOOL, ARMCHAIR, NO_ICON),
    PINK_WOOL_ARMCHAIR(Furniture.class, PINK_WOOL, ARMCHAIR, NO_ICON),
    // Sofas
    WHITE_WOOL_SOFA(Furniture.class, WHITE_WOOL, SOFA, NO_ICON),
    LIGHT_GRAY_WOOL_SOFA(Furniture.class, LIGHT_GRAY_WOOL, SOFA, NO_ICON),
    GRAY_WOOL_SOFA(Furniture.class, GRAY_WOOL, SOFA, NO_ICON),
    BLACK_WOOL_SOFA(Furniture.class, BLACK_WOOL, SOFA, NO_ICON),
    BROWN_WOOL_SOFA(Furniture.class, BROWN_WOOL, SOFA, NO_ICON),
    RED_WOOL_SOFA(Furniture.class, RED_WOOL, SOFA, NO_ICON),
    ORANGE_WOOL_SOFA(Furniture.class, ORANGE_WOOL, SOFA, NO_ICON),
    YELLOW_WOOL_SOFA(Furniture.class, YELLOW_WOOL, SOFA, NO_ICON),
    LIME_WOOL_SOFA(Furniture.class, LIME_WOOL, SOFA, NO_ICON),
    GREEN_WOOL_SOFA(Furniture.class, GREEN_WOOL, SOFA, NO_ICON),
    CYAN_WOOL_SOFA(Furniture.class, CYAN_WOOL, SOFA, NO_ICON),
    LIGHT_BLUE_WOOL_SOFA(Furniture.class, LIGHT_BLUE_WOOL, SOFA, NO_ICON),
    BLUE_WOOL_SOFA(Furniture.class, BLUE_WOOL, SOFA, NO_ICON),
    PURPLE_WOOL_SOFA(Furniture.class, PURPLE_WOOL, SOFA, NO_ICON),
    MAGENTA_WOOL_SOFA(Furniture.class, MAGENTA_WOOL, SOFA, NO_ICON),
    PINK_WOOL_SOFA(Furniture.class, PINK_WOOL, SOFA, NO_ICON),
    //
    WEDDING_RING(WeddingRing.class, GOLD_NUGGET, FRIENDS),
    MAGIC_MAP(MagicMap.class, FILLED_MAP, chrarr(0xE21D, 0xF00E, 0xF00F, 0xF010, 0xF011, 0xF012, 0xF013, 0xF014, 0xF015, 0xF016, 0xF017, 0xF018, 0xF019, 0xF01A, 0xF01B, 0xF01C), UTILITY, Animation.MAGIC_MAP),
    SNOW_SHOVEL(SnowShovel.class, IRON_SHOVEL, UTILITY),
    HASTY_PICKAXE(HastyPickaxe.class, DIAMOND_PICKAXE, HASTY_PICKAXES),
    GOLDEN_HASTY_PICKAXE(HastyPickaxe.class, DIAMOND_PICKAXE, HASTY_PICKAXES),
    DIAMOND_HASTY_PICKAXE(HastyPickaxe.class, NETHERITE_PICKAXE, HASTY_PICKAXES),
    RUBY_HASTY_PICKAXE(HastyPickaxe.class, NETHERITE_PICKAXE, HASTY_PICKAXES),
    TREE_CHOPPER(TreeChopper.class, GOLDEN_AXE, TREE_CHOPPERS),
    GOLDEN_TREE_CHOPPER(TreeChopper.class, DIAMOND_AXE, TREE_CHOPPERS),
    ARMOR_STAND_EDITOR(ArmorStandEditor.class, FLINT, UTILITY),
    FERTILIZER(Fertilizer.class, BONE_MEAL, UTILITY),
    GREEN_THUMB(PlainItem.class, PAPER, GARDENING),
    WATERING_CAN(WateringCan.class, STONE_HOE, GARDENING),
    EMPTY_WATERING_CAN(EmptyWateringCan.class, STONE_HOE, GARDENING),
    GOLDEN_WATERING_CAN(WateringCan.class, GOLDEN_HOE, GARDENING),
    EMPTY_GOLDEN_WATERING_CAN(EmptyWateringCan.class, STONE_HOE, GARDENING),
    MONKEY_WRENCH(MonkeyWrench.class, STONE_HOE, UTILITY),
    DIVIDERS(Dividers.class, WOODEN_HOE, UTILITY),
    YARDSTICK(Yardstick.class, WOODEN_HOE,  UTILITY),
    SLIME_FINDER(SlimeFinder.class, SLIME_BALL, UTILITY),
    BLIND_EYE(BlindEye.class, CARROT, UTILITY),
    SCISSORS(Scissors.class, SHEARS, GARDENING),
    PESTICIDE(PlantSpray.class, PAPER, GARDENING),
    FUNGICIDE(PlantSpray.class, PAPER, GARDENING),
    ROOT_TONIC(PlantSpray.class, PAPER, GARDENING),
    BLIGHT_TREATMENT(PlantSpray.class, PAPER, GARDENING),
    BARK_SPRAY(PlantSpray.class, PAPER, GARDENING),
    POLLINATOR_BRUSH(PlantSpray.class, PAPER, GARDENING),
    FARMERS_ALMANAC(PlainItem.class, BOOK, GARDENING),
    SHIPPING_BIN(PlainItem.class, PAPER, GARDENING),
    WITHERED_CLIPPINGS(PlainItem.class, STICK, GARDENING),
    CROW_FEATHER(PlainItem.class, FEATHER, GARDENING),
    BUG(PlainItem.class, FEATHER, GARDENING),
    LINK_PORTAL(LinkPortalItem.class, PAPER, UTILITY),
    MAGNIFYING_GLASS(Magnifier.class, AMETHYST_SHARD, UTILITY),
    WHITE_BUNNY_EARS(WardrobeItem.class, IRON_BOOTS, WARDROBE_HAT, NO_ICON),
    RED_LIGHTSABER(WardrobeItem.class, END_ROD, WARDROBE_HANDHELD, NO_ICON),
    BLUE_LIGHTSABER(WardrobeItem.class, END_ROD, WARDROBE_HANDHELD, NO_ICON),
    HOOK_HAND(WardrobeItem.class, TRIPWIRE_HOOK, WARDROBE_HANDHELD, NO_ICON),
    PIRATE_HAT(WardrobeItem.class, BLACK_DYE, WARDROBE_HAT, NO_ICON),
    COWBOY_HAT(WardrobeItem.class, BROWN_DYE, WARDROBE_HAT, NO_ICON),
    ANGEL_HALO(WardrobeItem.class, LIGHT_WEIGHTED_PRESSURE_PLATE, WARDROBE_HAT, NO_ICON),
    TOP_HAT(WardrobeItem.class, BLACK_WOOL, WARDROBE_HAT, NO_ICON),
    BLACK_CAT_EARS(WardrobeItem.class, BLACK_CARPET, CAT_EARS, NO_ICON),
    CYAN_CAT_EARS(WardrobeItem.class, CYAN_CARPET, CAT_EARS, NO_ICON),
    LIGHT_BLUE_CAT_EARS(WardrobeItem.class, LIGHT_BLUE_CARPET, CAT_EARS, NO_ICON),
    LIME_CAT_EARS(WardrobeItem.class, LIME_CARPET, CAT_EARS, NO_ICON),
    ORANGE_CAT_EARS(WardrobeItem.class, ORANGE_CARPET, CAT_EARS, NO_ICON),
    PINK_CAT_EARS(WardrobeItem.class, PINK_CARPET, CAT_EARS, NO_ICON),
    RED_CAT_EARS(WardrobeItem.class, RED_CARPET, CAT_EARS, NO_ICON),
    WHITE_CAT_EARS(WardrobeItem.class, WHITE_CARPET, CAT_EARS, NO_ICON),
    BLACK_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    BLUE_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    CYAN_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    GRAY_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    GREEN_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    LIGHT_BLUE_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    LIGHT_GRAY_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    LIME_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    MAGENTA_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    PURPLE_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    ORANGE_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    PINK_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    RED_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    WHITE_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    YELLOW_SUNGLASSES(WardrobeItem.class, ANVIL, SUNGLASSES, NO_ICON),
    GOLDEN_CROWN(WardrobeItem.class, GOLD_INGOT, WARDROBE_HAT, NO_ICON),
    DEVIL_HORNS(WardrobeItem.class, NETHERITE_LEGGINGS, WARDROBE_HAT, NO_ICON),
    ELF_HAT(WardrobeItem.class, RED_WOOL, WARDROBE_HAT, NO_ICON),
    FIREFIGHTER_HELMET(WardrobeItem.class, RED_CONCRETE, WARDROBE_HAT, NO_ICON),
    PLAGUE_DOCTOR(WardrobeItem.class, BLACK_CONCRETE, WARDROBE_HAT, NO_ICON),
    PLAGUE_DOCTOR_2(WardrobeItem.class, BLACK_CONCRETE, WARDROBE_HAT, NO_ICON),
    PUMPKIN_STUB(WardrobeItem.class, SEA_PICKLE, WARDROBE_HAT, NO_ICON),
    STOCKING_CAP(WardrobeItem.class, RED_WOOL, WARDROBE_HAT, NO_ICON),
    STRAW_HAT(WardrobeItem.class, HAY_BLOCK, WARDROBE_HAT, NO_ICON),
    CHRISTMAS_HAT(WardrobeItem.class, RED_CONCRETE, WARDROBE_HAT, NO_ICON),
    SANTA_SLED(WardrobeItem.class, RED_CONCRETE, WARDROBE_MOUNT, NO_ICON),
    WHITE_WITCH_HAT(WardrobeItem.class, WHITE_SHULKER_BOX, WITCH_HAT, NO_ICON),
    ORANGE_WITCH_HAT(WardrobeItem.class, ORANGE_SHULKER_BOX, WITCH_HAT, NO_ICON),
    MAGENTA_WITCH_HAT(WardrobeItem.class, MAGENTA_SHULKER_BOX, WITCH_HAT, NO_ICON),
    LIGHT_BLUE_WITCH_HAT(WardrobeItem.class, LIGHT_BLUE_SHULKER_BOX, WITCH_HAT, NO_ICON),
    YELLOW_WITCH_HAT(WardrobeItem.class, YELLOW_SHULKER_BOX, WITCH_HAT, NO_ICON),
    LIME_WITCH_HAT(WardrobeItem.class, LIME_SHULKER_BOX, WITCH_HAT, NO_ICON),
    PINK_WITCH_HAT(WardrobeItem.class, PINK_SHULKER_BOX, WITCH_HAT, NO_ICON),
    GRAY_WITCH_HAT(WardrobeItem.class, GRAY_SHULKER_BOX, WITCH_HAT, NO_ICON),
    LIGHT_GRAY_WITCH_HAT(WardrobeItem.class, LIGHT_GRAY_SHULKER_BOX, WITCH_HAT, NO_ICON),
    CYAN_WITCH_HAT(WardrobeItem.class, CYAN_SHULKER_BOX, WITCH_HAT, NO_ICON),
    PURPLE_WITCH_HAT(WardrobeItem.class, PURPLE_SHULKER_BOX, WITCH_HAT, NO_ICON),
    BLUE_WITCH_HAT(WardrobeItem.class, BLUE_SHULKER_BOX, WITCH_HAT, NO_ICON),
    BROWN_WITCH_HAT(WardrobeItem.class, BROWN_SHULKER_BOX, WITCH_HAT, NO_ICON),
    GREEN_WITCH_HAT(WardrobeItem.class, GREEN_SHULKER_BOX, WITCH_HAT, NO_ICON),
    RED_WITCH_HAT(WardrobeItem.class, RED_SHULKER_BOX, WITCH_HAT, NO_ICON),
    BLACK_WITCH_HAT(WardrobeItem.class, BLACK_SHULKER_BOX, WITCH_HAT, NO_ICON),
    CUPID_WINGS(WardrobeItem.class, FEATHER, WARDROBE_OFFHAND),
    BUTTERFLY_WINGS(WardrobeItem.class, FEATHER, WARDROBE_OFFHAND, Animation.BUTTERFLY_WINGS),
    VOTE_CANDY(VoteCandy.class, COOKIE, VOTE),
    VOTE_FIREWORK(VoteFirework.class, FIREWORK_ROCKET, VOTE),
    LUCID_LILY(Ingredient.class, AZURE_BLUET, MAYPOLE),
    PINE_CONE(Ingredient.class, SPRUCE_SAPLING, MAYPOLE),
    ORANGE_ONION(Ingredient.class, ORANGE_TULIP, MAYPOLE),
    MISTY_MOREL(Ingredient.class, WARPED_FUNGUS, MAYPOLE),
    RED_ROSE(Ingredient.class, POPPY, MAYPOLE),
    FROST_FLOWER(Ingredient.class, BLUE_ORCHID, MAYPOLE),
    HEAT_ROOT(Ingredient.class, DEAD_BUSH, MAYPOLE),
    CACTUS_BLOSSOM(Ingredient.class, CACTUS, MAYPOLE),
    PIPE_WEED(Ingredient.class, FERN, MAYPOLE),
    KINGS_PUMPKIN(Ingredient.class, CARVED_PUMPKIN, MAYPOLE),
    SPARK_SEED(Ingredient.class, BEETROOT_SEEDS, MAYPOLE),
    OASIS_WATER(Ingredient.class, LIGHT_BLUE_DYE, MAYPOLE),
    CLAMSHELL(Ingredient.class, NAUTILUS_SHELL, MAYPOLE),
    FROZEN_AMBER(Ingredient.class, EMERALD, MAYPOLE),
    CLUMP_OF_MOSS(Ingredient.class, VINE, MAYPOLE),
    FIRE_AMANITA(Ingredient.class, CRIMSON_FUNGUS, MAYPOLE),
    BOOK_OF_MAY(DummyMytem.class, BOOK, MAY),
    BEESTICK(Beestick.class, BLAZE_ROD, UTILITY),
    ENDERBALL(Enderball.class, DRAGON_EGG, UTILITY, NO_MODEL),
    // Pocket Mobs
    POCKET_ALLAY(PocketMob.class, ALLAY_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ARMADILLO(PocketMob.class, ARMADILLO_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_AXOLOTL(PocketMob.class, AXOLOTL_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_BAT(PocketMob.class, BAT_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_BEE(PocketMob.class, BEE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_BLAZE(PocketMob.class, BLAZE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_BOGGED(PocketMob.class, BOGGED_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_BREEZE(PocketMob.class, BREEZE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_CAMEL(PocketMob.class, CAMEL_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_CAMEL_HUSK(PocketMob.class, CAMEL_HUSK_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_CAT(PocketMob.class, CAT_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_CAVE_SPIDER(PocketMob.class, CAVE_SPIDER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_CHICKEN(PocketMob.class, CHICKEN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_COD(PocketMob.class, COD_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_COPPER_GOLEM(PocketMob.class, COPPER_GOLEM_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_COW(PocketMob.class, COW_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_CREAKING(PocketMob.class, CREAKING_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_CREEPER(PocketMob.class, CREEPER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_DOLPHIN(PocketMob.class, DOLPHIN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_DONKEY(PocketMob.class, DONKEY_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_DROWNED(PocketMob.class, DROWNED_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ELDER_GUARDIAN(PocketMob.class, ELDER_GUARDIAN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ENDERMAN(PocketMob.class, ENDERMAN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ENDERMITE(PocketMob.class, ENDERMITE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ENDER_DRAGON(PocketMob.class, ENDER_DRAGON_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_EVOKER(PocketMob.class, EVOKER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_FOX(PocketMob.class, FOX_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_FROG(PocketMob.class, FROG_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_FROSTBITE(PocketMob.class, FROSTBITE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_GHAST(PocketMob.class, GHAST_SPAWN_EGG, POCKET_MOB, NO_ICON),
    // Irregular
    POCKET_GIANT(PocketMob.class, ZOMBIE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_GLOW_SQUID(PocketMob.class, GLOW_SQUID_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_GOAT(PocketMob.class, GOAT_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_GUARDIAN(PocketMob.class, GUARDIAN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_HAPPY_GHAST(PocketMob.class, HAPPY_GHAST_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_HOGLIN(PocketMob.class, HOGLIN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_HORSE(PocketMob.class, HORSE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_HUSK(PocketMob.class, HUSK_SPAWN_EGG, POCKET_MOB, NO_ICON),
    // Irregular
    POCKET_ILLUSIONER(PocketMob.class, VINDICATOR_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_IRON_GOLEM(PocketMob.class, IRON_GOLEM_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_LLAMA(PocketMob.class, LLAMA_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_MAGMA_CUBE(PocketMob.class, MAGMA_CUBE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_MOOSHROOM(PocketMob.class, MOOSHROOM_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_MULE(PocketMob.class, MULE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_NAUTILUS(PocketMob.class, NAUTILUS_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_OCELOT(PocketMob.class, OCELOT_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PANDA(PocketMob.class, PANDA_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PARCHED(PocketMob.class, PARCHED_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PARROT(PocketMob.class, PARROT_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PHANTOM(PocketMob.class, PHANTOM_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PIG(PocketMob.class, PIG_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PIGLIN(PocketMob.class, PIGLIN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PIGLIN_BRUTE(PocketMob.class, PIGLIN_BRUTE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PILLAGER(PocketMob.class, PILLAGER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_POLAR_BEAR(PocketMob.class, POLAR_BEAR_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_PUFFERFISH(PocketMob.class, PUFFERFISH_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_RABBIT(PocketMob.class, RABBIT_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_RAVAGER(PocketMob.class, RAVAGER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SALMON(PocketMob.class, SALMON_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SHEEP(PocketMob.class, SHEEP_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SHULKER(PocketMob.class, SHULKER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SILVERFISH(PocketMob.class, SILVERFISH_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SKELETON(PocketMob.class, SKELETON_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SKELETON_HORSE(PocketMob.class, SKELETON_HORSE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SLIME(PocketMob.class, SLIME_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SNIFFER(PocketMob.class, SNIFFER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SNOW_GOLEM(PocketMob.class, SNOW_GOLEM_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SPIDER(PocketMob.class, SPIDER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SQUID(PocketMob.class, SQUID_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_STRAY(PocketMob.class, STRAY_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_STRIDER(PocketMob.class, STRIDER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_SULFUR_CUBE(PocketMob.class, SULFUR_CUBE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_TADPOLE(PocketMob.class, TADPOLE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_TRADER_LLAMA(PocketMob.class, TRADER_LLAMA_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_TROPICAL_FISH(PocketMob.class, TROPICAL_FISH_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_TURTLE(PocketMob.class, TURTLE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_VEX(PocketMob.class, VEX_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_VILLAGER(PocketMob.class, VILLAGER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_VINDICATOR(PocketMob.class, VINDICATOR_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_WANDERING_TRADER(PocketMob.class, WANDERING_TRADER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_WARDEN(PocketMob.class, WARDEN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_WITCH(PocketMob.class, WITCH_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_WITHER(PocketMob.class, WITHER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_WITHER_SKELETON(PocketMob.class, WITHER_SKELETON_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_WOLF(PocketMob.class, WOLF_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ZOGLIN(PocketMob.class, ZOGLIN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ZOMBIE(PocketMob.class, ZOMBIE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ZOMBIE_HORSE(PocketMob.class, ZOMBIE_HORSE_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ZOMBIE_NAUTILUS(PocketMob.class, ZOMBIE_NAUTILUS_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ZOMBIE_VILLAGER(PocketMob.class, ZOMBIE_VILLAGER_SPAWN_EGG, POCKET_MOB, NO_ICON),
    POCKET_ZOMBIFIED_PIGLIN(PocketMob.class, ZOMBIFIED_PIGLIN_SPAWN_EGG, POCKET_MOB, NO_ICON),
    // Mob Catchers
    MOB_CATCHER(MobCatcher.class, EGG, MOB_CATCHERS),
    MONSTER_CATCHER(MobCatcher.class, EGG, MOB_CATCHERS),
    ANIMAL_CATCHER(MobCatcher.class, EGG, MOB_CATCHERS),
    VILLAGER_CATCHER(MobCatcher.class, EGG, MOB_CATCHERS),
    FISH_CATCHER(MobCatcher.class, EGG, MOB_CATCHERS),
    PET_CATCHER(MobCatcher.class, EGG, MOB_CATCHERS),
    CAPTAINS_CUTLASS(CaptainsCutlass.class, WOODEN_SWORD, UTILITY),
    BLUNDERBUSS(Blunderbuss.class, IRON_PICKAXE, UTILITY),
    IRON_SCYTHE(Scythe.class, IRON_HOE, GARDENING),
    GOLDEN_SCYTHE(Scythe.class, GOLDEN_HOE, GARDENING),
    WITCH_BROOM(WitchBroom.class, WOODEN_SHOVEL, UTILITY),
    OCARINA_OF_CHIME(HyruleInstrument.class, NAUTILUS_SHELL, MUSIC_HYRULE),
    GOLDEN_BANJO(HyruleInstrument.class, WOODEN_SHOVEL, MUSIC_HYRULE),
    PAN_FLUTE(MusicalInstrument.class, STICK, MUSIC),
    TRIANGLE(MusicalInstrument.class, STICK, MUSIC),
    WOODEN_DRUM(MusicalInstrument.class, STICK, MUSIC),
    WOODEN_LUTE(MusicalInstrument.class, STICK, MUSIC),
    WOODEN_OCARINA(MusicalInstrument.class, STICK, MUSIC),
    BANJO(MusicalInstrument.class, STICK, MUSIC),
    BIT_BOY(MusicalInstrument.class, STICK, MUSIC),
    GUITAR(MusicalInstrument.class, STICK, MUSIC),
    WOODEN_HORN(MusicalInstrument.class, STICK, MUSIC),
    MUSICAL_BELL(MusicalInstrument.class, STICK, MUSIC),
    COW_BELL(MusicalInstrument.class, STICK, MUSIC),
    RAINBOW_XYLOPHONE(MusicalInstrument.class, STICK, MUSIC),
    ELECTRIC_GUITAR(MusicalInstrument.class, STICK, MUSIC),
    POCKET_PIANO(MusicalInstrument.class, STICK, MUSIC),
    ELECTRIC_PIANO(MusicalInstrument.class, STICK, MUSIC),
    SNARE_DRUM(MusicalInstrument.class, STICK, MUSIC),
    IRON_XYLOPHONE(MusicalInstrument.class, STICK, MUSIC),
    CLICKS_AND_STICKS(MusicalInstrument.class, STICK, MUSIC),
    ANGELIC_HARP(MusicalInstrument.class, STICK, MUSIC),
    KOBOLD_HEAD(WardrobeItem.class, GREEN_CONCRETE, WARDROBE_HAT, NO_ICON),
    RUBY(Ruby.class, EMERALD, CURRENCY),
    RUBY_KITTY(DummyMytem.class, EMERALD, CURRENCY),
    OK(ForbiddenMytem.class, BLUE_CONCRETE, UI),
    NO(ForbiddenMytem.class, RED_CONCRETE, 0xE240, UI),
    ON(ForbiddenMytem.class, ENDER_EYE, UI),
    OFF(ForbiddenMytem.class, ENDER_PEARL, UI),
    REDO(ForbiddenMytem.class, EGG, UI),
    HALF_HEART(ForbiddenMytem.class, NAUTILUS_SHELL, UI),
    EMPTY_HEART(ForbiddenMytem.class, NAUTILUS_SHELL, UI),
    ARROW_RIGHT(ForbiddenMytem.class, ARROW, ARROWS),
    ARROW_LEFT(ForbiddenMytem.class, ARROW, ARROWS),
    ARROW_UP(ForbiddenMytem.class, ARROW, ARROWS),
    ARROW_DOWN(ForbiddenMytem.class, ARROW, ARROWS),
    TURN_LEFT(ForbiddenMytem.class, ARROW, ARROWS),
    TURN_RIGHT(ForbiddenMytem.class, ARROW, ARROWS),
    CHECKBOX(ForbiddenMytem.class, WHITE_CONCRETE, UI),
    CHECKED_CHECKBOX(ForbiddenMytem.class, GREEN_CONCRETE, UI, Animation.CHECKBOX),
    CROSSED_CHECKBOX(ForbiddenMytem.class, BARRIER, UI, Animation.frametime(20)),
    EAGLE(ForbiddenMytem.class, FEATHER, 0xE24C, UI),
    EARTH(ForbiddenMytem.class, ENDER_PEARL, 0xE23D, UI),
    EASTER_EGG(DummyMytem.class, EGG, 0xE23C, COLLECTIBLES),
    TRAFFIC_LIGHT(ForbiddenMytem.class, YELLOW_DYE, 0xE279, UI),
    INVISIBLE_ITEM(ForbiddenMytem.class, LIGHT_GRAY_STAINED_GLASS_PANE, UI),
    PAINT_PALETTE(ForbiddenMytem.class, STICK, UI),
    PLUS_BUTTON(ForbiddenMytem.class, EGG, UI),
    MINUS_BUTTON(ForbiddenMytem.class, SNOWBALL, UI),
    INFO_BUTTON(ForbiddenMytem.class, SNOWBALL, UI),
    FLOPPY_DISK(ForbiddenMytem.class, MUSIC_DISC_CAT, UI),
    FOLDER(ForbiddenMytem.class, CHEST, UI),
    MAGNET(ForbiddenMytem.class, IRON_NUGGET, UI),
    DATA_INTEGER(ForbiddenMytem.class, REPEATER, UI),
    DATA_STRING(ForbiddenMytem.class, IRON_CHAIN, UI),
    DATA_FLOAT(ForbiddenMytem.class, REPEATER, UI),
    BOMB(ForbiddenMytem.class, IRON_CHAIN, UI),
    MOUSE(ForbiddenMytem.class, WHITE_CONCRETE, UI),
    MOUSE_LEFT(ForbiddenMytem.class, LIGHT_BLUE_CONCRETE, UI),
    MOUSE_RIGHT(ForbiddenMytem.class, RED_CONCRETE, UI),
    SHIFT_KEY(ForbiddenMytem.class, LIGHT_GRAY_CONCRETE, UI),
    THUMBS_UP(ForbiddenMytem.class, GREEN_CONCRETE, UI),
    THUMBS_DOWN(ForbiddenMytem.class, RED_CONCRETE, UI),
    EYES(ForbiddenMytem.class, ENDER_EYE, UI),
    CAVETALE_DUNGEON(ForbiddenMytem.class, SPAWNER, UI),
    RAINBOW_BUTTERFLY(ForbiddenMytem.class, FEATHER, chrarr(0xF04C, 0xF04D, 0xF04E, 0xF04F, 0xF050, 0xF051, 0xF052, 0xF053), UI, Animation.frametime(8)),
    SNOWFLAKE(ForbiddenMytem.class, SNOWBALL, chrarr(0xF054, 0xF055, 0xF056, 0xF057, 0xF058, 0xF059, 0xF05A, 0xF05B, 0xF05C, 0xF05D, 0xF05E, 0xF05F, 0xF060, 0xF061, 0xF062, 0xF063), UI, Animation.SNOWFLAKE),
    HEART(DummyMytem.class, HEART_OF_THE_SEA, chrarr(0xE241, 0xF252, 0xF253), COLLECTIBLES, Animation.HEART),
    STAR(DummyMytem.class, NETHER_STAR, 0xE24B, COLLECTIBLES),
    MOON(DummyMytem.class, YELLOW_DYE, 0xF064, COLLECTIBLES),
    GREEN_MOON(DummyMytem.class, LIME_DYE, 0xF065, COLLECTIBLES),
    LIGHTNING(DummyMytem.class, LIGHTNING_ROD, chrarr(0xF066, 0xF067, 0xF068, 0xF069, 0xF06A, 0xF06B, 0xF06C, 0xF06D, 0xF06E, 0xF06F, 0xF070, 0xF071, 0xF072, 0xF073, 0xF074, 0xF075, 0xF076, 0xF077), COLLECTIBLES, Animation.LIGHTNING),
    DICE(DiceItem.class, PLAYER_HEAD, DIE),
    DICE4(DiceItem.class, PRISMARINE_SHARD, DIE),
    DICE8(DiceItem.class, PRISMARINE_SHARD, DIE),
    DICE10(DiceItem.class, PRISMARINE_SHARD, DIE),
    DICE12(DiceItem.class, PRISMARINE_SHARD, DIE),
    DICE20(DiceItem.class, PRISMARINE_SHARD, DIE),
    DICE100(DiceItem.class, PRISMARINE_SHARD, DIE),
    DICE_1(ForbiddenMytem.class, QUARTZ_BLOCK, UI),
    DICE_2(ForbiddenMytem.class, QUARTZ_BLOCK, UI),
    DICE_3(ForbiddenMytem.class, QUARTZ_BLOCK, UI),
    DICE_4(ForbiddenMytem.class, QUARTZ_BLOCK, UI),
    DICE_5(ForbiddenMytem.class, QUARTZ_BLOCK, UI),
    DICE_6(ForbiddenMytem.class, QUARTZ_BLOCK, UI),
    DICE_ROLL(ForbiddenMytem.class, QUARTZ_BLOCK, chrarr(0xF085, 0xF086, 0xF087, 0xF088, 0xF089, 0xF08A), UI, Animation.frametime(3)),
    LETTER_A(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_B(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_C(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_D(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_E(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_F(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_G(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_H(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_I(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_J(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_K(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_L(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_M(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_N(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_O(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_P(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_Q(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_R(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_S(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_T(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_U(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_V(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_W(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_X(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_Y(GlyphItem.class, PLAYER_HEAD, LETTER),
    LETTER_Z(GlyphItem.class, PLAYER_HEAD, LETTER),
    NUMBER_0(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_1(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_2(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_3(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_4(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_5(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_6(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_7(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_8(GlyphItem.class, PLAYER_HEAD, NUMBER),
    NUMBER_9(GlyphItem.class, PLAYER_HEAD, NUMBER),
    MUSICAL_SHARP(GlyphItem.class, PLAYER_HEAD, MUSICAL),
    MUSICAL_FLAT(GlyphItem.class, PLAYER_HEAD, MUSICAL),
    EXCLAMATION_MARK(GlyphItem.class, PLAYER_HEAD, PUNCTUATION),
    QUESTION_MARK(GlyphItem.class, PLAYER_HEAD, PUNCTUATION),
    SURPRISED(ForbiddenMytem.class, SLIME_BALL, REACTION),
    HAPPY(ForbiddenMytem.class, SLIME_BALL, REACTION),
    SOB(ForbiddenMytem.class, SLIME_BALL, REACTION),
    CRY(ForbiddenMytem.class, SLIME_BALL, REACTION),
    COOL(ForbiddenMytem.class, SLIME_BALL, REACTION),
    SMILE(ForbiddenMytem.class, SLIME_BALL, REACTION),
    SMILE_UPSIDE_DOWN(ForbiddenMytem.class, SLIME_BALL, REACTION),
    FROWN(ForbiddenMytem.class, SLIME_BALL, REACTION),
    SILLY(ForbiddenMytem.class, SLIME_BALL, REACTION),
    CLOWN(ForbiddenMytem.class, SLIME_BALL, REACTION),
    STARSTRUCK(ForbiddenMytem.class, SLIME_BALL, REACTION),
    LOVE_EYES(ForbiddenMytem.class, SLIME_BALL, REACTION),
    WINK_SMILE(ForbiddenMytem.class, SLIME_BALL, REACTION),
    MIND_BLOWN(ForbiddenMytem.class, SLIME_BALL, REACTION),
    WINK(ForbiddenMytem.class, SLIME_BALL, REACTION),
    STEVE_FACE(ForbiddenMytem.class, SLIME_BALL, REACTION),
    ALEX_FACE(ForbiddenMytem.class, SLIME_BALL, REACTION),
    COW_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    CREEPER_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    ENDERMAN_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    GHAST_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    PIG_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    SHEEP_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    SKELETON_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    SLIME_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    SPIDER_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    SQUID_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    VILLAGER_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    PILLAGER_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    WITHER_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    ZOMBIE_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    WITCH_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    BLAZE_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    PIGLIN_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    WARDEN_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    HOGLIN_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    HUSK_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    VEX_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    GUARDIAN_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    DROWNED_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    PHANTOM_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    MAGMA_CUBE_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    RAVAGER_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    SILVERFISH_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    ZOGLIN_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    ZOMBIE_VILLAGER_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    WITHER_SKELETON_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    ENDER_DRAGON_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    STRAY_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    BEE_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    TEMPERATE_FROG_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    COLD_FROG_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    WARM_FROG_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    GOAT_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    CHICKEN_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    BROWN_RABBIT_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    CREAMY_HORSE_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    WOLF_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    OCELOT_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    CYAN_AXOLOTL_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    CREAMY_LLAMA_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    PANDA_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    FOX_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    STRIDER_FACE(ForbiddenMytem.class, SLIME_BALL, MOB_FACE),
    PIC_WOLF(ForbiddenMytem.class, BONE, PICTURE),
    PIC_CAT(ForbiddenMytem.class, STRING, PICTURE),
    CANDY_CORN(HalloweenCandy.class, CARROT, HALLOWEEN),
    CHOCOLATE_BAR(HalloweenCandy.class, PUMPKIN_PIE, HALLOWEEN),
    LOLLIPOP(HalloweenCandy.class, COOKIE, HALLOWEEN),
    ORANGE_CANDY(HalloweenCandy.class, COOKIE, HALLOWEEN),
    HALLOWEEN_TOKEN(HalloweenToken.class, PUMPKIN, 0xE2AC, HALLOWEEN),
    HALLOWEEN_TOKEN_2(HalloweenToken2.class, JACK_O_LANTERN, HALLOWEEN),
    CREEPER_CUSTOME_HELMET(CreeperCostume.CreeperHelmet.class, CREEPER_HEAD, CREEPER_COSTUME, NO_MODEL),
    CREEPER_CUSTOME_CHESTPLATE(CreeperCostume.CreeperChestplate.class, LEATHER_CHESTPLATE, CREEPER_COSTUME, NO_MODEL),
    CREEPER_CUSTOME_LEGGINGS(CreeperCostume.CreeperLeggings.class, LEATHER_LEGGINGS, CREEPER_COSTUME, NO_MODEL),
    CREEPER_CUSTOME_BOOTS(CreeperCostume.CreeperBoots.class, LEATHER_BOOTS, CREEPER_COSTUME, NO_MODEL),
    SPIDER_CUSTOME_HELMET(SpiderCostume.SpiderHelmet.class, PLAYER_HEAD, SPIDER_COSTUME, NO_MODEL),
    SPIDER_CUSTOME_CHESTPLATE(SpiderCostume.SpiderChestplate.class, LEATHER_CHESTPLATE, SPIDER_COSTUME, NO_MODEL),
    SPIDER_CUSTOME_LEGGINGS(SpiderCostume.SpiderLeggings.class, LEATHER_LEGGINGS, SPIDER_COSTUME, NO_MODEL),
    SPIDER_CUSTOME_BOOTS(SpiderCostume.SpiderBoots.class, LEATHER_BOOTS, SPIDER_COSTUME, NO_MODEL),
    ENDERMAN_CUSTOME_HELMET(EndermanCostume.EndermanHelmet.class, PLAYER_HEAD, ENDERMAN_COSTUME, NO_MODEL),
    ENDERMAN_CUSTOME_CHESTPLATE(EndermanCostume.EndermanChestplate.class, LEATHER_CHESTPLATE, ENDERMAN_COSTUME, NO_MODEL),
    ENDERMAN_CUSTOME_LEGGINGS(EndermanCostume.EndermanLeggings.class, LEATHER_LEGGINGS, ENDERMAN_COSTUME, NO_MODEL),
    ENDERMAN_CUSTOME_BOOTS(EndermanCostume.EndermanBoots.class, LEATHER_BOOTS, ENDERMAN_COSTUME, NO_MODEL),
    SKELETON_CUSTOME_HELMET(SkeletonCostume.SkeletonHelmet.class, SKELETON_SKULL, SKELETON_COSTUME, NO_MODEL),
    SKELETON_CUSTOME_CHESTPLATE(SkeletonCostume.SkeletonChestplate.class, LEATHER_CHESTPLATE, SKELETON_COSTUME, NO_MODEL),
    SKELETON_CUSTOME_LEGGINGS(SkeletonCostume.SkeletonLeggings.class, LEATHER_LEGGINGS, SKELETON_COSTUME, NO_MODEL),
    SKELETON_CUSTOME_BOOTS(SkeletonCostume.SkeletonBoots.class, LEATHER_BOOTS, SKELETON_COSTUME, NO_MODEL),
    CHICKEN_CUSTOME_HELMET(ChickenCostume.ChickenHelmet.class, PLAYER_HEAD, CHICKEN_COSTUME, NO_MODEL),
    CHICKEN_CUSTOME_CHESTPLATE(ChickenCostume.ChickenChestplate.class, LEATHER_CHESTPLATE, CHICKEN_COSTUME, NO_MODEL),
    CHICKEN_CUSTOME_LEGGINGS(ChickenCostume.ChickenLeggings.class, LEATHER_LEGGINGS, CHICKEN_COSTUME, NO_MODEL),
    CHICKEN_CUSTOME_BOOTS(ChickenCostume.ChickenBoots.class, LEATHER_BOOTS, CHICKEN_COSTUME, NO_MODEL),
    BEE_CUSTOME_HELMET(BeeCostume.BeeHelmet.class, PLAYER_HEAD, BEE_COSTUME, NO_MODEL),
    BEE_CUSTOME_CHESTPLATE(BeeCostume.BeeChestplate.class, LEATHER_CHESTPLATE, BEE_COSTUME, NO_MODEL),
    BEE_CUSTOME_LEGGINGS(BeeCostume.BeeLeggings.class, LEATHER_LEGGINGS, BEE_COSTUME, NO_MODEL),
    BEE_CUSTOME_BOOTS(BeeCostume.BeeBoots.class, LEATHER_BOOTS, BEE_COSTUME, NO_MODEL),
    CACTUS_CUSTOME_HELMET(CactusCostume.CactusHelmet.class, PLAYER_HEAD, CACTUS_COSTUME, NO_MODEL),
    CACTUS_CUSTOME_CHESTPLATE(CactusCostume.CactusChestplate.class, LEATHER_CHESTPLATE, CACTUS_COSTUME, NO_MODEL),
    CACTUS_CUSTOME_LEGGINGS(CactusCostume.CactusLeggings.class, LEATHER_LEGGINGS, CACTUS_COSTUME, NO_MODEL),
    CACTUS_CUSTOME_BOOTS(CactusCostume.CactusBoots.class, LEATHER_BOOTS, CACTUS_COSTUME, NO_MODEL),
    SHEEP_CUSTOME_HELMET(SheepCostume.SheepHelmet.class, PLAYER_HEAD, SHEEP_COSTUME, NO_MODEL),
    SHEEP_CUSTOME_CHESTPLATE(SheepCostume.SheepChestplate.class, LEATHER_CHESTPLATE, SHEEP_COSTUME, NO_MODEL),
    SHEEP_CUSTOME_LEGGINGS(SheepCostume.SheepLeggings.class, LEATHER_LEGGINGS, SHEEP_COSTUME, NO_MODEL),
    SHEEP_CUSTOME_BOOTS(SheepCostume.SheepBoots.class, LEATHER_BOOTS, SHEEP_COSTUME, NO_MODEL),
    FOX_CUSTOME_HELMET(FoxCostume.FoxHelmet.class, PLAYER_HEAD, FOX_COSTUME, NO_MODEL),
    FOX_CUSTOME_CHESTPLATE(FoxCostume.FoxChestplate.class, LEATHER_CHESTPLATE, FOX_COSTUME, NO_MODEL),
    FOX_CUSTOME_LEGGINGS(FoxCostume.FoxLeggings.class, LEATHER_LEGGINGS, FOX_COSTUME, NO_MODEL),
    FOX_CUSTOME_BOOTS(FoxCostume.FoxBoots.class, LEATHER_BOOTS, FOX_COSTUME, NO_MODEL),
    SCARLET_HELMET(ScarletItem.Helmet.class, PLAYER_HEAD, SCARLET),
    SCARLET_CHESTPLATE(ScarletItem.Chestplate.class, LEATHER_CHESTPLATE, SCARLET),
    SCARLET_LEGGINGS(ScarletItem.Leggings.class, LEATHER_LEGGINGS, SCARLET),
    SCARLET_BOOTS(ScarletItem.Boots.class, LEATHER_BOOTS, SCARLET),
    SCARLET_SWORD(ScarletItem.Sword.class, NETHERITE_SWORD, SCARLET, Animation.frametime(4)),
    SCARLET_SHIELD(ScarletItem.Shield.class, SHIELD, SCARLET),
    COPPER_KEY(ForbiddenMytem.class, COPPER_INGOT, KEY),
    SILVER_KEY(ForbiddenMytem.class, IRON_INGOT, KEY),
    GOLDEN_KEY(ForbiddenMytem.class, GOLD_INGOT, KEY),
    COPPER_KEYHOLE(ForbiddenMytem.class, COPPER_BLOCK, KEYHOLE),
    SILVER_KEYHOLE(ForbiddenMytem.class, IRON_BLOCK, KEYHOLE),
    GOLDEN_KEYHOLE(ForbiddenMytem.class, GOLD_BLOCK, KEYHOLE),
    COPPER_COIN(Coin.class, COPPER_INGOT, (char) 0xF0CA, chrarr(0xF0C8, 0xF0C9, 0xF0CA, 0xF0CB, 0xF0CC, 0xF0CD, 0xF0CE, 0xF0CF), COIN, Animation.SPINNING_COIN),
    SILVER_COIN(Coin.class, IRON_INGOT, (char) 0xF0D2, chrarr(0xF0D0, 0xF0D1, 0xF0D2, 0xF0D3, 0xF0D4, 0xF0D5, 0xF0D6, 0xF0D7), COIN, Animation.SPINNING_COIN),
    GOLDEN_COIN(Coin.class, GOLD_INGOT, (char) 0xF0DA, chrarr(0xF0D8, 0xF0D9, 0xF0DA, 0xF0DB, 0xF0DC, 0xF0DD, 0xF0DE, 0xF0DF), COIN, Animation.SPINNING_COIN),
    DIAMOND_COIN(Coin.class, DIAMOND, (char) 0xF0E2, chrarr(0xF0E0, 0xF0E1, 0xF0E2, 0xF0E3, 0xF0E4, 0xF0E5, 0xF0E6, 0xF0E7), COIN, Animation.SPINNING_COIN),
    RUBY_COIN(Coin.class, EMERALD, (char) 0xF0EA, chrarr(0xF0E8, 0xF0E9, 0xF0EA, 0xF0EB, 0xF0EC, 0xF0ED, 0xF0EE, 0xF0EF), COIN, Animation.SPINNING_COIN),
    GOLDEN_HOOP(Coin.class, GOLD_INGOT, chrarr(0xF0F0, 0xF0F1, 0xF0F2, 0xF0F3, 0xF0F4, 0xF0F5, 0xF0F6, 0xF0F7), COIN, Animation.SPINNING_COIN),
    EMERALD_COIN(EmeraldCoin.class, EMERALD, (char) 0xf3ed, chrarr(0xf3eb, 0xf3ec, 0xf3ed, 0xf3ee, 0xf3ef, 0xf3f0, 0xf3f1, 0xf3f2), COIN, Animation.SPINNING_COIN),
    COPPER_COIN_SHINE(ForbiddenMytem.class, COPPER_INGOT, COIN_SHINE, NO_ICON, Animation.SPINNING_COIN),
    SILVER_COIN_SHINE(ForbiddenMytem.class, IRON_INGOT, COIN_SHINE, NO_ICON, Animation.SPINNING_COIN),
    GOLDEN_COIN_SHINE(ForbiddenMytem.class, GOLD_INGOT, COIN_SHINE, NO_ICON, Animation.SPINNING_COIN),
    DIAMOND_COIN_SHINE(ForbiddenMytem.class, DIAMOND, COIN_SHINE, NO_ICON, Animation.SPINNING_COIN),
    RUBY_COIN_SHINE(ForbiddenMytem.class, EMERALD, COIN_SHINE, NO_ICON, Animation.SPINNING_COIN),
    GOLDEN_HOOP_SHINE(ForbiddenMytem.class, GOLD_INGOT, COIN_SHINE, NO_ICON, Animation.SPINNING_COIN),
    BLACK_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    RED_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    GREEN_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    BROWN_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    BLUE_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    PURPLE_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    CYAN_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    LIGHT_GRAY_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    GRAY_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    PINK_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    LIME_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    YELLOW_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    LIGHT_BLUE_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    MAGENTA_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    ORANGE_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    WHITE_PAINTBRUSH(Paintbrush.class, WOODEN_SHOVEL, PAINTBRUSH),
    RUSTY_BUCKET(ArmorPart.class, BUCKET, ARMOR_PART),
    OLD_OVEN_LID(ArmorPart.class, NETHERITE_SCRAP, ARMOR_PART),
    SOOTY_STOVE_PIPE(ArmorPart.class, BARREL, ARMOR_PART),
    FLOTSAM_CAN(ArmorPart.class, FLOWER_POT, ARMOR_PART),
    BENT_PITCHFORK(ArmorPart.class, LIGHTNING_ROD, ARMOR_PART),
    TRASH_CAN_LID(ArmorPart.class, NETHERITE_SCRAP, ARMOR_PART),
    FARAWAY_MAP(FarawayMap.class, PAPER, TECHNICAL),
    // Tree Seeds
    OAKNUT(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    BIRCH_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    SPRUCE_CONE(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    JUNGLE_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    ACACIA_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    DARK_OAK_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    AZALEA_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    SCOTCH_PINE_CONE(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    FIR_CONE(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    FANCY_OAK_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED, Animation.frametime(6)),
    FANCY_BIRCH_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED, Animation.frametime(6)),
    FANCY_SPRUCE_CONE(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED, Animation.frametime(6)),
    BROWN_MUSHROOM_SPAWN(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    CACTUS_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    CHERRY_PIT(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    CRIMSON_SPORE(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    MYSTERY_SEED(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    RED_MUSHROOM_SPAWN(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    WARPED_SPORE(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    MANGROVE_POD(TreeSeed.class, BEETROOT_SEEDS, TREE_SEED),
    //
    EMPTY_FLASK(DummyMytem.class, GLASS_BOTTLE, POTIONS),
    POTION_FLASK(PotionFlask.class, POTION, POTIONS),
    TETRIS_I(DummyMytem.class, SAND, 0xF11D, TETRIS),
    TETRIS_O(DummyMytem.class, SAND, 0xF11E, TETRIS),
    TETRIS_T(DummyMytem.class, SAND, 0xF11F, TETRIS),
    TETRIS_L(DummyMytem.class, SAND, 0xF120, TETRIS),
    TETRIS_J(DummyMytem.class, SAND, 0xF121, TETRIS),
    TETRIS_S(DummyMytem.class, SAND, 0xF122, TETRIS),
    TETRIS_Z(DummyMytem.class, SAND, 0xF123, TETRIS),
    GOLDEN_CUP(Trophy.class, GOLD_INGOT, TROPHY),
    SILVER_CUP(Trophy.class, IRON_INGOT, TROPHY),
    BRONZE_CUP(Trophy.class, COPPER_INGOT, TROPHY),
    PARTICIPATION_CUP(Trophy.class, BLUE_CONCRETE, TROPHY),
    GOLD_MEDAL(Trophy.class, GOLD_NUGGET, TROPHY),
    SILVER_MEDAL(Trophy.class, IRON_NUGGET, TROPHY),
    BRONZE_MEDAL(Trophy.class, COPPER_INGOT, TROPHY),
    PARTICIPATION_MEDAL(Trophy.class, BLUE_WOOL, TROPHY),
    GOLD_EASTER_TROPHY(Trophy.class, EGG, TROPHY),
    SILVER_EASTER_TROPHY(Trophy.class, EGG, TROPHY),
    BRONZE_EASTER_TROPHY(Trophy.class, EGG, TROPHY),
    PARTICIPATION_EASTER_TROPHY(Trophy.class, EGG, TROPHY),
    GOLD_VERTIGO_TROPHY(Trophy.class, LAVA_BUCKET, TROPHY),
    SILVER_VERTIGO_TROPHY(Trophy.class, BUCKET, TROPHY),
    BRONZE_VERTIGO_TROPHY(Trophy.class, WATER_BUCKET, TROPHY),
    PARTICIPATION_VERTIGO_TROPHY(Trophy.class, BUCKET, TROPHY),
    GOLD_LADDER_TROPHY(Trophy.class, LADDER, TROPHY),
    SILVER_LADDER_TROPHY(Trophy.class, LADDER, TROPHY),
    BRONZE_LADDER_TROPHY(Trophy.class, LADDER, TROPHY),
    PARTICIPATION_LADDER_TROPHY(Trophy.class, LADDER, TROPHY),
    GOLD_CAVEPAINT_TROPHY(Trophy.class, PAINTING, TROPHY),
    SILVER_CAVEPAINT_TROPHY(Trophy.class, PAINTING, TROPHY),
    BRONZE_CAVEPAINT_TROPHY(Trophy.class, PAINTING, TROPHY),
    PARTICIPATION_CAVEPAINT_TROPHY(Trophy.class, PAINTING, TROPHY),
    GOLD_RED_GREEN_LIGHT_TROPHY(Trophy.class, GOLD_INGOT, TROPHY),
    SILVER_RED_GREEN_LIGHT_TROPHY(Trophy.class, IRON_INGOT, TROPHY),
    BRONZE_RED_GREEN_LIGHT_TROPHY(Trophy.class, COPPER_INGOT, TROPHY),
    PART_RED_GREEN_LIGHT_TROPHY(Trophy.class, BLUE_CONCRETE, TROPHY),
    GOLD_HIDE_AND_SEEK_TROPHY(Trophy.class, GOLD_INGOT, TROPHY),
    SILVER_HIDE_AND_SEEK_TROPHY(Trophy.class, IRON_INGOT, TROPHY),
    BRONZE_HIDE_AND_SEEK_TROPHY(Trophy.class, COPPER_INGOT, TROPHY),
    PART_HIDE_AND_SEEK_TROPHY(Trophy.class, BLUE_CONCRETE, TROPHY),
    GOLD_VOTE_TROPHY(Trophy.class, GOLD_INGOT, TROPHY),
    SILVER_VOTE_TROPHY(Trophy.class, IRON_INGOT, TROPHY),
    BRONZE_VOTE_TROPHY(Trophy.class, COPPER_INGOT, TROPHY),
    PART_VOTE_TROPHY(Trophy.class, BLUE_CONCRETE, TROPHY),
    GOLDEN_SPLEEF_TROPHY(Trophy.class, GOLDEN_SHOVEL, TROPHY),
    SILVER_SPLEEF_TROPHY(Trophy.class, IRON_SHOVEL, TROPHY),
    BRONZE_SPLEEF_TROPHY(Trophy.class, STONE_SHOVEL, TROPHY),
    BLUE_SPLEEF_TROPHY(Trophy.class, WOODEN_SHOVEL, TROPHY),
    GOLDEN_END_FIGHT_TROPHY(Trophy.class, GOLDEN_SWORD, TROPHY),
    SILVER_END_FIGHT_TROPHY(Trophy.class, GOLDEN_SWORD, TROPHY),
    BRONZE_END_FIGHT_TROPHY(Trophy.class, GOLDEN_SWORD, TROPHY),
    BLUE_END_FIGHT_TROPHY(Trophy.class, GOLDEN_SWORD, TROPHY),
    GOLDEN_ENDERBALL_TROPHY(Trophy.class, GOLDEN_BOOTS, TROPHY),
    SILVER_ENDERBALL_TROPHY(Trophy.class, IRON_BOOTS, TROPHY),
    BRONZE_ENDERBALL_TROPHY(Trophy.class, CHAINMAIL_BOOTS, TROPHY),
    BLUE_ENDERBALL_TROPHY(Trophy.class, LEATHER_BOOTS, TROPHY),
    PHOTO(Photo.class, FILLED_MAP, PHOTOS),
    DEBUG(DummyMytem.class, DIAMOND, UTILITY),
    MOBSLAYER(LegacyMobslayer.class, NETHERITE_SWORD, MOBSLAYERS),
    MOBSLAYER2(LegacyMobslayer.class, NETHERITE_SWORD, MOBSLAYERS),
    MOBSLAYER3(LegacyMobslayer.class, NETHERITE_SWORD, MOBSLAYERS),
    BINGO_BUKKIT(BingoBukkit.class, WOODEN_PICKAXE, BINGO_BUKKITS),
    GOLD_BINGO_BUKKIT(BingoBukkit.class, WOODEN_PICKAXE, BINGO_BUKKITS),
    DIAMOND_BINGO_BUKKIT(BingoBukkit.class, WOODEN_PICKAXE, BINGO_BUKKITS),
    SEALED_CAVEBOY(SealedCaveboy.class, WOODEN_SHOVEL, CAVEBOY),
    CAVEBOY_TICTACTOE(Caveboy.class, IRON_SHOVEL, CAVEBOY),
    CAVEBOY_TNTSWEEP(Caveboy.class, IRON_SHOVEL, CAVEBOY),
    CAVEBOY_MEMORY(Caveboy.class, IRON_SHOVEL, CAVEBOY),
    CAVEBOY_GEMS(Caveboy.class, IRON_SHOVEL, CAVEBOY),
    COLORFALL_HOURGLASS(Hourglass.class, CLOCK, HOURGLASS, Animation.HOURGLASS),
    MOONLIGHT_HOURGLASS(Hourglass.class, CLOCK, HOURGLASS, Animation.HOURGLASS),
    ATMOSPHERE_HOURGLASS(Hourglass.class, CLOCK, HOURGLASS, Animation.HOURGLASS),
    CLIMATE_HOURGLASS(Hourglass.class, CLOCK, HOURGLASS, Animation.HOURGLASS),
    STRUCTURE_FINDER(Finder.class, COMPASS, FINDER),
    SECRET_FINDER(Finder.class, COMPASS, FINDER),
    MYSTIC_FINDER(Finder.class, COMPASS, FINDER),
    MASTER_FINDER(Finder.class, COMPASS, FINDER),
    EMPTY_LUMINATOR(Luminator.class, IRON_PICKAXE, UTILITY),
    LUMINATOR(Luminator.class, IRON_PICKAXE, UTILITY, Animation.frametime(2)),
    DEFLECTOR_SHIELD(DeflectorShield.class, SHIELD, DEFLECTOR),
    RETURN_SHIELD(DeflectorShield.class, SHIELD, DEFLECTOR),
    VENGEANCE_SHIELD(DeflectorShield.class, SHIELD, DEFLECTOR),
    GOLDEN_QUIVER(EquipmentItem.class, STICK, EQUIP_QUIVER),
    STEEL_QUIVER(EquipmentItem.class, STICK, EQUIP_QUIVER),
    WOODEN_QUIVER(EquipmentItem.class, STICK, EQUIP_QUIVER),
    EARTH_BROADSWORD(EquipmentItem.class, IRON_SWORD, EQUIP_BROADSWORD),
    ICE_BROADSWORD(EquipmentItem.class, IRON_SWORD, EQUIP_BROADSWORD),
    STEEL_BROADSWORD(EquipmentItem.class, IRON_SWORD, EQUIP_BROADSWORD),
    SERRATED_BROADSWORD(EquipmentItem.class, IRON_SWORD, EQUIP_BROADSWORD),
    GOLDEN_BROADSWORD(EquipmentItem.class, GOLDEN_SWORD, EQUIP_BROADSWORD),
    GILDED_STEEL_HAMMER(EquipmentItem.class, IRON_AXE, EQUIP_HAMMER),
    STEEL_HAMMER(EquipmentItem.class, IRON_AXE, EQUIP_HAMMER),
    WOODEN_MALLET(EquipmentItem.class, WOODEN_AXE, EQUIP_HAMMER),
    GILDED_STEEL_MALLET(EquipmentItem.class, IRON_AXE, EQUIP_HAMMER),
    STEEL_MALLET(EquipmentItem.class, IRON_AXE, EQUIP_HAMMER),
    WOODEN_HAMMER(EquipmentItem.class, WOODEN_AXE, EQUIP_HAMMER),
    GILDED_STEEL_CUTLASS(EquipmentItem.class, IRON_SWORD, EQUIP_CUTLASS),
    FIRE_CUTLASS(EquipmentItem.class, IRON_SWORD, EQUIP_CUTLASS),
    COPPER_CUTLASS(EquipmentItem.class, IRON_SWORD, EQUIP_CUTLASS),
    EARTH_CUTLASS(EquipmentItem.class, IRON_SWORD, EQUIP_CUTLASS),
    WATER_CUTLASS(EquipmentItem.class, IRON_SWORD, EQUIP_CUTLASS),
    SERRATED_STEEL_CUTLASS(EquipmentItem.class, IRON_SWORD, EQUIP_CUTLASS),
    GILDED_STEEL_SWORD(EquipmentItem.class, IRON_SWORD, EQUIP_SWORD),
    STEEL_KATANA(EquipmentItem.class, IRON_SWORD, EQUIP_SWORD),
    ICE_SWORD(EquipmentItem.class, IRON_SWORD, EQUIP_SWORD),
    SERRATED_STEEL_SWORD(EquipmentItem.class, IRON_SWORD, EQUIP_SWORD),
    FIRE_SWORD(EquipmentItem.class, IRON_SWORD, EQUIP_SWORD),
    STEEL_SWORD(EquipmentItem.class, IRON_SWORD, EQUIP_SWORD),
    COPPER_SWORD(EquipmentItem.class, IRON_SWORD, EQUIP_SWORD),
    GILDED_WOODEN_BOW(EquipmentItem.class, BOW, EQUIP_BOW),
    WOODEN_BOW(EquipmentItem.class, BOW, EQUIP_BOW),
    WOODEN_COMPOSITE_BOW(EquipmentItem.class, BOW, EQUIP_BOW),
    GOLDEN_COMPOSITE_BOW(EquipmentItem.class, BOW, EQUIP_BOW),
    STEEL_COMPOSITE_BOW(EquipmentItem.class, BOW, EQUIP_BOW),
    WOODEN_CROSSBOW(EquipmentItem.class, BOW, EQUIP_BOW),
    VIOLET_BATTLE_SCYTHE(EquipmentItem.class, IRON_AXE, EQUIP_SCYTHE),
    GOLDEN_BATTLE_SCYTHE(EquipmentItem.class, GOLDEN_AXE, EQUIP_SCYTHE),
    IRON_BATTLE_SCYTHE(EquipmentItem.class, IRON_AXE, EQUIP_SCYTHE),
    IRON_GRAND_BATTLE_SCYTHE(EquipmentItem.class, IRON_AXE, EQUIP_SCYTHE),
    STEEL_BATTLE_SCYTHE(EquipmentItem.class, IRON_AXE, EQUIP_SCYTHE),
    TURQUOISE_BATTLE_SCYTHE(EquipmentItem.class, IRON_AXE, EQUIP_SCYTHE),
    RUSTY_DAGGER(EquipmentItem.class, IRON_SWORD, EQUIP_DAGGER),
    SERRATED_STEEL_DAGGER(EquipmentItem.class, IRON_SWORD, EQUIP_DAGGER),
    COPPER_DAGGER(EquipmentItem.class, IRON_SWORD, EQUIP_DAGGER),
    STEEL_NINJA_SAIS(EquipmentItem.class, IRON_SWORD, EQUIP_DAGGER),
    GILDED_STEEL_DAGGER(EquipmentItem.class, IRON_SWORD, EQUIP_DAGGER),
    STEEL_DAGGER(EquipmentItem.class, IRON_SWORD, EQUIP_DAGGER),
    ICE_WHIP(EquipmentItem.class, LEAD, EQUIP_WHIP),
    GREEN_FLAIL(EquipmentItem.class, IRON_AXE, EQUIP_WHIP),
    FIRE_WHIP(EquipmentItem.class, LEAD, EQUIP_WHIP),
    CHAIN_WHIP(EquipmentItem.class, LEAD, EQUIP_WHIP),
    LEATHER_WHIP(EquipmentItem.class, LEAD, EQUIP_WHIP),
    EARTH_WHIP(EquipmentItem.class, LEAD, EQUIP_WHIP),
    SPIKED_STEEL_ROUND_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    CLOVER_ROUND_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    FIRE_KITE_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    WATER_WANKEL_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    FIRE_WANKEL_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    ICE_WANKEL_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    COPPER_WANKEL_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    CLOVER_WANKEL_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    COPPER_ROUND_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    COATED_KITE_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    STEEL_ROUND_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    EARTH_WANKEL_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    STEEL_KITE_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    COPPER_KITE_SHIELD(EquipmentItem.class, SHIELD, EQUIP_SHIELD),
    GILDED_IRON_BATTLE_AXE(EquipmentItem.class, IRON_AXE, EQUIP_AXE),
    SMALL_IRON_HATCHET(EquipmentItem.class, IRON_HELMET, EQUIP_AXE),
    IRON_HATCHET(EquipmentItem.class, IRON_HELMET, EQUIP_AXE),
    IRON_BROAD_AXE(EquipmentItem.class, IRON_AXE, EQUIP_AXE),
    GILDED_IRON_MAUL(EquipmentItem.class, IRON_AXE, EQUIP_AXE),
    STEEL_TRIDENT(EquipmentItem.class, TRIDENT, EQUIP_SPEAR),
    GOLDEN_TRIDENT(EquipmentItem.class, TRIDENT, EQUIP_SPEAR),
    WOODEN_JAVELIN(EquipmentItem.class, TRIDENT, EQUIP_SPEAR),
    STEEL_SPEAR(EquipmentItem.class, TRIDENT, EQUIP_SPEAR),
    STEEL_JAVELIN(EquipmentItem.class, TRIDENT, EQUIP_SPEAR),
    SPIKED_WOODEN_CLUB(EquipmentItem.class, WOODEN_AXE, EQUIP_MACE),
    IRON_MACE(EquipmentItem.class, IRON_AXE, EQUIP_MACE),
    SPIKED_IRON_MACE(EquipmentItem.class, IRON_AXE, EQUIP_MACE),
    GILDED_BAT(EquipmentItem.class, GOLDEN_AXE, EQUIP_MACE),
    WOODEN_MACE(EquipmentItem.class, WOODEN_AXE, EQUIP_MACE),
    WOODEN_BAT(EquipmentItem.class, WOODEN_AXE, EQUIP_MACE),
    VIOLET_DOUBLE_POLEARM(EquipmentItem.class, IRON_SWORD, EQUIP_POLEARM),
    STEEL_POLEARM(EquipmentItem.class, IRON_SWORD, EQUIP_POLEARM),
    GOLDEN_NECKLACE_AMETHYSTS(EquipmentItem.class, GOLD_INGOT, EQUIP_NECKLACE),
    GOLDEN_NECKLACE_DIAMONDS(EquipmentItem.class, GOLD_INGOT, EQUIP_NECKLACE),
    GOLDEN_NECKLACE_JADE(EquipmentItem.class, GOLD_INGOT, EQUIP_NECKLACE),
    LEATHER_COLLAR_GOLD_CROSS(EquipmentItem.class, IRON_INGOT, EQUIP_NECKLACE),
    GOLDEN_COLLAR(EquipmentItem.class, GOLD_INGOT, EQUIP_NECKLACE),
    SILVER_NECKLACE_PEARL(EquipmentItem.class, IRON_INGOT, EQUIP_NECKLACE),
    LEATHER_COLLAR(EquipmentItem.class, IRON_INGOT, EQUIP_NECKLACE),
    SILVER_NECKLACE_HEART(EquipmentItem.class, IRON_INGOT, EQUIP_NECKLACE),
    LEATHER_COLLAR_DIAMOND_SHARD(EquipmentItem.class, IRON_INGOT, EQUIP_NECKLACE),
    GREEN_DECORATED_IRON_HELMET(EquipmentItem.class, IRON_HELMET, EQUIP_HELMET),
    DECORATED_GILDED_KING_HELMET(EquipmentItem.class, GOLDEN_HELMET, EQUIP_HELMET),
    BLUE_DECORATED_IRON_HELMET(EquipmentItem.class, IRON_HELMET, EQUIP_HELMET),
    RED_DECORATED_IRON_HELMET(EquipmentItem.class, IRON_HELMET, EQUIP_HELMET),
    GOLDEN_HUGE_DIAMOND_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    SILVER_LINCHPIN_RING(EquipmentItem.class, IRON_NUGGET, EQUIP_RING),
    GOLDEN_HEART_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    SILVER_BERYL_RING(EquipmentItem.class, IRON_NUGGET, EQUIP_RING),
    GOLDEN_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    SILVER_RUBY_RING(EquipmentItem.class, IRON_NUGGET, EQUIP_RING),
    SILVER_OPAL_RING(EquipmentItem.class, IRON_NUGGET, EQUIP_RING),
    GOLDEN_AMETHYST_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    GOLDEN_BIG_PEARL_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    GOLDEN_DIAMOND_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    GOLDEN_BIG_HEART_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    SILVER_DIAMOND_RING(EquipmentItem.class, IRON_NUGGET, EQUIP_RING),
    GOLDEN_PEARL_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    SILVER_AND_GOLD_RINGS(EquipmentItem.class, IRON_NUGGET, EQUIP_RING),
    SILVER_RING_MISSING_GEM(EquipmentItem.class, IRON_NUGGET, EQUIP_RING),
    GOLDEN_EMERALD_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    SILVER_SHIELD_RING(EquipmentItem.class, SHIELD, EQUIP_RING),
    SILVER_BIG_SHIELD_RING(EquipmentItem.class, SHIELD, EQUIP_RING),
    SILVER_RING(EquipmentItem.class, IRON_NUGGET, EQUIP_RING),
    GOLDEN_RUBY_RING(EquipmentItem.class, GOLD_NUGGET, EQUIP_RING),
    FIRE_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    RED_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    ICE_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    BLUE_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    BLUE_SPARK_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    PURPLE_SPARK_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    EARTH_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    WATER_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    PURPLE_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    RED_SPARK_WAND(EquipmentItem.class, STICK, EQUIP_WAND),
    SMALL_RED_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    RED_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    BLUE_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    ORANGE_HOODED_CLOAK(EquipmentItem.class, IRON_HELMET, EQUIP_CLOAK),
    SMALL_EARTH_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    RED_HOODED_CLOAK(EquipmentItem.class, IRON_HELMET, EQUIP_CLOAK),
    FIRE_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    BLUE_FUR_COLLAR_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    EARTH_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    WATER_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    SMALL_ICE_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    ORANGE_FUR_COLOR_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    SMALL_ORANGE_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    SMALL_WATER_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    RED_FUR_COLLAR_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    BLUE_HOODED_CLOAK(EquipmentItem.class, IRON_HELMET, EQUIP_CLOAK),
    ORANGE_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    ICE_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    SMALL_FIRE_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    SMALL_BLUE_CLOAK(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_CLOAK),
    WATER_SCEPTER(EquipmentItem.class, STICK, EQUIP_SCEPTER),
    EARTH_SCEPTER(EquipmentItem.class, STICK, EQUIP_SCEPTER),
    FIRE_SCEPTER(EquipmentItem.class, STICK, EQUIP_SCEPTER),
    ICE_SCEPTER(EquipmentItem.class, STICK, EQUIP_SCEPTER),
    EARTH_STAFF(EquipmentItem.class, STICK, EQUIP_STAFF),
    ICE_STAFF(EquipmentItem.class, STICK, EQUIP_STAFF),
    FIRE_STAFF(EquipmentItem.class, STICK, EQUIP_STAFF),
    WATER_STAFF(EquipmentItem.class, STICK, EQUIP_STAFF),
    WATER_CANE(EquipmentItem.class, STICK, EQUIP_CANE),
    FIRE_CANE(EquipmentItem.class, STICK, EQUIP_CANE),
    ICE_CANE(EquipmentItem.class, STICK, EQUIP_CANE),
    EARTH_CANE(EquipmentItem.class, STICK, EQUIP_CANE),
    GILDED_LORD_GAUNTLETS(EquipmentItem.class, GOLDEN_BOOTS, EQUIP_GILDED_LORD_SET),
    GILDED_LORD_CHESTPLATE(EquipmentItem.class, GOLDEN_CHESTPLATE, EQUIP_GILDED_LORD_SET),
    GILDED_LORD_HELMET(EquipmentItem.class, GOLDEN_HELMET, EQUIP_GILDED_LORD_SET),
    GILDED_LORD_GREAVES(EquipmentItem.class, GOLDEN_LEGGINGS, EQUIP_GILDED_LORD_SET),
    GILDED_LORD_SABATONS(EquipmentItem.class, GOLDEN_BOOTS, EQUIP_GILDED_LORD_SET),
    TURQUOISE_CLOTH_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_TURQUOISE_CLOTH_SET),
    TURQUOISE_CLOTH_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_TURQUOISE_CLOTH_SET),
    TURQUOISE_CLOTH_HAT(EquipmentItem.class, LEATHER_HELMET, EQUIP_TURQUOISE_CLOTH_SET),
    TURQUOISE_CLOTH_SNEAKERS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_TURQUOISE_CLOTH_SET),
    TURQUOISE_CLOTH_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_TURQUOISE_CLOTH_SET),
    YELLOW_WINGED_CLOTH_CAP(EquipmentItem.class, LEATHER_HELMET, EQUIP_YELLOW_WINGED_CLOTH_SET),
    YELLOW_WINGED_CLOTH_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_YELLOW_WINGED_CLOTH_SET),
    YELLOW_WINGED_CLOTH_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_YELLOW_WINGED_CLOTH_SET),
    YELLOW_WINGED_CLOTH_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_YELLOW_WINGED_CLOTH_SET),
    YELLOW_WINGED_CLOTH_SNEAKERS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_YELLOW_WINGED_CLOTH_SET),
    STUDDED_LEATHER_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_STUDDED_LEATHER_SET),
    STUDDED_LEATHER_BOOTS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_STUDDED_LEATHER_SET),
    STUDDED_LEATHER_HELMET(EquipmentItem.class, LEATHER_HELMET, EQUIP_STUDDED_LEATHER_SET),
    STUDDED_LEATHER_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_STUDDED_LEATHER_SET),
    STUDDED_LEATHER_CHESTPLATE(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_STUDDED_LEATHER_SET),
    ORANGE_CLOTH_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_ORANGE_CLOTH_SET),
    ORANGE_CLOTH_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_ORANGE_CLOTH_SET),
    ORANGE_CLOTH_HOOD(EquipmentItem.class, LEATHER_HELMET, EQUIP_ORANGE_CLOTH_SET),
    ORANGE_CLOTH_SNEAKERS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_ORANGE_CLOTH_SET),
    ORANGE_CLOTH_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_ORANGE_CLOTH_SET),
    PEACH_CLOTH_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_PEACH_CLOTH_SET),
    PEACH_CLOTH_SNEAKERS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_PEACH_CLOTH_SET),
    PEACH_CLOTH_HOOD(EquipmentItem.class, LEATHER_HELMET, EQUIP_PEACH_CLOTH_SET),
    PEACH_CLOTH_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_PEACH_CLOTH_SET),
    PEACH_CLOTH_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_PEACH_CLOTH_SET),
    IRON_KNIGHT_HELMET(EquipmentItem.class, IRON_HELMET, EQUIP_IRON_KNIGHT_SET),
    IRON_KNIGHT_GREAVES(EquipmentItem.class, IRON_LEGGINGS, EQUIP_IRON_KNIGHT_SET),
    IRON_KNIGHT_SABATONS(EquipmentItem.class, IRON_BOOTS, EQUIP_IRON_KNIGHT_SET),
    IRON_KNIGHT_GAUNTLETS(EquipmentItem.class, IRON_BOOTS, EQUIP_IRON_KNIGHT_SET),
    IRON_KNIGHT_CHESTPLATE(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_IRON_KNIGHT_SET),
    PINK_WINGED_CLOTH_HAT(EquipmentItem.class, LEATHER_HELMET, EQUIP_PINK_WINGED_CLOTH_SET),
    PINK_WINGED_CLOTH_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_PINK_WINGED_CLOTH_SET),
    PINK_WINGED_CLOTH_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_PINK_WINGED_CLOTH_SET),
    PINK_WINGED_CLOTH_SNEAKERS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_PINK_WINGED_CLOTH_SET),
    PINK_WINGED_CLOTH_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_PINK_WINGED_CLOTH_SET),
    GREEN_FEATHER_CLOTH_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_GREEN_FEATHER_SET),
    GREEN_FEATHER_CLOTH_CAP(EquipmentItem.class, LEATHER_HELMET, EQUIP_GREEN_FEATHER_SET),
    GREEN_FEATHER_CLOTH_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_GREEN_FEATHER_SET),
    GREEN_FEATHER_CLOTH_SNEAKERS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_GREEN_FEATHER_SET),
    GREEN_FEATHER_CLOTH_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_GREEN_FEATHER_SET),
    FINE_IRON_GAUNTLETS(EquipmentItem.class, IRON_BOOTS, EQUIP_FINE_IRON_SET),
    FINE_IRON_CHESTPLATE(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_FINE_IRON_SET),
    FINE_IRON_SABATONS(EquipmentItem.class, IRON_BOOTS, EQUIP_FINE_IRON_SET),
    FINE_IRON_GREAVES(EquipmentItem.class, IRON_LEGGINGS, EQUIP_FINE_IRON_SET),
    FINE_IRON_HELMET(EquipmentItem.class, IRON_HELMET, EQUIP_FINE_IRON_SET),
    GILDED_KING_SABATONS(EquipmentItem.class, GOLDEN_BOOTS, EQUIP_GILDED_KING_SET),
    GILDED_KING_GREAVES(EquipmentItem.class, GOLDEN_LEGGINGS, EQUIP_GILDED_KING_SET),
    GILDED_KING_GAUNTLETS(EquipmentItem.class, GOLDEN_BOOTS, EQUIP_GILDED_KING_SET),
    GILDED_KING_CHESTPLATE(EquipmentItem.class, GOLDEN_CHESTPLATE, EQUIP_GILDED_KING_SET),
    GILDED_KING_HELMET(EquipmentItem.class, GOLDEN_HELMET, EQUIP_GILDED_KING_SET),
    SIMPLE_LEATHER_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_SIMPLE_LEATHER_SET),
    SIMPLE_LEATHER_VEST(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_SIMPLE_LEATHER_SET),
    SIMPLE_LEATHER_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_SIMPLE_LEATHER_SET),
    SIMPLE_LEATHER_BOOTS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_SIMPLE_LEATHER_SET),
    SIMPLE_LEATHER_CAP(EquipmentItem.class, LEATHER_HELMET, EQUIP_SIMPLE_LEATHER_SET),
    BASIC_IRON_GREAVES(EquipmentItem.class, IRON_LEGGINGS, EQUIP_BASIC_IRON_SET),
    BASIC_IRON_CHESTPLATE(EquipmentItem.class, IRON_CHESTPLATE, EQUIP_BASIC_IRON_SET),
    BASIC_IRON_HELMET(EquipmentItem.class, IRON_HELMET, EQUIP_BASIC_IRON_SET),
    BASIC_IRON_SABATONS(EquipmentItem.class, IRON_BOOTS, EQUIP_BASIC_IRON_SET),
    BASIC_IRON_GAUNTLETS(EquipmentItem.class, IRON_BOOTS, EQUIP_BASIC_IRON_SET),
    BLUE_CLOTH_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_BLUE_CLOTH_SET),
    BLUE_CLOTH_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_BLUE_CLOTH_SET),
    BLUE_CLOTH_HOOD(EquipmentItem.class, LEATHER_HELMET, EQUIP_BLUE_CLOTH_SET),
    BLUE_CLOTH_SNEAKERS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_BLUE_CLOTH_SET),
    BLUE_CLOTH_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_BLUE_CLOTH_SET),
    FINE_LEATHER_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_FINE_LEATHER_SET),
    FINE_LEATHER_BOOTS(EquipmentItem.class, LEATHER_BOOTS, EQUIP_FINE_LEATHER_SET),
    FINE_LEATHER_VEST(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_FINE_LEATHER_SET),
    FINE_LEATHER_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_FINE_LEATHER_SET),
    FINE_LEATHER_HELMET(EquipmentItem.class, LEATHER_HELMET, EQUIP_FINE_LEATHER_SET),
    BLUE_JESTER_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_BLUE_JESTER_SET),
    BLUE_JESTER_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_BLUE_JESTER_SET),
    BLUE_JESTER_HAT(EquipmentItem.class, LEATHER_HELMET, EQUIP_BLUE_JESTER_SET),
    BLUE_JESTER_SHOES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_BLUE_JESTER_SET),
    BLUE_JESTER_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_BLUE_JESTER_SET),
    RED_JESTER_GLOVES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_RED_JESTER_SET),
    RED_JESTER_HAT(EquipmentItem.class, LEATHER_HELMET, EQUIP_RED_JESTER_SET),
    RED_JESTER_TUNIC(EquipmentItem.class, LEATHER_CHESTPLATE, EQUIP_RED_JESTER_SET),
    RED_JESTER_SHOES(EquipmentItem.class, LEATHER_BOOTS, EQUIP_RED_JESTER_SET),
    RED_JESTER_PANTS(EquipmentItem.class, LEATHER_LEGGINGS, EQUIP_RED_JESTER_SET),
    // Flags, ids transferred from Core
    ARGENTINA(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE1A8, COUNTRY_FLAG, 32),
    AUSTRALIA(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE164, COUNTRY_FLAG, 32),
    AUSTRIA(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE10B, COUNTRY_FLAG, 32),
    BELGIUM(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE10C, COUNTRY_FLAG, 32),
    BRITAIN(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE106, COUNTRY_FLAG, 32),
    CANADA(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE163, COUNTRY_FLAG, 32),
    DENMARK(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE10D, COUNTRY_FLAG, 32),
    ENGLAND(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE11B, COUNTRY_FLAG, 32),
    EUROPE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE10E, COUNTRY_FLAG, 32),
    FINLAND(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE1A6, COUNTRY_FLAG, 32),
    FRANCE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE10F, COUNTRY_FLAG, 32),
    GERMANY(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE110, COUNTRY_FLAG, 32),
    IRELAND(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE111, COUNTRY_FLAG, 32),
    ITALY(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE112, COUNTRY_FLAG, 32),
    JAPAN(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE1A7, COUNTRY_FLAG, 32),
    MEXICO(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE108, COUNTRY_FLAG, 32),
    NETHERLANDS(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE165, COUNTRY_FLAG, 32),
    NORWAY(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE113, COUNTRY_FLAG, 32),
    POLAND(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE114, COUNTRY_FLAG, 32),
    SPAIN(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE107, COUNTRY_FLAG, 32),
    SWEDEN(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE115, COUNTRY_FLAG, 32),
    SWITZERLAND(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE116, COUNTRY_FLAG, 16),
    UKRAINE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE166, COUNTRY_FLAG, 32),
    USA(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE109, COUNTRY_FLAG, 32),
    // Pride Flags
    PRIDE_FLAG(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE119, PRIDE_FLAGS, 32),
    BI_FLAG(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE1A5, PRIDE_FLAGS, 32),
    TRANS_PRIDE_FLAG(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xE11A, PRIDE_FLAGS, 32),
    AGENDER_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF299, PRIDE_FLAGS, 32),
    AROMANTIC_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF300, PRIDE_FLAGS, 32),
    ASEXUAL_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF301, PRIDE_FLAGS, 32),
    GAY_MALE_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF302, PRIDE_FLAGS, 32),
    GENDERFLUID_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF303, PRIDE_FLAGS, 32),
    INTERSEX_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF304, PRIDE_FLAGS, 32),
    NONBINARY_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF305, PRIDE_FLAGS, 32),
    LESBIAN_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF306, PRIDE_FLAGS, 32),
    PANSEXUAL_PRIDE(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF307, PRIDE_FLAGS, 32),
    // Fun Flags
    PIRATE_FLAG(WardrobeItem.class, MOJANG_BANNER_PATTERN, 0xF30A, FUN_FLAGS, 32),
    // April
    APRIL_FOOLS(ForbiddenMytem.class, CARROT, JOKE),
    // Spleef
    COPPER_SPLEEF_SHOVEL(SpleefShovel.class, IRON_SHOVEL, SPLEEF_SHOVEL),
    IRON_SPLEEF_SHOVEL(SpleefShovel.class, GOLDEN_SHOVEL, SPLEEF_SHOVEL),
    GOLDEN_SPLEEF_SHOVEL(SpleefShovel.class, DIAMOND_SHOVEL, SPLEEF_SHOVEL),
    DIAMOND_SPLEEF_SHOVEL(SpleefShovel.class, DIAMOND_SHOVEL, SPLEEF_SHOVEL),
    // Butterfly
    BLUE_BUTTERFLY(WardrobeItem.class, FEATHER, chrarr(0xF26F, 0xF270, 0xF271, 0xF272, 0xF273, 0xF274), BUTTERFLY, Animation.BUTTERFLY),
    CYAN_BUTTERFLY(WardrobeItem.class, FEATHER, chrarr(0xF275, 0xF276, 0xF277, 0xF278, 0xF279, 0xF27A), BUTTERFLY, Animation.BUTTERFLY),
    GREEN_BUTTERFLY(WardrobeItem.class, FEATHER, chrarr(0xF27B, 0xF27C, 0xF27D, 0xF27E, 0xF27F, 0xF280), BUTTERFLY, Animation.BUTTERFLY),
    ORANGE_BUTTERFLY(WardrobeItem.class, FEATHER, chrarr(0xF281, 0xF282, 0xF283, 0xF284, 0xF285, 0xF286), BUTTERFLY, Animation.BUTTERFLY),
    PINK_BUTTERFLY(WardrobeItem.class, FEATHER, chrarr(0xF287, 0xF288, 0xF289, 0xF28A, 0xF28B, 0xF28C), BUTTERFLY, Animation.BUTTERFLY),
    PURPLE_BUTTERFLY(WardrobeItem.class, FEATHER, chrarr(0xF28D, 0xF28E, 0xF28F, 0xF290, 0xF291, 0xF292), BUTTERFLY, Animation.BUTTERFLY),
    YELLOW_BUTTERFLY(WardrobeItem.class, FEATHER, chrarr(0xF293, 0xF294, 0xF295, 0xF296, 0xF297, 0xF298), BUTTERFLY, Animation.BUTTERFLY),
    // Block
    NETHERITE_PARITY_TABLE(NetheriteParityTable.class, NETHERITE_INGOT, BLOCKS),
    // Chess
    WHITE_PAWN(DummyMytem.class, WHITE_CONCRETE, CHESS),
    WHITE_KNIGHT(DummyMytem.class, WHITE_CONCRETE, CHESS),
    WHITE_BISHOP(DummyMytem.class, WHITE_CONCRETE, CHESS),
    WHITE_ROOK(DummyMytem.class, WHITE_CONCRETE, CHESS),
    WHITE_QUEEN(DummyMytem.class, WHITE_CONCRETE, CHESS),
    WHITE_KING(DummyMytem.class, WHITE_CONCRETE, CHESS),
    BLACK_PAWN(DummyMytem.class, BLACK_CONCRETE, CHESS),
    BLACK_KNIGHT(DummyMytem.class, BLACK_CONCRETE, CHESS),
    BLACK_BISHOP(DummyMytem.class, BLACK_CONCRETE, CHESS),
    BLACK_ROOK(DummyMytem.class, BLACK_CONCRETE, CHESS),
    BLACK_QUEEN(DummyMytem.class, BLACK_CONCRETE, CHESS),
    BLACK_KING(DummyMytem.class, BLACK_CONCRETE, CHESS),
    //
    SCUBA_HELMET(ScubaHelmet.class, PLAYER_HEAD, UTILITY, NO_MODEL),
    MINER_HELMET(MinerHelmet.class, PLAYER_HEAD, UTILITY, NO_MODEL),
    // Mother and Father
    MOM(ForbiddenMytem.class, HEART_OF_THE_SEA, 0xF321, MOTHERS_DAY),
    MOTHER(ForbiddenMytem.class, HEART_OF_THE_SEA, 0xF322, MOTHERS_DAY, 64),
    DAD(ForbiddenMytem.class, HEART_OF_THE_SEA, FATHERS_DAY),
    FATHER(ForbiddenMytem.class, HEART_OF_THE_SEA, 0xF324, FATHERS_DAY, 64),
    // Axes
    AXIS_MODEL(ForbiddenMytem.class, END_ROD, TECHNICAL, NO_ICON),
    MOUSE_CURSOR(ForbiddenMytem.class, ARROW, UI),
    // Buttons
    PLAY_BUTTON(ForbiddenMytem.class, LEATHER_CHESTPLATE, UI_COLOR),
    PAUSE_BUTTON(ForbiddenMytem.class, LEATHER_CHESTPLATE, UI_COLOR),
    STOP_BUTTON(ForbiddenMytem.class, LEATHER_CHESTPLATE, UI_COLOR),
    // Halloween Costumes
    VAMPIRE_WINGS(WardrobeItem.class, FEATHER, WARDROBE_OFFHAND),
    BAT_WINGS(WardrobeItem.class, FEATHER, WARDROBE_OFFHAND),
    PUMPKIN_SUIT(WardrobeItem.class, FEATHER, WARDROBE_OFFHAND, NO_ICON),
    // Halloween Weapons
    CRESCENT_MOON(CrescentMoon.class, NETHERITE_SWORD, HALLOWEEN_WEAPON),
    ETHEREAL_BLADE(EtherealBlade.class, NETHERITE_SWORD, HALLOWEEN_WEAPON),
    KNIFE(Knife.class, NETHERITE_AXE, HALLOWEEN_WEAPON),
    SMASHING_PUMPKIN(SmashingPumpkin.class, MACE, HALLOWEEN_WEAPON),
    // Lances
    COPPER_LANCE(ForbiddenMytem.class, IRON_SWORD, LANCE, NO_ICON),
    GOLDEN_LANCE(ForbiddenMytem.class, GOLDEN_SWORD, LANCE, NO_ICON),
    DIAMOND_LANCE(ForbiddenMytem.class, DIAMOND_SWORD, LANCE, NO_ICON),
    // Musical Notes
    A_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    A_FLAT_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    A_NATURAL_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    A_SHARP_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    B_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    B_FLAT_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    B_NATURAL_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    B_SHARP_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    C_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    C_FLAT_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    C_NATURAL_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    C_SHARP_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    D_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    D_FLAT_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    D_NATURAL_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    D_SHARP_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    E_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    E_FLAT_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    E_NATURAL_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    E_SHARP_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    F_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    F_FLAT_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    F_NATURAL_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    F_SHARP_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    G_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    G_FLAT_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    G_NATURAL_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    G_SHARP_NOTE(MusicalNote.class, LEATHER_HELMET, MUSICAL_NOTE),
    //
    HALLOWEEN_TROPHY(Trophy.class, JACK_O_LANTERN, TROPHY),
    CAVETOBER_TROPHY(Trophy.class, JACK_O_LANTERN, TROPHY),
    // Gemcraft
    SQUARE_SHAPED_SAPPHIRE(Gem.class, DIAMOND, GEM),
    TRIANGLE_SHAPED_SAPPHIRE(Gem.class, DIAMOND, GEM),
    STAR_SHAPED_SAPPHIRE(Gem.class, DIAMOND, GEM),
    MOON_SHAPED_SAPPHIRE(Gem.class, DIAMOND, GEM),
    CIRCLE_SHAPED_SAPPHIRE(Gem.class, DIAMOND, GEM),
    LIGHTNING_SHAPED_SAPPHIRE(Gem.class, DIAMOND, GEM),
    HEART_SHAPED_SAPPHIRE(Gem.class, DIAMOND, GEM),
    TEAR_SHAPED_SAPPHIRE(Gem.class, DIAMOND, GEM),
    SQUARE_SHAPED_OPAL(Gem.class, DIAMOND, GEM),
    TRIANGLE_SHAPED_OPAL(Gem.class, DIAMOND, GEM),
    STAR_SHAPED_OPAL(Gem.class, DIAMOND, GEM),
    MOON_SHAPED_OPAL(Gem.class, DIAMOND, GEM),
    CIRCLE_SHAPED_OPAL(Gem.class, DIAMOND, GEM),
    LIGHTNING_SHAPED_OPAL(Gem.class, DIAMOND, GEM),
    HEART_SHAPED_OPAL(Gem.class, DIAMOND, GEM),
    TEAR_SHAPED_OPAL(Gem.class, DIAMOND, GEM),
    SQUARE_SHAPED_TOPAZ(Gem.class, DIAMOND, GEM),
    TRIANGLE_SHAPED_TOPAZ(Gem.class, DIAMOND, GEM),
    STAR_SHAPED_TOPAZ(Gem.class, DIAMOND, GEM),
    MOON_SHAPED_TOPAZ(Gem.class, DIAMOND, GEM),
    CIRCLE_SHAPED_TOPAZ(Gem.class, DIAMOND, GEM),
    LIGHTNING_SHAPED_TOPAZ(Gem.class, DIAMOND, GEM),
    HEART_SHAPED_TOPAZ(Gem.class, DIAMOND, GEM),
    TEAR_SHAPED_TOPAZ(Gem.class, DIAMOND, GEM),
    SQUARE_SHAPED_JADE(Gem.class, DIAMOND, GEM),
    TRIANGLE_SHAPED_JADE(Gem.class, DIAMOND, GEM),
    STAR_SHAPED_JADE(Gem.class, DIAMOND, GEM),
    MOON_SHAPED_JADE(Gem.class, DIAMOND, GEM),
    CIRCLE_SHAPED_JADE(Gem.class, DIAMOND, GEM),
    LIGHTNING_SHAPED_JADE(Gem.class, DIAMOND, GEM),
    HEART_SHAPED_JADE(Gem.class, DIAMOND, GEM),
    TEAR_SHAPED_JADE(Gem.class, DIAMOND, GEM),
    SQUARE_SHAPED_RUBY(Gem.class, DIAMOND, GEM),
    TRIANGLE_SHAPED_RUBY(Gem.class, DIAMOND, GEM),
    STAR_SHAPED_RUBY(Gem.class, DIAMOND, GEM),
    MOON_SHAPED_RUBY(Gem.class, DIAMOND, GEM),
    CIRCLE_SHAPED_RUBY(Gem.class, DIAMOND, GEM),
    LIGHTNING_SHAPED_RUBY(Gem.class, DIAMOND, GEM),
    HEART_SHAPED_RUBY(Gem.class, DIAMOND, GEM),
    TEAR_SHAPED_RUBY(Gem.class, DIAMOND, GEM),
    // Gem Slots
    SQUARE_SHAPED_SLOT(ForbiddenMytem.class, LEATHER_HELMET, GEM_SLOT),
    TRIANGLE_SHAPED_SLOT(ForbiddenMytem.class, LEATHER_HELMET, GEM_SLOT),
    STAR_SHAPED_SLOT(ForbiddenMytem.class, LEATHER_HELMET, GEM_SLOT),
    MOON_SHAPED_SLOT(ForbiddenMytem.class, LEATHER_HELMET, GEM_SLOT),
    CIRCLE_SHAPED_SLOT(ForbiddenMytem.class, LEATHER_HELMET, GEM_SLOT),
    LIGHTNING_SHAPED_SLOT(ForbiddenMytem.class, LEATHER_HELMET, GEM_SLOT),
    HEART_SHAPED_SLOT(ForbiddenMytem.class, LEATHER_HELMET, GEM_SLOT),
    TEAR_SHAPED_SLOT(ForbiddenMytem.class, LEATHER_HELMET, GEM_SLOT),
    //
    PUMPKIN_HOOKSHOT(Hookshot.class, STONE_PICKAXE, HOOKSHOT),
    RED_SNEAKERS(Sneakers.class, LEATHER_BOOTS, MytemsCategory.SNEAKERS),
    BLUE_SNEAKERS(Sneakers.class, LEATHER_BOOTS, MytemsCategory.SNEAKERS),
    PURPLE_SNEAKERS(Sneakers.class, LEATHER_BOOTS, MytemsCategory.SNEAKERS),
    GOLDEN_SNEAKERS(Sneakers.class, LEATHER_BOOTS, MytemsCategory.SNEAKERS),
    //
    CLAIM_TOOL(ClaimTool.class, GOLDEN_SHOVEL, MytemsCategory.UTILITY, Animation.frametime(3)),
    BINOCULARS(Binoculars.class, SPYGLASS, MytemsCategory.UTILITY),
    ATTENTION(ForbiddenMytem.class, REDSTONE_BLOCK, MytemsCategory.UI),
    WINNERS_PODIUM(ForbiddenMytem.class, STONE, MytemsCategory.UI),
    HOME(ForbiddenMytem.class, RED_BED, MytemsCategory.UI),
    CITY(ForbiddenMytem.class, STONE_BRICKS, MytemsCategory.UI),
    EMPTY_STEIN(DummyMytem.class, GLASS_BOTTLE, MytemsCategory.DRINK),
    FIZZY_BREW(FizzyBrew.class, SLIME_BALL, MytemsCategory.DRINK),
    CREEPER_BOOGER(CreeperBooger.class, SLIME_BALL, MytemsCategory.FOOD),
    LOVE_POTION(LovePotion.class, GHAST_TEAR, MytemsCategory.DRINK),
    CHOCOLATE_MILK(ChocolateMilk.class, COCOA_BEANS, MytemsCategory.DRINK),
    // Farming
    KING_RICHARD_LEEK(PlainItem.class, STICK, MytemsCategory.FOOD),
    KING_RICHARD_LEEK_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    BLUE_POPCORN(PlainItem.class, STICK, MytemsCategory.FOOD),
    BLUE_POPCORN_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    ASHEN_NETHER_WART(PlainItem.class, STICK, MytemsCategory.FOOD),
    ASHEN_NETHER_WART_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GLOOMROT_NETHER_WART(PlainItem.class, STICK, MytemsCategory.FOOD),
    GLOOMROT_NETHER_WART_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    INFERNAL_NETHER_WART(PlainItem.class, STICK, MytemsCategory.FOOD),
    INFERNAL_NETHER_WART_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GREEN_CABBAGE(PlainItem.class, STICK, MytemsCategory.FOOD),
    GREEN_CABBAGE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    YELLOW_PITAYA(PlainItem.class, STICK, MytemsCategory.FOOD),
    YELLOW_PITAYA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    CAMELIA_TEA_LEAVES(PlainItem.class, STICK, MytemsCategory.FOOD),
    CAMELIA_TEA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    CANTALOUPE(PlainItem.class, STICK, MytemsCategory.FOOD),
    CANTALOUPE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    RUSSET_POTATO(PlainItem.class, STICK, MytemsCategory.FOOD),
    RUSSET_POTATO_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    SWEET_POTATO(PlainItem.class, STICK, MytemsCategory.FOOD),
    SWEET_POTATO_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    RED_POTATO(PlainItem.class, STICK, MytemsCategory.FOOD),
    RED_POTATO_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    RED_GARDEN_BEET(PlainItem.class, STICK, MytemsCategory.FOOD),
    RED_GARDEN_BEET_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    COMMON_OAT(PlainItem.class, STICK, MytemsCategory.FOOD),
    COMMON_OAT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    HARD_WHEAT(PlainItem.class, STICK, MytemsCategory.FOOD),
    HARD_WHEAT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    SILVERSKIN_GARLIC(PlainItem.class, STICK, MytemsCategory.FOOD),
    SILVERSKIN_GARLIC_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    DENT_CORN(PlainItem.class, STICK, MytemsCategory.FOOD),
    DENT_CORN_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    HONEYCRISP_APPLE(PlainItem.class, STICK, MytemsCategory.FOOD),
    HONEYCRISP_APPLE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    SWEET_CORN(PlainItem.class, STICK, MytemsCategory.FOOD),
    SWEET_CORN_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GLOWROOT(PlainItem.class, STICK, MytemsCategory.FOOD),
    GLOWROOT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    SUNSET_TEA_LEAVES(PlainItem.class, STICK, MytemsCategory.FOOD),
    SUNSET_TEA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    CRIOLLO_COCOA(PlainItem.class, STICK, MytemsCategory.FOOD),
    CRIOLLO_COCOA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    HERITAGE_RASPBERRY(PlainItem.class, STICK, MytemsCategory.FOOD),
    HERITAGE_RASPBERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    WATERMELON(PlainItem.class, STICK, MytemsCategory.FOOD),
    WATERMELON_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    NORTHERN_BLUEBERRIES(PlainItem.class, STICK, MytemsCategory.FOOD),
    NORTHERN_BLUEBERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    WARPAL_BERRIES(PlainItem.class, STICK, MytemsCategory.FOOD),
    WARPAL_BERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    JASMINE_RICE(PlainItem.class, STICK, MytemsCategory.FOOD),
    JASMINE_RICE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    WAKAME(PlainItem.class, STICK, MytemsCategory.FOOD),
    WAKAME_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    HEIRLOOM_TOMATO(PlainItem.class, STICK, MytemsCategory.FOOD),
    HEIRLOOM_TOMATO_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GARDEN_CUCUMBER(PlainItem.class, STICK, MytemsCategory.FOOD),
    GARDEN_CUCUMBER_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GOLD_KIWI(PlainItem.class, STICK, MytemsCategory.FOOD),
    GOLD_KIWI_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    HASS_AVOCADO(PlainItem.class, STICK, MytemsCategory.FOOD),
    HASS_AVOCADO_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    ETHEREAL_CHORUS_FRUIT(PlainItem.class, STICK, MytemsCategory.FOOD),
    ETHEREAL_CHORUS_FRUIT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    PORTOBELLO_MUSHROOM(PlainItem.class, STICK, MytemsCategory.FOOD),
    PORTOBELLO_MUSHROOM_SPORES(PlainItem.class, STICK, MytemsCategory.SEEDS),
    FALSE_PICKLE(PlainItem.class, STICK, MytemsCategory.FOOD),
    FALSE_PICKLE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GREEN_BELL_PEPPER(PlainItem.class, STICK, MytemsCategory.FOOD),
    GREEN_BELL_PEPPER_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    RED_PITAYA(PlainItem.class, STICK, MytemsCategory.FOOD),
    RED_PITAYA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    HOLLOW_CROWN_PARSNIP(PlainItem.class, STICK, MytemsCategory.FOOD),
    HOLLOW_CROWN_PARSNIP_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    PICUAL_OLIVE(PlainItem.class, STICK, MytemsCategory.FOOD),
    PICUAL_OLIVE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    ARABICA_COFFEE_BEAN(PlainItem.class, STICK, MytemsCategory.FOOD),
    ARABICA_COFFEE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    DWARF_COCONUT(PlainItem.class, STICK, MytemsCategory.FOOD),
    DWARF_COCONUT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    QUEEN_ANNE_CHERRIES(PlainItem.class, STICK, MytemsCategory.FOOD),
    QUEEN_ANNE_CHERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    CHERRY_BELLE_RADISH(PlainItem.class, STICK, MytemsCategory.FOOD),
    CHERRY_BELLE_RADISH_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    HONEYDEW(PlainItem.class, STICK, MytemsCategory.FOOD),
    HONEYDEW_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GOOSEBERRY(PlainItem.class, STICK, MytemsCategory.FOOD),
    GOOSEBERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    SUGAR_PIE_PUMPKIN(PlainItem.class, STICK, MytemsCategory.FOOD),
    SUGAR_PIE_PUMPKIN_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    BLACK_CHERRIES(PlainItem.class, STICK, MytemsCategory.FOOD),
    BLACK_CHERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    CAMAROSA_STRAWBERRY(PlainItem.class, STICK, MytemsCategory.FOOD),
    CAMAROSA_STRAWBERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    SPICY_FIG(PlainItem.class, STICK, MytemsCategory.FOOD),
    SPICY_FIG_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    MOREL_MUSHROOM(PlainItem.class, STICK, MytemsCategory.FOOD),
    MOREL_MUSHROOM_SPORES(PlainItem.class, STICK, MytemsCategory.SEEDS),
    NAVEL_ORANGE(PlainItem.class, STICK, MytemsCategory.FOOD),
    NAVEL_ORANGE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    PURPLE_CARROT(PlainItem.class, STICK, MytemsCategory.FOOD),
    PURPLE_CARROT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    MIDNIGHT_DRAGONBLOOM(PlainItem.class, STICK, MytemsCategory.FOOD),
    MIDNIGHT_DRAGONBLOOM_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    HERBAL_TEA_LEAVES(PlainItem.class, STICK, MytemsCategory.FOOD),
    HERBAL_TEA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    CONCORD_GRAPES(PlainItem.class, STICK, MytemsCategory.FOOD),
    CONCORD_GRAPE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    IMPERATOR_CARROT(PlainItem.class, STICK, MytemsCategory.FOOD),
    IMPERATOR_CARROT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    NORI(PlainItem.class, STICK, MytemsCategory.FOOD),
    NORI_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    RED_DELICIOUS_APPLE(PlainItem.class, STICK, MytemsCategory.FOOD),
    RED_DELICIOUS_APPLE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    BRIGHT_GLOW_BERRIES(PlainItem.class, STICK, MytemsCategory.FOOD),
    BRIGHT_GLOW_BERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GLOBE_EGGPLANT(PlainItem.class, STICK, MytemsCategory.FOOD),
    GLOBE_EGGPLANT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    FLY_AGARIC_MUSHROOM(PlainItem.class, STICK, MytemsCategory.FOOD),
    FLY_AGARIC_MUSHROOM_SPORES(PlainItem.class, STICK, MytemsCategory.SEEDS),
    YELLOW_ONION(PlainItem.class, STICK, MytemsCategory.FOOD),
    YELLOW_ONION_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    MORELLO_CHERRIES(PlainItem.class, STICK, MytemsCategory.FOOD),
    MORELLO_CHERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    BLACKBERRY(PlainItem.class, STICK, MytemsCategory.FOOD),
    BLACKBERRY_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GREEN_SQUASH(PlainItem.class, STICK, MytemsCategory.FOOD),
    GREEN_SQUASH_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    CANDY_GRAPES(PlainItem.class, STICK, MytemsCategory.FOOD),
    CANDY_GRAPE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GRANNY_SMITH_APPLE(PlainItem.class, STICK, MytemsCategory.FOOD),
    GRANNY_SMITH_APPLE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    TURBO_COFFEE_BEAN(PlainItem.class, STICK, MytemsCategory.FOOD),
    TURBO_COFFEE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    WHITE_GRAPES(PlainItem.class, STICK, MytemsCategory.FOOD),
    WHITE_GRAPE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    PLANTAIN(PlainItem.class, STICK, MytemsCategory.FOOD),
    PLANTAIN_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    YELLOW_SQUASH(PlainItem.class, STICK, MytemsCategory.FOOD),
    YELLOW_SQUASH_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    FORASTERO_COCOA(PlainItem.class, STICK, MytemsCategory.FOOD),
    FORASTERO_COCOA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    QUEEN_PINEAPPLE(PlainItem.class, STICK, MytemsCategory.FOOD),
    QUEEN_PINEAPPLE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    ROMAINE_LETTUCE(PlainItem.class, STICK, MytemsCategory.FOOD),
    ROMAINE_LETTUCE_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    CAVENDISH_BANANA(PlainItem.class, STICK, MytemsCategory.FOOD),
    CAVENDISH_BANANA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    EUREKA_LEMON(PlainItem.class, STICK, MytemsCategory.FOOD),
    EUREKA_LEMON_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    GIANT_COCONUT(PlainItem.class, STICK, MytemsCategory.FOOD),
    GIANT_COCONUT_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    BLUESHELL_BANANA(PlainItem.class, STICK, MytemsCategory.FOOD),
    BLUESHELL_BANANA_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    SIMCA_PLUM(PlainItem.class, STICK, MytemsCategory.FOOD),
    SIMCA_PLUM_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    PIRI_PEPPER(PlainItem.class, STICK, MytemsCategory.FOOD),
    PIRI_PEPPER_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    KIWI(PlainItem.class, STICK, MytemsCategory.FOOD),
    KIWI_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    JALAPENO_PEPPER(PlainItem.class, STICK, MytemsCategory.FOOD),
    JALAPENO_PEPPER_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    SUGAR_BEET(PlainItem.class, STICK, MytemsCategory.FOOD),
    SUGAR_BEET_SEEDS(PlainItem.class, STICK, MytemsCategory.SEEDS),
    // Ranks
    ADMIN_BADGE(ForbiddenMytem.class, STICK, 0xf3c5, MytemsCategory.BADGE),
    MODERATOR_BADGE(ForbiddenMytem.class, STICK, 0xf3c6, MytemsCategory.BADGE),
    TRUSTED_BADGE(ForbiddenMytem.class, STICK, 0xf3c7, MytemsCategory.BADGE),
    GOAT_BADGE(ForbiddenMytem.class, STICK, 0xf3c8, MytemsCategory.BADGE),
    // Golf
    WOODEN_GOLF_CLUB(GolfClub.class, STICK, MytemsCategory.GOLF_CLUB),
    COPPER_GOLF_CLUB(GolfClub.class, STICK, MytemsCategory.GOLF_CLUB),
    IRON_GOLF_CLUB(GolfClub.class, STICK, MytemsCategory.GOLF_CLUB),
    GOLDEN_GOLF_CLUB(GolfClub.class, STICK, MytemsCategory.GOLF_CLUB),
    DIAMOND_GOLF_CLUB(GolfClub.class, STICK, MytemsCategory.GOLF_CLUB),
    // Golf Trophy
    GOLD_GOLF_TROPHY(Trophy.class, STICK, MytemsCategory.TROPHY),
    SILVER_GOLF_TROPHY(Trophy.class, STICK, MytemsCategory.TROPHY),
    BRONZE_GOLF_TROPHY(Trophy.class, STICK, MytemsCategory.TROPHY),
    BLUE_GOLF_TROPHY(Trophy.class, STICK, MytemsCategory.TROPHY),
    ;

    private static final Map<String, Mytems> ID_MAP = new HashMap<>();
    private static final Map<Character, Mytems> CHARACTER_MAP = new HashMap<>();
    public final String id;
    public final Class<? extends Mytem> mytemClass;
    public final Material material;
    public final boolean hasModel;
    /** Only used to check for null.  Use hasModel instead. */
    @Deprecated
    public final Integer customModelData;
    /** 0 unless the icon is a glyph. */
    public final char character;
    /** Animation frames.  Contains `character', or empty. */
    public final char[] characters;
    public final Component component;
    public final MytemsCategory category;
    public final Animation animation;
    private char[] animationFrames;
    public final int pixelWidth;

    static {
        for (Mytems it : Mytems.values()) {
            ID_MAP.put(it.id, it);
            if (!it.id.contains(":")) {
                ID_MAP.put("mytems:" + it.id, it);
            }
            if (it.character != (char) 0) {
                CHARACTER_MAP.put(it.character, it);
            }
            for (char chr : it.characters) {
                CHARACTER_MAP.put(chr, it);
            }
        }
        ID_MAP.put("dwarf_axe", DWARVEN_AXE); // legacy
        ID_MAP.put("mytems:dwarf_axe", DWARVEN_AXE); // legacy
        ID_MAP.put("vote:candy", VOTE_CANDY); // legacy
        ID_MAP.put("vote:firework", VOTE_FIREWORK); // legacy
        ID_MAP.put("corroded_drum", OLD_OVEN_LID);
        ID_MAP.put("brittle_barrel", SOOTY_STOVE_PIPE);
        ID_MAP.put("fireman_helmet", FIREFIGHTER_HELMET);
        ID_MAP.put("pocket_mushroom_cow", POCKET_MOOSHROOM); // 1.20.6
        ID_MAP.put("pocket_snowman", POCKET_SNOW_GOLEM); // 1.20.6
    }

    /**
     * General purpose constructor.
     */
    Mytems(final Class<? extends Mytem> mytemClass, final Material material,
           final char character, final char[] characters,
           final MytemsCategory category, final MytemsFlag flag,
           final Animation animation, final int pixelWidth) {
        this.mytemClass = mytemClass;
        this.id = name().toLowerCase();
        this.material = material;
        this.hasModel = flag != NO_MODEL;
        this.customModelData = hasModel ? 0 : null;
        this.character = character;
        this.characters = characters;
        if (flag != null) {
            this.component = Component.empty();
        } else if (character != (char) 0) {
            this.component = makeGlyph(character);
        } else {
            this.component = makeSprite(id);
        }
        this.category = category;
        this.animation = animation;
        this.pixelWidth = pixelWidth;
    }

    /**
     * Sprite constructor.  This is the default.
     */
    Mytems(final Class<? extends Mytem> mytemClass, final Material material, final MytemsCategory category) {
        this(mytemClass, material, category, Animation.NONE);
    }

    Mytems(final Class<? extends Mytem> mytemClass, final Material material,
           final MytemsCategory category, final Animation animation) {
        this(mytemClass, material, category, null, animation);
    }

    /**
     * Constructor without an icon.
     */
    Mytems(final Class<? extends Mytem> mytemClass, final Material material,
           final MytemsCategory category, final MytemsFlag flag) {
        this(mytemClass, material, category, flag, Animation.NONE);
    }

    Mytems(final Class<? extends Mytem> mytemClass, final Material material,
           final MytemsCategory category, final MytemsFlag flag, final Animation animation) {
        this(mytemClass, material, (char) 0, new char[0], category, flag, animation, 16);
    }

    /**
     * Glyph constructor.
     */
    Mytems(final Class<? extends Mytem> mytemClass, final Material material,
           final int character, final MytemsCategory category) {
        this(mytemClass, material, character, category, 16);
    }

    /**
     * Flag constructor.  A glyph with a pixel width.
     */
    Mytems(final Class<? extends Mytem> mytemClass, final Material material,
           final int character, final MytemsCategory category, final int pixelWidth) {
        this(mytemClass, material, (char) character, chrarr(character), category, null, Animation.NONE, pixelWidth);
    }

    /**
     * Animated glyph constructor.
     */
    Mytems(final Class<? extends Mytem> mytemClass, final Material material,
           final char[] characters, final MytemsCategory category, final Animation animation) {
        this(mytemClass, material, characters[0], characters, category, animation);
    }

    /**
     * Animated glyph constructor where the icon is not the first frame.
     */
    Mytems(final Class<? extends Mytem> mytemClass, final Material material,
           final char character, final char[] characters,
           final MytemsCategory category, final Animation animation) {
        this(mytemClass, material, character, characters, category, null, animation, 16);
    }

    private static Component makeGlyph(final char character) {
        return text(character)
            .style(Style.style()
                   .font(Key.key("cavetale:default"))
                   .color(NamedTextColor.WHITE));
    }

    /**
     * The client plays the animation if there is one.
     */
    private static Component makeSprite(final String id) {
        return object(ObjectContents.sprite(Key.key("items"), Key.key("mytems", "glyph/" + id)))
            .fallback(text(":" + id + ":"))
            .color(NamedTextColor.WHITE);
    }

    private static char[] chrarr(int... values) {
        char[] result = new char[values.length];
        for (int i = 0; i < values.length; i += 1) {
            result[i] = (char) values[i];
        }
        return result;
    }

    public static Mytems forId(String in) {
        return ID_MAP.get(in);
    }

    public static Mytems forItem(ItemStack item) {
        if (item == null) return null;
        String id = ItemMarker.getId(item);
        if (id == null) return null;
        return forId(id);
    }

    public static Mytems forNamespacedKey(NamespacedKey key) {
        if (!key.getNamespace().equals("mytems")) return null;
        return forId(key.getKey());
    }

    public static Mytems forItemModel(ItemStack item) {
        if (item == null) return null;
        if (!item.hasItemMeta()) return null;
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        if (!meta.hasItemModel()) return null;
        final NamespacedKey itemModel = meta.getItemModel();
        if (itemModel == null) return null;
        return forNamespacedKey(itemModel);
    }

    /**
     * Legacy function.
     */
    @Deprecated
    public static Mytems forCustomModelData(ItemStack item) {
        return forItemModel(item);
    }

    public static Mytems forCharacter(char chr) {
        return CHARACTER_MAP.get(chr);
    }

    public Mytem getMytem() {
        return MytemsPlugin.getInstance().getMytem(this);
    }

    /**
     * Return the mytems id, optionally by the serialized tag if it
     * exists.
     */
    public String serializeItem(ItemStack itemStack) {
        return serializeWithTag(getMytem().serializeTag(itemStack));
    }

    public static String serializeMytem(ItemStack item) {
        Mytems mytems = Mytems.forItem(item);
        return mytems != null
            ? mytems.serializeItem(item)
            : null;
    }

    public String serializeSingleItem(ItemStack itemStack) {
        MytemTag tag = getMytem().serializeTag(itemStack);
        if (tag != null) tag.setAmount(null);
        return serializeWithTag(tag);
    }

    public static String serializeSingleMytem(ItemStack item) {
        Mytems mytems = Mytems.forItem(item);
        return mytems != null
            ? mytems.serializeSingleItem(item)
            : null;
    }

    public String serializeWithTag(MytemTag tag) {
        return tag != null && !tag.isDismissable()
            ? id + Json.serialize(tag)
            : id;
    }

    public static ItemStack deserializeItem(String serialized) {
        int index = serialized.indexOf("{");
        String id = index >= 0 ? serialized.substring(0, index) : serialized;
        Mytems mytems = forId(id);
        if (mytems == null) return null;
        String tag = index >= 0 ? serialized.substring(index) : null;
        return tag != null
            ? mytems.getMytem().deserializeTag(tag)
            : mytems.getMytem().createItemStack();
    }

    @Deprecated
    public static ItemStack deserializeItem(String serialized, Player player) {
        return deserializeItem(serialized);
    }

    public void markItemMeta(ItemMeta meta) {
        ItemMarker.setId(meta, id);
        if (hasModel) {
            meta.setItemModel(getNamespacedKey());
        }
        if (raisedMaxStackSize() > 0) meta.setMaxStackSize(raisedMaxStackSize());
    }

    public void markItemStack(ItemStack itemStack) {
        ItemMarker.setId(itemStack, id);
        if (hasModel) {
            itemStack.setData(DataComponentTypes.ITEM_MODEL, getNamespacedKey());
        }
        if (raisedMaxStackSize() > 0) itemStack.setData(DataComponentTypes.MAX_STACK_SIZE, raisedMaxStackSize());
    }

    /** Mytem#getMaxStackSize if it exceeds the material's, else 0. Lowering could break existing stacks. */
    private int raisedMaxStackSize() {
        final Mytem mytem = MytemsPlugin.getInstance() != null ? getMytem() : null;
        final int size = mytem != null ? mytem.getMaxStackSize() : 0;
        return size > material.getMaxStackSize() ? size : 0;
    }

    public ItemStack createItemStack() {
        return getMytem().createItemStack();
    }

    public ItemStack createItemStack(int amount) {
        ItemStack itemStack = getMytem().createItemStack();
        itemStack.setAmount(amount);
        return itemStack;
    }

    @Deprecated
    public ItemStack createItemStack(Player player) {
        return getMytem().createItemStack();
    }

    public void giveItemStack(Player player, int amount) {
        ItemStack itemStack = createItemStack(amount);
        for (ItemStack drop : player.getInventory().addItem(itemStack).values()) {
            player.getWorld().dropItem(player.getEyeLocation(), itemStack).setPickupDelay(0);
        }
    }

    /**
     * Create an item with the looks of the Mytem, but none of the
     * stats, id, or lore attached.
     */
    public ItemStack createIcon(int amount) {
        final ItemStack item;
        if (material == PLAYER_HEAD) {
            item = Skull.of(createItemStack()).create(amount);
        } else if (material == LEATHER_HELMET
                   || material == LEATHER_CHESTPLATE
                   || material == LEATHER_LEGGINGS
                   || material == LEATHER_BOOTS) {
            item = createItemStack(1);
            // ???
            item.setData(DataComponentTypes.CUSTOM_NAME, Component.empty());
            item.setData(DataComponentTypes.LORE, lore(List.of()));
        } else {
            item = new ItemStack(material, amount);
        }
        if (hasModel) {
            item.setData(DataComponentTypes.ITEM_MODEL, getNamespacedKey());
        }
        if (item.getType().hasDefaultData(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
            item.unsetData(DataComponentTypes.ATTRIBUTE_MODIFIERS);
        }
        return item;
    }

    public ItemStack createIcon() {
        return createIcon(1);
    }

    public ItemStack createIcon(List<Component> text) {
        return tooltip(createIcon(1), text);
    }

    public ItemStack createIcon(int amount, List<Component> text) {
        return tooltip(createIcon(amount), text);
    }

    public boolean isItem(ItemStack item) {
        return forItem(item) == this;
    }

    public static boolean isIn(ItemStack item, Mytems... mytemsList) {
        Mytems mytems = forItem(item);
        if (mytems == null) return false;
        for (Mytems it : mytemsList) {
            if (mytems == it) return true;
        }
        return false;
    }

    public void markEntity(Entity entity) {
        EntityMarker.setId(entity, id);
    }

    public boolean isEntity(Entity entity) {
        return EntityMarker.hasId(entity, id);
    }

    @Override
    public Component asComponent() {
        return component;
    }

    public Component getComponent() {
        return component;
    }

    public Component getColoredComponent(TextColor color) {
        return component.color(color);
    }

    @Override
    public NamespacedKey getKey() {
        return new NamespacedKey(MytemsPlugin.getInstance(), id);
    }

    @Override
    public String name(ItemStack item) {
        return plainText().serialize(getMytem().getDisplayName(item));
    }

    @Override
    public Component displayName(ItemStack item) {
        return getMytem().getDisplayName(item);
    }

    @Override
    public Component icon(ItemStack item) {
        return component;
    }

    @Override
    public ItemStack create(String tag) {
        return getMytem().deserializeTag(tag);
    }

    @Override
    public int getMaxStackSize(ItemStack item) {
        return getMytem().getMaxStackSize();
    }

    @Override
    public boolean isSimilar(ItemStack a, ItemStack b) {
        if (forItem(a) != this || forItem(b) != this) return false;
        MytemTag tagA = getMytem().serializeTag(a);
        MytemTag tagB = getMytem().serializeTag(b);
        if (tagA != null && tagA.isDismissable()) tagA = null;
        if (tagB != null && tagB.isDismissable()) tagB = null;
        if (tagA == null && tagB == null) return true;
        return tagA != null
            ? tagA.isSimilar(tagB)
            : tagB.isSimilar(tagA);
    }

    /**
     * True if the icon is a glyph and the server has to send every
     * frame.  Sprites are animated by the client.
     */
    public boolean isAnimated() {
        return animationFrames.length > 1;
    }

    public int getAnimationFrameCount() {
        return animationFrames.length;
    }

    public Component getAnimationFrame(int index) {
        char chr = animationFrames[index];
        if ((int) chr == 0) {
            throw new IllegalArgumentException(this + ": Animation frame " + index + " is 0!");
        }
        return makeGlyph(chr);
    }

    public List<Component> getAnimationFrames() {
        List<Component> list = new ArrayList<>(characters.length);
        for (int i = 0; i < animationFrames.length; i += 1) {
            if (characters[i] == (char) 0) continue;
            list.add(getAnimationFrame(i));
        }
        return list;
    }

    /**
     * Internal use only.
     */
    public void preprocessAnimationFrames() {
        if (animation == null || characters.length <= 1) {
            this.animationFrames = characters;
            return;
        }
        List<Character> list = new ArrayList<>();
        if (animation.frames != null) {
            for (Animation.Frame frame : animation.frames) {
                final int time = frame.time != 0 ? frame.time : animation.frametime;
                char theCharacter = characters[frame.index];
                for (int i = 0; i < time; i += 1) {
                    list.add(theCharacter);
                }
            }
        } else {
            for (char theCharacter : characters) {
                for (int i = 0; i < animation.frametime; i += 1) {
                    list.add(theCharacter);
                }
            }
        }
        this.animationFrames = new char[list.size()];
        for (int i = 0; i < list.size(); i += 1) {
            animationFrames[i] = list.get(i);
        }
    }

    public Component getCurrentAnimationFrame() {
        if (!isAnimated()) return component;
        long tick = System.currentTimeMillis() / 50L;
        int frame = (int) (tick % (long) getAnimationFrameCount());
        return getAnimationFrame(frame);
    }

    public NamespacedKey getNamespacedKey() {
        return MytemsPlugin.mytemsPlugin().namespacedKey(id);
    }

    /**
     * True if the icon is needed in the default font.  This is for
     * titles, because BungeeTabListPlus does not support sprites, and
     * for language files.
     */
    public boolean isEssential() {
        switch (this) {
        case EASTER_EGG, EASTER_TOKEN, KITTY_COIN, RAINBOW_KITTY_COIN, EARTH, BRITAIN:
        case USA, SPAIN, MEXICO, AUSTRIA, BELGIUM, DENMARK, EUROPE, FRANCE, GERMANY:
        case IRELAND, ITALY, NORWAY, POLAND, SWEDEN, SWITZERLAND, PRIDE_FLAG:
        case TRANS_PRIDE_FLAG, EAGLE, ENGLAND, STAR, HEART, TRAFFIC_LIGHT:
        case HALLOWEEN_TOKEN, MOON, CANADA, AUSTRALIA, NETHERLANDS, UKRAINE:
        case GREEN_MOON, BI_FLAG, FINLAND, GOLDEN_COIN, JAPAN, COPPER_COIN:
        case SILVER_COIN, DIAMOND_COIN, RUBY_COIN, GOLDEN_HOOP, EMERALD_COIN:
        case RAINBOW_BUTTERFLY, ARGENTINA, SNOWFLAKE, MAGIC_CAPE, MAGIC_MAP:
        case DICE_ROLL, LIGHTNING, TETRIS_L, TETRIS_Z, TETRIS_T, TETRIS_I, TETRIS_J:
        case TETRIS_S, TETRIS_O, PINK_BUTTERFLY, BLUE_BUTTERFLY, CYAN_BUTTERFLY:
        case GREEN_BUTTERFLY, ORANGE_BUTTERFLY, PURPLE_BUTTERFLY, YELLOW_BUTTERFLY:
        case AGENDER_PRIDE, AROMANTIC_PRIDE, ASEXUAL_PRIDE, GAY_MALE_PRIDE:
        case GENDERFLUID_PRIDE, INTERSEX_PRIDE, NONBINARY_PRIDE, LESBIAN_PRIDE:
        case PANSEXUAL_PRIDE, NO, PIRATE_FLAG, CHRISTMAS_TREE, MOTHER, MOM:
        case ADMIN_BADGE, MODERATOR_BADGE, TRUSTED_BADGE, GOAT_BADGE:
            return true;
        default: return false;
        }
    }
}
