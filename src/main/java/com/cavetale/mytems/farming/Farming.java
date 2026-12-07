package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import java.util.EnumMap;
import java.util.Map;

public final class Farming {
    private final Map<PlantVariety, FarmlandPlantBlock> farmlandPlants = new EnumMap<>(PlantVariety.class);

    public void enable(final BlockRegistry registry) {
        for (PlantVariety variety : PlantVariety.values()) {
            if (variety.getRules() instanceof FarmlandRules rules) {
                final FarmlandPlantBlock plant = new FarmlandPlantBlock(variety, rules);
                plant.register(registry);
                farmlandPlants.put(variety, plant);
            } else {
                // Keep recognizing crop markers until the remaining lifecycles are implemented.
                registry.register(variety.getHarvestItem().getId(), new BlockBehavior() { }, BlockType.EditPolicy.PROTECT);
            }
        }
    }

    FarmlandPlantBlock getFarmlandPlant(final PlantVariety variety) {
        return farmlandPlants.get(variety);
    }
}
