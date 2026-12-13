package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.tree.FruitTreeParts.Kind;
import com.cavetale.mytems.farming.tree.FruitTreeParts.Part;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.block.BlockFace;
import static com.cavetale.mytems.farming.crop.CropTick.MINIMUM_SKY_LIGHT;

/** A snapshot of the currently loaded structure. Rebuild after pruning. */
final class TreeSurvey {
    private final FruitTreeParts parts;
    private final FruitTreeProfile profile;
    final List<Part> logs = new ArrayList<>();
    final List<Part> roots = new ArrayList<>();
    final List<Part> leaves = new ArrayList<>();
    final List<Part> vines = new ArrayList<>();
    final List<Part> shoots = new ArrayList<>();
    boolean incomplete;
    int daylitLeaves;
    int sunlitLeaves;
    int fruit;

    Part trunkTip() {
        return logs.stream().filter(part -> part.kind() == Kind.TRUNK)
            .max(Comparator.comparingInt(part -> part.block().getY())).orElse(null);
    }

    int requiredRoots() {
        return 1 + logs.size() / 12;
    }

    int requiredLeaves() {
        return 1 + logs.size() / 8;
    }

    boolean healthy() {
        return !incomplete && roots.size() >= requiredRoots() && daylitLeaves >= requiredLeaves();
    }

    TreeSurvey(final FruitTreeParts parts, final FruitTreeProfile profile, final Part root) {
        this.parts = parts;
        this.profile = profile;
        surveyChildren(root);
    }

    private void surveyChildren(final Part parent) {
        final FruitTreeParts.Children children = parts.children(parent, false);
        incomplete |= children.incomplete();
        for (Part part : children.parts()) {
            if (part.block().getType() != profile.material(part.kind())) continue;
            switch (part.kind()) {
            case TRUNK, BRANCH -> logs.add(part);
            case ROOT -> roots.add(part);
            case VINE_TIP, VINE_BUD, VINE -> vines.add(part);
            case LEAF -> leaves.add(part);
            case TRUNK_SHOOT, BRANCH_SHOOT -> shoots.add(part);
            default -> { }
            }
            if (part.block().getType() == profile.leaves() && part.block().getLightFromSky() >= MINIMUM_SKY_LIGHT) {
                daylitLeaves += 1;
            }
            if (part.kind() == Kind.LEAF && part.block().getRelative(BlockFace.UP).getLightFromSky() == 15) {
                sunlitLeaves += 1;
            }
            if ((part.kind() == Kind.LEAF || part.kind() == Kind.POD || part.kind() == Kind.VINE) && part.fruit() > 0) fruit += 1;
            surveyChildren(part);
        }
    }
}
