package com.cavetale.mytems.farming;

import com.cavetale.mytems.MytemsPlugin;
import com.cavetale.mytems.block.BlockBehavior;
import com.cavetale.mytems.block.BlockRegistry;
import com.cavetale.mytems.block.BlockType;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonSync;
import com.cavetale.mytems.farming.season.SeasonWindow;
import com.cavetale.mytems.farming.tree.BlueshellBanana;
import com.cavetale.mytems.farming.tree.FruitTree;
import com.cavetale.mytems.farming.tree.FruitTreeProfile;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import org.bukkit.Bukkit;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;

public final class Farming {
    private final Map<PlantVariety, CropBlock> crops = new EnumMap<>(PlantVariety.class);
    private final Map<PlantVariety, FruitTree> fruitTrees = new EnumMap<>(PlantVariety.class);
    private final Map<PlantVariety, PlantSegments.Column> columns = new EnumMap<>(PlantVariety.class);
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
            if (variety.getRules() instanceof CropRules rules) {
                final CropBlock plant = new CropBlock(variety, rules);
                plant.register(registry);
                crops.put(variety, plant);
                continue;
            }
            if (variety.getRules() instanceof SeaweedRules rules) {
                columns.put(variety, new Seaweed(registry, variety, rules));
                continue;
            }
            if (variety.getRules() instanceof GlowBerryRules rules) {
                columns.put(variety, new GlowBerryVine(registry, variety, rules));
                continue;
            }
            final FruitTreeProfile profile = fruitTreeProfile(variety);
            if (profile != null && variety.getRules() instanceof FruitTreeRules rules) {
                final FruitTree tree = new FruitTree(variety, rules, profile);
                tree.register(registry);
                fruitTrees.put(variety, tree);
            } else {
                // Keep recognizing crop markers until the remaining lifecycles are implemented.
                registry.register(variety.getHarvestItem().getId(), new BlockBehavior() { }, BlockType.EditPolicy.PROTECT);
            }
        }
    }

    public static SeasonCycle seasons() {
        return mytemsPlugin().getFarming().seasonSync.getCycle();
    }

    public static SeasonCycle.Window setSeason(final SeasonWindow window, final Instant now) {
        return mytemsPlugin().getFarming().seasonSync.set(window, now);
    }

    PlantSegments.Column getColumn(final PlantVariety variety) {
        return columns.get(variety);
    }

    CropBlock getCrop(final PlantVariety variety) {
        return crops.get(variety);
    }

    static FruitTreeProfile fruitTreeProfile(final PlantVariety variety) {
        return switch (variety) {
        case GRANNY_SMITH_APPLE, HONEYCRISP_APPLE, RED_DELICIOUS_APPLE -> FruitTreeProfile.OAK;
        case BLACK_CHERRY, MORELLO_CHERRY, QUEEN_ANNE_CHERRY -> FruitTreeProfile.CHERRY;
        case KIWI, GOLD_KIWI -> FruitTreeProfile.ARBOR;
        case SIMCA_PLUM -> FruitTreeProfile.PLUM;
        case EUREKA_LEMON, NAVEL_ORANGE -> FruitTreeProfile.CITRUS;
        case HASS_AVOCADO -> FruitTreeProfile.AVOCADO;
        case PICUAL_OLIVE -> FruitTreeProfile.OLIVE;
        case DWARF_COCONUT -> FruitTreeProfile.DWARF_PALM;
        case GIANT_COCONUT -> FruitTreeProfile.GIANT_PALM;
        case BLUESHELL_BANANA, CAVENDISH_BANANA, PLANTAIN -> FruitTreeProfile.BANANA;
        case CRIOLLO_COCOA, FORASTERO_COCOA -> FruitTreeProfile.COCOA;
        default -> null;
        };
    }

    FruitTree getFruitTree(final PlantVariety variety) {
        return fruitTrees.get(variety);
    }
}
