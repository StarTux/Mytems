package com.cavetale.mytems.farming.inspection;

import com.cavetale.mytems.farming.PlantVariety;
import com.cavetale.mytems.farming.fruiting.FruitingRequirement;
import com.cavetale.mytems.farming.season.SeasonWindow;
import java.time.Duration;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public final class PlantOverviewTest {
    private static List<String> plain(final List<Component> lines) {
        return lines.stream().map(PlainTextComponentSerializer.plainText()::serialize).toList();
    }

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
