package com.cavetale.mytems.farming;

import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.PlacedBlock;
import java.time.Instant;

/** A plant with a manual equivalent of one growth day. */
public interface GrowthTestable extends BlockBehavior.RandomTicking {
    void cheatGrowth(PlacedBlock placement, Instant now);
}
