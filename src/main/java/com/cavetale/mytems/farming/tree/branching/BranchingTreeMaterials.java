package com.cavetale.mytems.farming.tree.branching;

import org.bukkit.Material;

public record BranchingTreeMaterials(Material log, Material leaves, Material sapling) {
    public static final BranchingTreeMaterials OAK = new BranchingTreeMaterials(Material.OAK_LOG, Material.OAK_LEAVES, Material.OAK_SAPLING);
    public static final BranchingTreeMaterials CHERRY = new BranchingTreeMaterials(Material.CHERRY_LOG, Material.CHERRY_LEAVES, Material.CHERRY_SAPLING);
}
