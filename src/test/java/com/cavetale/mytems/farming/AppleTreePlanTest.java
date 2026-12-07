package com.cavetale.mytems.farming;

import com.cavetale.core.struct.Vec3i;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class AppleTreePlanTest {
    @Test
    public void partsGrowFromAdjacentParents() {
        final AppleTreePlan plan = AppleTreePlan.STANDARD;
        final List<AppleTreePlan.Node> nodes = plan.nodes();
        final Set<Vec3i> positions = new HashSet<>();
        final Set<Vec3i> fruitClearance = new HashSet<>();
        assertEquals(-1, nodes.getFirst().parent());
        for (AppleTreePlan.Node node : nodes) {
            assertTrue(positions.add(node.offset()));
            assertEquals(node.isLeaf(), node.index() >= plan.logCount());
            if (node.index() == 0) continue;
            assertTrue(node.parent() >= 0 && node.parent() < node.index());
            final AppleTreePlan.Node parent = nodes.get(node.parent());
            final Vec3i difference = node.offset().subtract(parent.offset());
            assertEquals(1, Math.abs(difference.x) + Math.abs(difference.y) + Math.abs(difference.z));
            if (node.part() == AppleTreePlan.Part.FRUIT_LEAF) {
                assertFalse(parent.isLeaf());
                fruitClearance.add(Vec3i.of(node.offset().x, node.offset().y - 1, node.offset().z));
            }
        }
        assertFalse(fruitClearance.isEmpty());
        for (Vec3i below : fruitClearance) assertFalse(positions.contains(below));
    }
}
