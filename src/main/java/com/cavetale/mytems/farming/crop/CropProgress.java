package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.season.SeasonWindow;
import org.bukkit.persistence.PersistentDataContainer;
import static com.cavetale.mytems.farming.FarmingKeys.*;

/** A live view of a crop's tag. The caller persists changes. */
public record CropProgress(CropRules rules, PersistentDataContainer tag) {
    public int age() {
        return AGE.getInt(tag, 0);
    }

    public int fruitAge() {
        return FRUIT_AGE.getInt(tag, 0);
    }

    public int harvests() {
        return HARVESTS.getInt(tag, 0);
    }

    public boolean mature() {
        return age() >= rules.maturityDays();
    }

    public boolean ripe() {
        return mature() && fruitAge() >= rules.regrowthDays();
    }

    public boolean inProductionSeason(final Climate climate, final SeasonWindow window) {
        return !(rules instanceof SeasonalCropRules field) || field.production() == null
            || field.production().season().allows(climate, window);
    }

    public CropPhase phase(final Climate climate, final SeasonWindow window) {
        if (rules instanceof SeasonalCropRules seasonal && !seasonal.canGrow(climate, window)) return CropPhase.DORMANT;
        if (!mature()) return CropPhase.GROWING;
        if (harvests() >= rules.maxHarvests()) return CropPhase.EXHAUSTED;
        if (!inProductionSeason(climate, window)) return CropPhase.MATURE;
        return ripe() ? CropPhase.RIPE : CropPhase.FRUITING;
    }

    public int wateringDays(final CropPhase phase) {
        if (!(rules instanceof SeasonalCropRules field)) return 0;
        return switch (phase) {
        case GROWING -> field.wateringDays();
        case FRUITING -> field.production() == null ? field.wateringDays() : field.production().wateringDays();
        default -> 0;
        };
    }

    public void advance() {
        if (!mature()) {
            AGE.setInt(tag, age() + 1);
        } else if (!ripe()) {
            FRUIT_AGE.setInt(tag, fruitAge() + 1);
        }
    }

    public boolean survivesHarvest() {
        return rules.doesRegrow() && (harvests() + 1 < rules.maxHarvests()
                                      || rules instanceof SeasonalCropRules seasonal && seasonal.perennial());
    }

    public void harvest() {
        HARVESTS.setInt(tag, harvests() + 1);
        clearFruit();
    }

    public void clearFruit() {
        FRUIT_AGE.remove(tag);
        GROWTH_START.remove(tag);
    }

    public void enterDormancy() {
        clearFruit();
        HARVESTS.remove(tag);
        if (rules instanceof SeasonalCropRules seasonal && !seasonal.perennial()) AGE.remove(tag);
    }
}
