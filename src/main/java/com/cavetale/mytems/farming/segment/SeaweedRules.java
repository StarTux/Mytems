package com.cavetale.mytems.farming.segment;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.PlantLore;
import com.cavetale.mytems.farming.PlantModel;
import com.cavetale.mytems.farming.PlantRules;
import java.util.Set;
import java.util.stream.Collectors;
import static com.cavetale.mytems.farming.Climate.*;
import static com.cavetale.mytems.farming.PlantModel.*;

public record SeaweedRules(Set<Climate> climates, int height, int growthDays,
                           PlantModel sprout, PlantModel base, PlantModel middle, PlantModel tip) implements PlantRules {
    public static final SeaweedRules NORI = new SeaweedRules(Set.of(TEMPERATE, HOT), 4, 2,
                                                     NORI_BOTTOM_0, NORI_BOTTOM_1, NORI_MIDDLE, NORI_TOP);
    public static final SeaweedRules WAKAME = new SeaweedRules(Set.of(COOL, TEMPERATE), 7, 3,
                                                       WAKAME_BOTTOM_0, WAKAME_BOTTOM_1, WAKAME_MIDDLE, WAKAME_TOP);

    public String climateNames() {
        return climates.stream().sorted().map(Climate::getDisplayName).collect(Collectors.joining(" or "));
    }

    PlantModel model(final int level, final int size) {
        if (level == 1) return size == 1 ? sprout : base;
        return level == size ? tip : middle;
    }

    @Override
    public void addLore(final PlantLore lore) {
        lore.paragraph("Plant underwater on sand, gravel or clay in " + climateNames()
                       + " climates. Needs daylight and source water. Grows one block every "
                       + PlantLore.growthTime(growthDays) + ", up to " + height + " blocks."
                       + " Left-click a segment to harvest it and everything above.");
    }
}
