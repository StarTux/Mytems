package com.cavetale.mytems.farming;

import com.cavetale.mytems.farming.fruiting.FruitingRequirement;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public final class FruitingRequirementTest {
    private static PersistentDataContainer tag() {
        final Map<Object, Object> values = new HashMap<>();
        return (PersistentDataContainer) Proxy.newProxyInstance(PersistentDataContainer.class.getClassLoader(),
            new Class<?>[] {PersistentDataContainer.class}, (proxy, method, args) -> switch (method.getName()) {
            case "getOrDefault" -> values.getOrDefault(args[0], args[2]);
            case "set" -> values.put(args[0], args[2]);
            default -> throw new AssertionError(method);
            });
    }

    private static void checkCost(final PlantVariety variety, final FarmingKeys key, final int cost) {
        final FruitingRequirement requirement = variety.getFruiting();
        final PersistentDataContainer tag = tag();
        key.setInt(tag, cost - 1);
        assertFalse(requirement.isSatisfied(tag));
        key.setInt(tag, cost * 2);
        assertTrue(requirement.isSatisfied(tag));
        requirement.consume(tag);
        assertEquals(cost, key.getInt(tag, 0));
        assertTrue(requirement.isSatisfied(tag));
        requirement.consume(tag);
        assertFalse(requirement.isSatisfied(tag));
        assertEquals(0, key.getInt(tag, -1));
    }

    @Test
    public void chargesAreSpecificToTheVariety() {
        checkCost(PlantVariety.CANDY_GRAPE, FarmingKeys.SUGAR, 2);
        checkCost(PlantVariety.TURBO_COFFEE, FarmingKeys.LIGHTNING_CHARGE, 1);
        checkCost(PlantVariety.BLUESHELL_BANANA, FarmingKeys.BLUESHELL_POINTS, 3);
        assertSame(FruitingRequirement.NONE, PlantVariety.ARABICA_COFFEE.getFruiting());
        assertSame(FruitingRequirement.NONE, PlantVariety.CAVENDISH_BANANA.getFruiting());
    }

    @Test
    public void rainRetainsPartialCharges() {
        final FruitingRequirement tea = PlantVariety.SUNSET_TEA.getFruiting();
        final PersistentDataContainer tag = tag();
        FarmingKeys.RAIN_MILLIS.setLong(tag, Duration.ofMinutes(6).toMillis());
        assertTrue(tea.isSatisfied(tag));
        tea.consume(tag);
        assertFalse(tea.isSatisfied(tag));
        assertEquals(Duration.ofMinutes(1).toMillis(), FarmingKeys.RAIN_MILLIS.getLong(tag, 0L));
    }
}
