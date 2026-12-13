package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import org.bukkit.block.Block;

record GrowthStep(Part parent, Block block, Kind kind, int remaining) { }
