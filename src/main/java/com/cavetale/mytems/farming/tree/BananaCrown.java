package com.cavetale.mytems.farming.tree;

import com.cavetale.core.struct.Vec3i;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** A low crown with wide, mostly level blades and four stalk-side fruiting leaves. */
final class BananaCrown {
    private BananaCrown() { }

    static List<List<Vec3i>> blades(final int spread, final String tree) {
        final Random random = new Random(UUID.fromString(tree).getMostSignificantBits());
        final List<Vec3i> directions = new ArrayList<>(List.of(
                Vec3i.of(1, 0, 0), Vec3i.of(0, 0, 1), Vec3i.of(-1, 0, 0), Vec3i.of(0, 0, -1)));
        Collections.shuffle(directions, random);

        final List<List<Vec3i>> paths = new ArrayList<>();
        for (Vec3i direction : directions) {
            paths.add(List.of(direction));
            final int reach = random.nextInt(spread - 1, spread + 1);
            final List<Vec3i> midrib = new ArrayList<>();
            for (int step = 1; step <= reach; step += 1) {
                midrib.add(Vec3i.of(step * direction.x, step == reach ? 0 : 1, step * direction.z));
            }
            paths.add(midrib);
            for (int step = 2; step < reach; step += 1) {
                final Vec3i middle = midrib.get(step - 1);
                for (int side : new int[]{-1, 1}) {
                    final List<Vec3i> edge = new ArrayList<>(midrib.subList(0, step));
                    edge.add(Vec3i.of(middle.x + side * direction.z, middle.y, middle.z - side * direction.x));
                    paths.add(edge);
                }
            }
        }
        return paths;
    }
}
