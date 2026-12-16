package com.cavetale.mytems.farming.inspection;

import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.fruiting.FruitingRequirement;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public final class PlantOverviewTest {
    @Test
    public void timesAreRounded() {
        assertEquals("a few minutes", PlantOverview.approximate(Duration.ofMinutes(1)));
        assertEquals("about 20 minutes", PlantOverview.approximate(Duration.ofMinutes(19)));
        assertEquals("about 1 hour", PlantOverview.approximate(Duration.ofMinutes(58)));
        assertEquals("about 1½ hours", PlantOverview.approximate(Duration.ofMinutes(89)));
        assertEquals("about 9½ hours", PlantOverview.approximate(Duration.ofMinutes(560)));
    }

    @Test
    public void everySpecialRequirementHasAHint() {
        for (final PlantVariety variety : PlantVariety.values()) {
            if (variety.getFruiting() != FruitingRequirement.NONE) assertNotNull(variety.name(), variety.getFruiting().craving());
        }
    }
}
