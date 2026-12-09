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
            assertEquals(node.isLeaf(), node.index() >= plan.logCount() && !plan.roots().contains(node));
            assertTrue(node.parent() >= -1 && node.parent() < node.index());
            final AppleTreePlan.Node parent = node.parent() < 0 ? AppleTreePlan.SOIL : nodes.get(node.parent());
            if (plan.roots().contains(node)) assertTrue(node.offset().y <= 0);
            final Vec3i difference = node.offset().subtract(parent.offset());
            assertEquals(1, Math.abs(difference.x) + Math.abs(difference.y) + Math.abs(difference.z));
            if (node.part() == AppleTreePlan.Part.FRUIT_LEAF) {
                assertFalse(parent.isLeaf());
                fruitClearance.add(Vec3i.of(node.offset().x, node.offset().y - 1, node.offset().z));
            }
        }
        assertEquals(Vec3i.of(0, 1, 0), nodes.getFirst().offset());
        assertEquals(Vec3i.of(0, 2, 0), nodes.get(1).offset());
        assertFalse(positions.contains(AppleTreePlan.SOIL.offset()));
        assertTrue(plan.roots().stream().filter(n -> n.parent() == -1).count() > 1);
        assertFalse(fruitClearance.isEmpty());
        for (Vec3i below : fruitClearance) assertFalse(positions.contains(below));
    }
}
