package com.cavetale.mytems.item.finder;

import com.cavetale.core.struct.Vec3i;
import com.cavetale.core.structure.Structure;

/**
 * A structure in view of the FinderCompass.
 *
 * @param structure the structure
 * @param type the type of the structure
 * @param vector the location within the structure to point at
 * @param distance the horizontal distance to the structure center
 * @param angle the horizontal angle in degrees between the player's
 *     viewing direction and the vector. Negative is left, positive is
 *     right.
 */
record Found(Structure structure, FoundType type, Vec3i vector, int distance, double angle) { }
