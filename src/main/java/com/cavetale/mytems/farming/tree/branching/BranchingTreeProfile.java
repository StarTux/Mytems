package com.cavetale.mytems.farming.tree.branching;

import org.bukkit.Material;

public record BranchingTreeProfile(Material log, Material leaves, Material sapling,
                                  int minHeight, int maxHeight, int maxBranchLength, boolean evergreen) {
    public static final BranchingTreeProfile OAK = new BranchingTreeProfile(
        Material.OAK_LOG, Material.OAK_LEAVES, Material.OAK_SAPLING, 7, 14, 5, false);
    public static final BranchingTreeProfile CHERRY = new BranchingTreeProfile(
        Material.CHERRY_LOG, Material.CHERRY_LEAVES, Material.CHERRY_SAPLING, 7, 14, 5, false);
    public static final BranchingTreeProfile PLUM = new BranchingTreeProfile(
        Material.DARK_OAK_LOG, Material.OAK_LEAVES, Material.DARK_OAK_SAPLING, 6, 9, 4, false);
    public static final BranchingTreeProfile FIG = new BranchingTreeProfile(
        Material.OAK_LOG, Material.JUNGLE_LEAVES, Material.OAK_SAPLING, 5, 8, 5, false);
    public static final BranchingTreeProfile CITRUS = new BranchingTreeProfile(
        Material.JUNGLE_LOG, Material.AZALEA_LEAVES, Material.AZALEA, 5, 8, 4, true);
    public static final BranchingTreeProfile AVOCADO = new BranchingTreeProfile(
        Material.JUNGLE_LOG, Material.JUNGLE_LEAVES, Material.JUNGLE_SAPLING, 8, 14, 5, true);
    public static final BranchingTreeProfile OLIVE = new BranchingTreeProfile(
        Material.ACACIA_LOG, Material.ACACIA_LEAVES, Material.ACACIA_SAPLING, 5, 8, 5, true);
}
