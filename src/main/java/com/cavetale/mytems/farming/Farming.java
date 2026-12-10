package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import com.cavetale.mytems.farming.tree.FruitTree;
import com.cavetale.mytems.farming.tree.FruitTreeProfile;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;

public final class Farming {
    private final Map<PlantVariety, FarmlandPlantBlock> farmlandPlants = new EnumMap<>(PlantVariety.class);
    private final Map<PlantVariety, FruitTree> fruitTrees = new EnumMap<>(PlantVariety.class);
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
            final FruitTreeProfile profile = fruitTreeProfile(variety);
            if (profile != null && variety.getRules() instanceof FruitTreeRules rules) {
                final FruitTree tree = new FruitTree(variety, rules, profile);
                tree.register(registry);
                fruitTrees.put(variety, tree);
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

    static FruitTreeProfile fruitTreeProfile(final PlantVariety variety) {
        return switch (variety) {
        case GRANNY_SMITH_APPLE, HONEYCRISP_APPLE, RED_DELICIOUS_APPLE -> FruitTreeProfile.OAK;
        case BLACK_CHERRY, MORELLO_CHERRY, QUEEN_ANNE_CHERRY -> FruitTreeProfile.CHERRY;
        case SIMCA_PLUM -> FruitTreeProfile.PLUM;
        case SPICY_FIG -> FruitTreeProfile.FIG;
        case EUREKA_LEMON, NAVEL_ORANGE -> FruitTreeProfile.CITRUS;
        case HASS_AVOCADO -> FruitTreeProfile.AVOCADO;
        case PICUAL_OLIVE -> FruitTreeProfile.OLIVE;
        case DWARF_COCONUT -> FruitTreeProfile.DWARF_PALM;
        case GIANT_COCONUT -> FruitTreeProfile.GIANT_PALM;
        case BLUESHELL_BANANA, CAVENDISH_BANANA -> FruitTreeProfile.BANANA;
        case CRIOLLO_COCOA, FORASTERO_COCOA -> FruitTreeProfile.COCOA;
        default -> null;
        };
    }

    FruitTree getFruitTree(final PlantVariety variety) {
        return fruitTrees.get(variety);
    }
}
