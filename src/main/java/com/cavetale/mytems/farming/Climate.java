package com.cavetale.mytems.farming;

import lombok.Getter;
import org.bukkit.block.Block;
import static com.cavetale.core.util.CamelCase.toCamelCase;

@Getter
public enum Climate {
    COOL,
    TEMPERATE,
    HOT,
    ;

    private final String displayName = toCamelCase(" ", this);

    public static Climate of(final Block block) {
        return ofTemperature(block.getTemperature());
    }

    static Climate ofTemperature(final double temperature) {
        if (temperature < 0.3) return COOL;
        if (temperature >= 0.9) return HOT;
        return TEMPERATE;
    }
}
