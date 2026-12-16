package com.cavetale.mytems.farming.tree;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.PlantRules;
import com.cavetale.mytems.farming.season.SeasonWindow;

public record FruitTreeRules(FruitTreeProfile profile, TreeGrowthRules tree, FruitProductionRules fruit) implements PlantRules {

    public boolean canRipen(final Climate climate, final SeasonWindow season) {
        return tree.leafySeason(season) && fruit.ripening().allows(climate, season);
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant on farmland in daylight. Water every " + PlantLore.growthTime(FruitTree.WATERING_DAYS)
                       + " until the trunk appears."
                       + " Leave room for the crown above and roots below.");
        lore.plantingWindows(tree.growingSeason());
        lore.paragraph("Fruit season: " + fruit.ripening().describe());
        if (profile.fruitOnWood()) {
            lore.paragraph("Right-click or break a cocoa pod to harvest it.");
        } else if (profile.shape() == FruitTreeProfile.Shape.ARBOR) {
            lore.paragraph("Right-click a hanging vine with visible fruit to harvest it.");
        } else {
            lore.paragraph("Right-click a leaf with visible fruit to harvest it.");
        }
    }
}
