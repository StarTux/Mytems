package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import com.cavetale.mytems.farming.tree.branching.BranchingFruitTree;
import com.cavetale.mytems.farming.tree.branching.BranchingTreeProfile;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;

public final class Farming {
    private final Map<PlantVariety, FarmlandPlantBlock> farmlandPlants = new EnumMap<>(PlantVariety.class);
    private final Map<PlantVariety, BranchingFruitTree> branchingTrees = new EnumMap<>(PlantVariety.class);
    private SeasonCycle seasonCycle;

    public void enable(final BlockRegistry registry) {
        seasonCycle = new SeasonCycle(Instant.now());
        for (PlantVariety variety : PlantVariety.values()) {
            if (variety.getRules() instanceof FarmlandRules rules) {
                final FarmlandPlantBlock plant = new FarmlandPlantBlock(variety, rules);
                plant.register(registry);
                farmlandPlants.put(variety, plant);
                continue;
            }
            final BranchingTreeProfile profile = branchingTreeProfile(variety);
            if (profile != null && variety.getRules() instanceof FruitTreeRules rules) {
                final BranchingFruitTree tree = new BranchingFruitTree(variety, rules, profile);
                tree.register(registry);
                branchingTrees.put(variety, tree);
            } else {
                // Keep recognizing crop markers until the remaining lifecycles are implemented.
                registry.register(variety.getHarvestItem().getId(), new BlockBehavior() { }, BlockType.EditPolicy.PROTECT);
            }
        }
    }

    public static SeasonCycle seasons() {
        return mytemsPlugin().getFarming().seasonCycle;
    }

    FarmlandPlantBlock getFarmlandPlant(final PlantVariety variety) {
        return farmlandPlants.get(variety);
    }

    static BranchingTreeProfile branchingTreeProfile(final PlantVariety variety) {
        return switch (variety) {
        case GRANNY_SMITH_APPLE, HONEYCRISP_APPLE, RED_DELICIOUS_APPLE -> BranchingTreeProfile.OAK;
        case BLACK_CHERRY, MORELLO_CHERRY, QUEEN_ANNE_CHERRY -> BranchingTreeProfile.CHERRY;
        case SIMCA_PLUM -> BranchingTreeProfile.PLUM;
        case SPICY_FIG -> BranchingTreeProfile.FIG;
        case EUREKA_LEMON, NAVEL_ORANGE -> BranchingTreeProfile.CITRUS;
        case HASS_AVOCADO -> BranchingTreeProfile.AVOCADO;
        case PICUAL_OLIVE -> BranchingTreeProfile.OLIVE;
        default -> null;
        };
    }

    BranchingFruitTree getBranchingFruitTree(final PlantVariety variety) {
        return branchingTrees.get(variety);
    }
}
