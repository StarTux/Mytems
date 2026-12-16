package com.cavetale.mytems.farming;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.farming.crop.CropBlock;
import com.cavetale.mytems.farming.crop.CropRules;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonSync;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.segment.GlowBerryRules;
import com.cavetale.mytems.farming.segment.GlowBerryVine;
import com.cavetale.mytems.farming.segment.PlantSegments;
import com.cavetale.mytems.farming.segment.Seaweed;
import com.cavetale.mytems.farming.segment.SeaweedRules;
import com.cavetale.mytems.farming.tree.FruitTree;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import static com.cavetale.mytems.MytemsPlugin.registerMytem;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;

@RequiredArgsConstructor
public final class Farming {
    private static Farming instance;
    @Getter private final JavaPlugin plugin;
    private final Map<PlantVariety, PlantBehavior> plants = new EnumMap<>(PlantVariety.class);
    private SeasonSync seasonSync;

    public void enable() {
        instance = this;
        seasonSync = new SeasonSync(plugin);
        seasonSync.enable();
        registerItems();
        registerBlocks(blockRegistry());
        new FarmingCommand(plugin).enable();
        Bukkit.getPluginManager().registerEvents(new PlantSegments(), plugin);
        for (final PlantVariety variety : plants.keySet()) {
            if (variety.getFruiting() instanceof Listener listener) {
                Bukkit.getPluginManager().registerEvents(listener, plugin);
            }
        }
    }

    private void registerItems() {
        registerMytem(plugin, new GreenThumb(Mytems.GREEN_THUMB));
        for (final PlantVariety variety : PlantVariety.values()) {
            registerMytem(plugin, new PlantingItem(variety.getPlantingItem()));
        }
    }

    void registerBlocks(final BlockRegistry registry) {
        for (PlantVariety variety : PlantVariety.values()) {
            final PlantBehavior behavior = switch (variety.getRules()) {
            case CropRules rules -> new CropBlock(plugin, registry, variety, rules);
            case SeaweedRules rules -> new Seaweed(plugin, registry, variety, rules);
            case GlowBerryRules rules -> new GlowBerryVine(plugin, registry, variety, rules);
            case FruitTreeRules rules -> new FruitTree(plugin, registry, variety, rules);
            default -> throw new IllegalArgumentException("Missing plant behavior for " + variety);
            };
            plants.put(variety, behavior);
        }
    }

    public static Farming farming() {
        return instance;
    }

    public static SeasonCycle seasons() {
        return instance.seasonSync.getCycle();
    }

    public static SeasonCycle.Window setSeason(final SeasonWindow window, final Instant now) {
        return instance.seasonSync.set(window, now);
    }

    public PlantBehavior getPlant(final PlantVariety variety) {
        return plants.get(variety);
    }

    public CropBlock getCrop(final PlantVariety variety) {
        return getPlant(variety) instanceof CropBlock crop ? crop : null;
    }

    public FruitTree getFruitTree(final PlantVariety variety) {
        return getPlant(variety) instanceof FruitTree tree ? tree : null;
    }
}
