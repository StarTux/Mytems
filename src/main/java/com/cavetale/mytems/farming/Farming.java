package com.cavetale.mytems.farming;

import com.cavetale.mytems.MytemsPlugin;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonSync;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.tree.BlueshellBanana;
import com.cavetale.mytems.farming.tree.FruitTree;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import org.bukkit.Bukkit;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;

public final class Farming {
    private final Map<PlantVariety, PlantBehavior> plants = new EnumMap<>(PlantVariety.class);
    private SeasonSync seasonSync;

    public void enable() {
        final MytemsPlugin plugin = mytemsPlugin();
        seasonSync = new SeasonSync(plugin);
        seasonSync.enable();
        registerBlocks(plugin.getBlockRegistry());
        Bukkit.getPluginManager().registerEvents(new PlantSegments(), plugin);
        Bukkit.getPluginManager().registerEvents(new TurboCoffee(getCrop(PlantVariety.TURBO_COFFEE)), plugin);
        Bukkit.getPluginManager().registerEvents(new BlueshellBanana(getFruitTree(PlantVariety.BLUESHELL_BANANA)), plugin);
    }

    void registerBlocks(final BlockRegistry registry) {
        for (PlantVariety variety : PlantVariety.values()) {
            final PlantBehavior behavior = switch (variety.getRules()) {
            case CropRules rules -> new CropBlock(registry, variety, rules);
            case SeaweedRules rules -> new Seaweed(registry, variety, rules);
            case GlowBerryRules rules -> new GlowBerryVine(registry, variety, rules);
            case FruitTreeRules rules -> new FruitTree(registry, variety, rules);
            default -> throw new IllegalArgumentException("Missing plant behavior for " + variety);
            };
            plants.put(variety, behavior);
        }
    }

    public static SeasonCycle seasons() {
        return mytemsPlugin().getFarming().seasonSync.getCycle();
    }

    public static SeasonCycle.Window setSeason(final SeasonWindow window, final Instant now) {
        return mytemsPlugin().getFarming().seasonSync.set(window, now);
    }

    public PlantBehavior getPlant(final PlantVariety variety) {
        return plants.get(variety);
    }

    CropBlock getCrop(final PlantVariety variety) {
        return getPlant(variety) instanceof CropBlock crop ? crop : null;
    }

    FruitTree getFruitTree(final PlantVariety variety) {
        return getPlant(variety) instanceof FruitTree tree ? tree : null;
    }
}
