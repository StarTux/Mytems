package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.season.SeasonSchedule;
import com.cavetale.mytems.farming.season.SeasonWindow;

public interface SeasonalCropRules extends CropRules {
    SeasonSchedule planting();
    SeasonSchedule growth();
    boolean perennial();
    boolean allowsLight(int sky, int block);

    default boolean canGrow(final Climate climate, final SeasonWindow season) {
        return growth().allows(climate, season);
    }
}
