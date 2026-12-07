package com.cavetale.mytems.farming;

import java.util.concurrent.ThreadLocalRandom;

public record HarvestYield(int min, int max) {
    public HarvestYield {
        if (min < 1 || max < min) throw new IllegalArgumentException("Invalid harvest yield");
    }

    public int roll() {
        return min == max ? min : min + ThreadLocalRandom.current().nextInt(max - min + 1);
    }

    public String describe() {
        return min == max ? Integer.toString(min) : min + "-" + max;
    }
}
