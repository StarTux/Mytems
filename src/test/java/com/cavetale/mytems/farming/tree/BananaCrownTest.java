package com.cavetale.mytems.farming.tree;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.mytems.farming.PlantVariety;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public final class BananaCrownTest {
    @Test
    public void fruitingLeavesSurroundTheStalk() {
        final int spread = FruitTreeProfile.BANANA.limbLength();
        final Set<Vec3i> sites = new HashSet<>();
        for (List<Vec3i> path : BananaCrown.blades(spread, new UUID(1L, 0L).toString())) {
            if (path.size() == 1) sites.add(path.getFirst());
        }
        assertEquals(Set.of(Vec3i.of(1, 0, 0), Vec3i.of(-1, 0, 0), Vec3i.of(0, 0, 1), Vec3i.of(0, 0, -1)), sites);
    }

    @Test
    public void sunlightSupportsUpToThreeBunches() {
        for (PlantVariety variety : List.of(PlantVariety.CAVENDISH_BANANA, PlantVariety.PLANTAIN, PlantVariety.BLUESHELL_BANANA)) {
            final FruitProductionRules fruit = ((FruitTreeRules) variety.getRules()).fruit();
            assertEquals(1, fruit.capacity(7));
            assertEquals(2, fruit.capacity(8));
            assertEquals(3, fruit.capacity(16));
            assertEquals(3, fruit.capacity(32));
        }
    }
}
