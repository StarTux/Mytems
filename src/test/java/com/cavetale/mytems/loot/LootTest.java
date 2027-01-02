package com.cavetale.mytems.loot;

import com.cavetale.mytems.Mytems;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public final class LootTest {
    @Test
    public void seedsAreDistinctAndRepeatable() {
        final Set<Mytems> seen = new HashSet<>();
        for (int i = 0; i < 1000; i += 1) {
            final List<Mytems> seeds = Loot.pickSeeds(new Random(i));
            assertEquals(Loot.SEED_KINDS, new HashSet<>(seeds).size());
            assertEquals(seeds, Loot.pickSeeds(new Random(i)));
            seen.addAll(seeds);
        }
        assertEquals(Loot.SINGLE_HARVEST.size() + Loot.KEEPS_BEARING.size(), seen.size());
    }
}
