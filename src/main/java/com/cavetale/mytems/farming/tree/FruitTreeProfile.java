package com.cavetale.mytems.farming.tree;

import org.bukkit.Material;

public record FruitTreeProfile(Material log, Material leaves, Material sapling,
                                  int minHeight, int maxHeight, int limbLength, boolean evergreen, Shape shape, boolean fruitOnWood) {
    public static final FruitTreeProfile OAK = new FruitTreeProfile(
        Material.OAK_LOG, Material.OAK_LEAVES, Material.OAK_SAPLING, 7, 14, 5, false, Shape.BRANCHING, false);
    public static final FruitTreeProfile CHERRY = new FruitTreeProfile(
        Material.CHERRY_LOG, Material.CHERRY_LEAVES, Material.CHERRY_SAPLING, 7, 14, 5, false, Shape.BRANCHING, false);
    public static final FruitTreeProfile PLUM = new FruitTreeProfile(
        Material.DARK_OAK_LOG, Material.OAK_LEAVES, Material.DARK_OAK_SAPLING, 6, 9, 4, false, Shape.BRANCHING, false);
    public static final FruitTreeProfile CITRUS = new FruitTreeProfile(
        Material.JUNGLE_LOG, Material.AZALEA_LEAVES, Material.AZALEA, 5, 8, 4, true, Shape.BRANCHING, false);
    public static final FruitTreeProfile AVOCADO = new FruitTreeProfile(
        Material.JUNGLE_LOG, Material.JUNGLE_LEAVES, Material.JUNGLE_SAPLING, 8, 14, 5, true, Shape.BRANCHING, false);
    public static final FruitTreeProfile OLIVE = new FruitTreeProfile(
        Material.ACACIA_LOG, Material.ACACIA_LEAVES, Material.ACACIA_SAPLING, 5, 8, 5, true, Shape.BRANCHING, false);
    public static final FruitTreeProfile DWARF_PALM = new FruitTreeProfile(
        Material.JUNGLE_LOG, Material.JUNGLE_LEAVES, Material.JUNGLE_SAPLING, 5, 8, 4, true, Shape.PALM, false);
    public static final FruitTreeProfile GIANT_PALM = new FruitTreeProfile(
        Material.JUNGLE_LOG, Material.JUNGLE_LEAVES, Material.JUNGLE_SAPLING, 11, 16, 5, true, Shape.PALM, false);
    public static final FruitTreeProfile BANANA = new FruitTreeProfile(
        Material.BAMBOO_BLOCK, Material.JUNGLE_LEAVES, Material.JUNGLE_SAPLING, 2, 4, 4, true, Shape.BANANA, false);

    public static final FruitTreeProfile COCOA = new FruitTreeProfile(
        Material.JUNGLE_LOG, Material.JUNGLE_LEAVES, Material.JUNGLE_SAPLING, 4, 6, 3, true, Shape.BRANCHING, true);

    public static final FruitTreeProfile ARBOR = new FruitTreeProfile(
        Material.JUNGLE_LOG, Material.JUNGLE_LEAVES, Material.JUNGLE_SAPLING, 3, 5, 3, false, Shape.ARBOR, false);

    Material material(final FruitTreeParts.Kind kind) {
        return switch (kind) {
        case SOIL -> log();
        case SAPLING, VINE_TIP, VINE_BUD, VINE -> Material.AIR;
        case ROOT -> Material.ROOTED_DIRT;
        case TRUNK, BRANCH -> log();
        case TRUNK_SHOOT, BRANCH_SHOOT, LEAF -> leaves();
        case POD -> Material.COCOA;
        };
    }

    public enum Shape {
        BRANCHING, PALM, BANANA, ARBOR;
    }
}
