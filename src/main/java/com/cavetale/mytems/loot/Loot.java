package com.cavetale.mytems.loot;

import com.cavetale.mytems.Mytems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.inventory.ItemStack;

public final class Loot {
    /** Kinds of farming seeds per round of prime loot. All of them would crowd out the other prizes. */
    static final int SEED_KINDS = 4;
    /** These plants die with their only harvest, so one seed would be a poor prize. */
    static final int SINGLE_HARVEST_SEEDS = 4;
    /** Seeds no shop sells. Keep in step with the LOOT tier in Farming. */
    public static final List<Mytems> SINGLE_HARVEST = List.of(
        Mytems.INFERNAL_NETHER_WART_SEEDS,
        Mytems.ASHEN_NETHER_WART_SEEDS,
        Mytems.GLOOMROT_NETHER_WART_SEEDS,
        Mytems.GLOWROOT_SEEDS,
        Mytems.ETHEREAL_CHORUS_FRUIT_SEEDS
    );
    public static final List<Mytems> KEEPS_BEARING = List.of(
        Mytems.BRIGHT_GLOW_BERRY_SEEDS,
        Mytems.WARPAL_BERRY_SEEDS,
        Mytems.SPICY_FIG_SEEDS,
        Mytems.CANDY_GRAPE_SEEDS,
        Mytems.TURBO_COFFEE_SEEDS,
        Mytems.SUNSET_TEA_SEEDS,
        Mytems.MIDNIGHT_DRAGONBLOOM_SEEDS,
        Mytems.BLUESHELL_BANANA_SEEDS,
        Mytems.FALSE_PICKLE_SEEDS
    );
    private static Loot instance;

    public static Loot loot() {
        if (instance == null) {
            instance = new Loot();
        }
        return instance;
    }

    public void populatePrimeLoot(List<ItemStack> result, int minItemsToAdd) {
        populatePrimeLoot(result, minItemsToAdd, ThreadLocalRandom.current());
    }

    /**
     * Pass a seeded random if the same loot must come out again, such
     * as when a player reopens a menu.
     */
    public void populatePrimeLoot(final List<ItemStack> result, final int minItemsToAdd, final Random random) {
        final int goalSize = result.size() + minItemsToAdd;
        while (result.size() < goalSize) {
            result.add(Mytems.RUBY_COIN.createItemStack());
            result.add(Mytems.MAGIC_CAPE.createItemStack());
            result.add(Mytems.MOBSLAYER.createItemStack());
            result.add(Mytems.BINGO_BUKKIT.createItemStack());
            result.add(Mytems.WITCH_BROOM.createItemStack());
            result.add(Mytems.SNEAKERS.createItemStack());
            result.add(Mytems.UNICORN_HORN.createItemStack());
            result.add(Mytems.SEALED_CAVEBOY.createItemStack());
            result.add(Mytems.SCISSORS.createItemStack());
            result.add(Mytems.STRUCTURE_FINDER.createItemStack());
            result.add(Mytems.DEFLECTOR_SHIELD.createItemStack());
            result.add(Mytems.COPPER_SPLEEF_SHOVEL.createItemStack());
            result.add(Mytems.DIVIDERS.createItemStack());
            result.add(Mytems.YARDSTICK.createItemStack());
            result.add(Mytems.LUMINATOR.createItemStack());
            result.add(Mytems.SCUBA_HELMET.createItemStack());
            result.add(Mytems.MINER_HELMET.createItemStack());
            result.add(Mytems.EMPTY_WATERING_CAN.createItemStack());
            result.add(Mytems.IRON_SCYTHE.createItemStack());
            result.add(Mytems.TREE_CHOPPER.createItemStack());
            result.add(Mytems.HASTY_PICKAXE.createItemStack());
            result.add(Mytems.BINOCULARS.createItemStack());
            result.add(Mytems.LOVE_POTION.createItemStack());
            result.add(Mytems.WOODEN_GOLF_CLUB.createItemStack());
            for (Mytems seed : pickSeeds(random)) {
                result.add(seed.createItemStack(SINGLE_HARVEST.contains(seed) ? SINGLE_HARVEST_SEEDS : 1));
            }
        }
    }

    static List<Mytems> pickSeeds(final Random random) {
        final List<Mytems> seeds = new ArrayList<>(SINGLE_HARVEST);
        seeds.addAll(KEEPS_BEARING);
        Collections.shuffle(seeds, random);
        return seeds.subList(0, SEED_KINDS);
    }

    public void populateRegularLoot(List<ItemStack> result, int minItemsToAdd) {
        final int goalSize = result.size() + minItemsToAdd;
        while (result.size() < goalSize) {
            result.add(Mytems.GOLDEN_COIN.createItemStack());
            result.add(Mytems.DIAMOND_COIN.createItemStack());
            // result.add(Mytems.BLUNDERBUSS.createItemStack());
            // result.add(Mytems.CAPTAINS_CUTLASS.createItemStack());
            // result.add(Mytems.ENDERBALL.createItemStack());
            // result.add(Mytems.MAGNIFYING_GLASS.createItemStack());
            // result.add(Mytems.FERTILIZER.createItemStack(64));
            // result.add(Mytems.SNOW_SHOVEL.createItemStack());
            // result.add(Mytems.COLORFALL_HOURGLASS.createItemStack());
        }
    }
}
