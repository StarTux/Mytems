package com.cavetale.mytems.farming;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.persistence.PersistentDataContainer;

public final class FarmingTestData {
    private FarmingTestData() { }

    public static PersistentDataContainer tag() {
        final Map<Object, Object> values = new HashMap<>();
        return (PersistentDataContainer) Proxy.newProxyInstance(PersistentDataContainer.class.getClassLoader(),
            new Class<?>[] {PersistentDataContainer.class}, (proxy, method, args) -> switch (method.getName()) {
            case "get" -> values.get(args[0]);
            case "has" -> values.containsKey(args[0]);
            case "remove" -> values.remove(args[0]);
            case "getOrDefault" -> values.getOrDefault(args[0], args[2]);
            case "set" -> values.put(args[0], args[2]);
            default -> throw new AssertionError(method);
            });
    }
}
