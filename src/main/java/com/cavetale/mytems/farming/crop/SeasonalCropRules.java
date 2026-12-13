package com.cavetale.mytems.farming.crop;

import com.cavetale.mytems.farming.Climate;
import com.cavetale.mytems.farming.season.GrowingSeason;
import com.cavetale.mytems.farming.season.SeasonWindow;
import java.time.Instant;
import org.bukkit.block.Block;

public sealed interface SeasonalCropRules extends CropRules permits FarmlandRules, MushroomRules, PitayaRules {
    GrowingSeason growingSeason();
    boolean allowsLight(int sky, int block);

    default CropLifetime lifetime() {
        return CropLifetime.PERENNIAL;
    }

    default boolean perennial() {
        return lifetime().maxDormancies() > 0;
    }

    default boolean canGrow(final Climate climate, final SeasonWindow season) {
        return growingSeason().allows(climate, season);
    }

    @Override
    default String plantingProblem(final Block soil, final Instant now) {
        return growingSeason().plantingProblem(soil, now);
    }

    @Override
    default String growthProblem(final Block soil) {
        final Block above = soil.getRelative(0, 1, 0);
        return allowsLight(above.getLightFromSky(), above.getLightFromBlocks()) ? null : "Unsuitable light.";
    }
}
