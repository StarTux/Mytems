package com.cavetale.mytems.farming;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import org.junit.Test;
import static com.cavetale.core.util.CamelCase.toCamelCase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class FarmingTest {
    @Test
    public void seasonChangesAtMondayMidnightUtcMinusEleven() {
        final Instant summer = Instant.parse("2025-01-06T11:00:00Z");
        assertEquals(Season.SPRING, Season.getCurrentSeason(summer.minusMillis(1)));
        assertEquals(summer, Season.getNextWeekStart(summer.minusMillis(1)));
        assertEquals(Season.SUMMER, Season.getCurrentSeason(summer));
        assertEquals(Instant.parse("2025-01-13T11:00:00Z"), Season.getNextWeekStart(summer));
        assertEquals(Season.WINTER, Season.getCurrentSeason(Instant.parse("2024-12-30T10:59:59Z")));
    }

    @Test
    public void anUnloadedCropCanMissAnOffSeason() {
        final Instant summer = Instant.parse("2025-01-06T11:00:00Z");
        final Instant fall = Instant.parse("2025-01-13T11:00:00Z");
        final Set<Season> seasons = Set.of(Season.SPRING, Season.FALL);
        assertTrue(Season.stayedInSeason(summer, summer.minusMillis(1), seasons));
        assertFalse(Season.stayedInSeason(summer, fall, seasons));
        assertTrue(Season.stayedInSeason(summer, fall, Set.of(Season.SUMMER, Season.FALL)));
    }

    @Test
    public void test() {
        PlantLocation oldPlantLocation = null;
        for (CropGroup cropGroup : CropGroup.values()) {
            int count = 0;
            final EnumSet<GrowthType> growthTypes = EnumSet.noneOf(GrowthType.class);
            for (FarmingPlantType farmingPlantType : FarmingPlantType.values()) {
                if (farmingPlantType.getCropGroup() != cropGroup) {
                    continue;
                }
                count += 1;
                growthTypes.add(farmingPlantType.getGrowthType());
            }
            if (count == 0) {
                System.err.println("Unused Crop Group: " + cropGroup);
            }
            if (growthTypes.size() != 1) {
                System.err.println("Multiple growth types: " + cropGroup + ": " + growthTypes);
            }
            if (oldPlantLocation != cropGroup.getPlantLocation()) {
                oldPlantLocation = cropGroup.getPlantLocation();
                System.out.println("");
                System.out.println("    // " + toCamelCase(" ", oldPlantLocation));
            }
            System.out.println("    " + cropGroup
                               + "(PlantLocation." + cropGroup.getPlantLocation()
                               + ", GrowthType." + growthTypes.iterator().next()
                               + ", WateringNeed." + cropGroup.getWateringNeed()
                               + "),");
        }
    }
}
