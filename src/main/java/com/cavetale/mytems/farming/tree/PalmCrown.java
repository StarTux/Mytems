package com.cavetale.mytems.farming.tree;

import com.cavetale.core.struct.Vec3i;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Short rising fronds with drooping tips, each grown outward from the trunk. */
final class PalmCrown {
    private static final List<Vec3i> DIRECTIONS = List.of(
        Vec3i.of(1, 0, 0), Vec3i.of(1, 0, 1), Vec3i.of(0, 0, 1), Vec3i.of(-1, 0, 1),
        Vec3i.of(-1, 0, 0), Vec3i.of(-1, 0, -1), Vec3i.of(0, 0, -1), Vec3i.of(1, 0, -1));

    private PalmCrown() { }

    static List<List<Vec3i>> fronds(final int spread, final String tree) {
        final UUID id = UUID.fromString(tree);
        final Random random = new Random(id.getLeastSignificantBits());
        final List<Vec3i> directions = new ArrayList<>(DIRECTIONS);
        Collections.shuffle(directions, random);
        final List<List<Vec3i>> fronds = new ArrayList<>();
        for (Vec3i direction : directions) {
            final boolean diagonal = direction.x != 0 && direction.z != 0;
            final int reach = diagonal ? random.nextInt(2, 4) : random.nextInt(spread - 1, spread + 1);
            final List<Vec3i> frond = new ArrayList<>();
            for (int step = 1; step <= reach; step += 1) {
                final int y = step <= 2 ? 1 : step >= 4 && step == reach ? -1 : 0;
                frond.add(Vec3i.of(step * direction.x, y, step * direction.z));
            }
            fronds.add(frond);
        }
        return fronds;
    }
}
