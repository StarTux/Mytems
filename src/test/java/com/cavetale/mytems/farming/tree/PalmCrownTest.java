package com.cavetale.mytems.farming.tree;

import com.cavetale.core.struct.Vec3i;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class PalmCrownTest {
    @Test
    public void frondsStayConnectedAndInsideTheGrowthSite() {
        for (FruitTreeProfile profile : List.of(FruitTreeProfile.DWARF_PALM, FruitTreeProfile.GIANT_PALM)) {
            for (int seed = 0; seed < 32; seed += 1) {
                final String tree = new UUID(0L, seed).toString();
                final FruitTreeGrowth growth = FruitTreeGrowth.of(tree, profile);
                assertEquals(growth.height(), growth.logs());
                final List<List<Vec3i>> fronds = PalmCrown.fronds(profile.limbLength(), tree);
                assertEquals(8, fronds.size());
                final Set<Vec3i> crown = new HashSet<>();
                for (List<Vec3i> frond : fronds) {
                    Vec3i parent = Vec3i.of(0, 0, 0);
                    for (Vec3i offset : frond) {
                        assertTrue(crown.add(offset));
                        assertTrue(Math.abs(offset.x - parent.x) <= 1);
                        assertTrue(Math.abs(offset.y - parent.y) <= 1);
                        assertTrue(Math.abs(offset.z - parent.z) <= 1);
                        assertTrue(growth.siteIndex(offset.x, growth.height() + offset.y, offset.z) >= 0);
                        parent = offset;
                    }
                }
            }
        }
    }
}
