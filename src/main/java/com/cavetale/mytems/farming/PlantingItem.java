package com.cavetale.mytems.farming;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.farming.season.SeasonCycle;
import com.cavetale.mytems.farming.season.SeasonSchedule;
import com.cavetale.mytems.farming.tree.BlueshellBanana;
import com.cavetale.mytems.farming.tree.FruitTreeProfile;
import com.cavetale.mytems.farming.tree.FruitTreeRules;
import com.cavetale.mytems.farming.tree.FruitTree;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.core.util.CamelCase.toCamelCase;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.util.Items.tooltip;
import static com.cavetale.mytems.util.Text.wrapLore;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.*;

@Getter
public final class PlantingItem implements Mytem {
    private final Mytems key;
    private final PlantVariety variety;
    private ItemStack prototype;
    private Component displayName;

    public PlantingItem(final Mytems key) {
        this.key = key;
        this.variety = Objects.requireNonNull(PlantVariety.ofPlantingItem(key), key.getId());
    }

    @Override
    public void enable() {
        displayName = text(toCamelCase(" ", key), GREEN);
        prototype = new ItemStack(key.material);
        prototype.editMeta(meta -> {
                final List<Component> lore = new ArrayList<>();
                lore.add(displayName);
                if (variety.getRules() instanceof FarmlandRules rules) {
                    addFarmlandLore(lore, rules);
                } else if (variety.getRules() instanceof GlowBerryRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant under a solid block. Keep the whole vine at light level "
                                         + rules.maxLight() + " or below. Longer vines fruit more often."
                                         + " Right-click a glowing berry to pick it and let the vine grow again."
                                         + " Left-click to prune.", c -> c.color(GRAY)));
                } else if (variety.getRules() instanceof SeaweedRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant underwater on sand, gravel or clay in " + rules.climateNames()
                                         + " climates. Needs daylight and source water. Grows one block every "
                                         + rules.hours() + " hours, up to " + rules.height() + " blocks."
                                         + " Left-click a segment to harvest it and everything above.", c -> c.color(GRAY)));
                } else if (variety.getRules() instanceof SpicyFigRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant on crimson or warped nylium in the Nether. Matures in " + rules.growthDays()
                                         + " hours. Right-click the nylium to pick one fig."
                                         + " Regrows in " + rules.regrowthDays() + " hours.", c -> c.color(GRAY)));
                } else if (variety.getRules() instanceof EndStoneRules rules) {
                    lore.add(empty());
                    final String action = rules.doesRegrow() ? "Right-click" : "Left-click";
                    final String regrowth = rules.doesRegrow() ? " Regrows in " + rules.regrowthDays() + " hours." : "";
                    lore.addAll(wrapLore("Plant on end stone in the End. " + action + " the end stone to harvest "
                                         + rules.yield().describe() + " after " + rules.growthDays() + " hours." + regrowth, c -> c.color(GRAY)));
                } else if (variety.getRules() instanceof PitayaRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant on sand or red sand in daylight with two blocks of space. No watering needed."
                                         + " Right-click the sand to harvest " + rules.yield().describe() + " after "
                                         + rules.growthDays() + " hours. Regrows in " + rules.regrowthDays() + " hours."
                                         + " Keeps its growth in the off-season.", c -> c.color(GRAY)));
                    addPlantingWindows(lore, rules.planting());
                } else if (variety.getRules() instanceof DragonbloomRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant on sand or red sand in a hot Overworld climate. Needs daylight and two blocks of space."
                                         + " Matures in " + rules.growthDays() + " hours. Right-click the sand"
                                         + " from midnight to 1 AM under a full moon to pick " + rules.yield().describe() + " flowers."
                                         + " Regrows in " + rules.regrowthDays() + " hours.", c -> c.color(GRAY)));
                } else if (variety.getRules() instanceof GlowrootRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant on rooted dirt with zero skylight and block light of at least "
                                         + rules.minBlockLight() + ". Glowroot shines brighter as it grows."
                                         + " Left-click the soil to harvest " + rules.yield().describe()
                                         + " after " + rules.growthDays() + " hours.", c -> c.color(GRAY)));
                } else if (variety.getRules() instanceof NetherWartRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant on soul sand in " + rules.habitat().description() + "."
                                         + " Keep a lava source touching the soul sand, even diagonally."
                                         + " Left-click the soil to harvest " + rules.yield().describe()
                                         + " after " + rules.growthDays() + " hours.", c -> c.color(GRAY)));
                } else if (variety.getRules() instanceof MushroomRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant on podzol, mycelium or moss. Keep sky and block light at "
                                         + rules.maxLight() + " or below. No watering needed.", c -> c.color(GRAY)));
                    addPlantingWindows(lore, rules.planting());
                    lore.addAll(wrapLore("Right-click the soil to harvest " + rules.yield().describe()
                                         + " after " + rules.growthDays() + " hours. Regrows in "
                                         + rules.regrowthDays() + " hours.", c -> c.color(GRAY)));
                } else if (variety.getRules() instanceof FruitTreeRules rules) {
                    lore.add(empty());
                    lore.addAll(wrapLore("Plant on farmland in daylight. Water every two hours until the trunk appears."
                                         + " Leave room for the crown above and roots below.",
                                         c -> c.color(GRAY)));
                    addPlantingWindows(lore, rules.tree().planting());
                    if (variety == PlantVariety.BLUESHELL_BANANA) {
                        lore.addAll(wrapLore("Kill hostile mobs within " + BlueshellBanana.RADIUS + " blocks of the root."
                                             + " Each kill gives one nearby mature tree a point. Stores up to " + BlueshellBanana.CAPACITY
                                             + " points and spends " + BlueshellBanana.COST + " per bunch.", c -> c.color(GRAY)));
                    }
                    final String harvest = rules.profile().fruitOnWood()
                        ? "Right-click or break a cocoa pod to harvest it."
                        : rules.profile().shape() == FruitTreeProfile.Shape.ARBOR
                        ? "Right-click a hanging vine with visible fruit to harvest it."
                        : "Right-click a leaf with visible fruit to harvest it.";
                    lore.addAll(wrapLore(harvest, c -> c.color(GRAY)));
                }
                tooltip(meta, lore);
                key.markItemMeta(meta);
            });
    }

    private void addFarmlandLore(final List<Component> lore, final FarmlandRules rules) {
        final long hours = rules.watering().getDrinkInterval().toHours();
        lore.add(empty());
        lore.addAll(wrapLore("Plant on farmland with daylight and water every " + (hours == 1 ? "hour" : hours + " hours")
                             + " for a yield of " + rules.yield().describe() + " after "
                             + rules.growthDays() + " hours of growth.", c -> c.color(GRAY)));
        if (variety == PlantVariety.CANDY_GRAPE) {
            lore.addAll(wrapLore("Right-click the farmland with sugar to feed the vine. Stores up to "
                                 + CandyGrape.CAPACITY + " sugar and uses " + CandyGrape.COST + " per harvest.", c -> c.color(GRAY)));
        } else if (variety == PlantVariety.TURBO_COFFEE) {
            lore.addAll(wrapLore("Lightning strikes within " + TurboCoffee.RADIUS + " blocks give the bush one charge each."
                                 + " Stores up to " + TurboCoffee.CAPACITY + " charges and uses one per harvest.", c -> c.color(GRAY)));
        } else if (variety == PlantVariety.SUNSET_TEA) {
            lore.addAll(wrapLore("Leave the bush exposed to rain. Every " + SunsetTea.PER_HARVEST.toMinutes()
                                 + " minutes of rain gives one charge. Stores up to " + SunsetTea.CAPACITY
                                 + " charges and uses one per harvest.", c -> c.color(GRAY)));
        }
        addPlantingWindows(lore, rules.planting());
        lore.add(empty());
        final CropLifetime lifetime = rules.lifetime();
        if (rules.doesRegrow()) {
            lore.addAll(wrapLore("Right-click the farmland to harvest. Regrowth takes " + rules.regrowthDays() + " hours.", c -> c.color(GRAY)));
            if (lifetime.maxRegrowths() != CropLifetime.UNLIMITED) {
                lore.addAll(wrapLore("Up to " + (1 + lifetime.maxRegrowths()) + " harvests per plant.", c -> c.color(GRAY)));
            }
            if (lifetime.regrowthClimates().size() < Climate.values().length) {
                final String climates = lifetime.regrowthClimates().stream().sorted()
                    .map(climate -> climate.getDisplayName().toLowerCase(Locale.ROOT))
                    .collect(Collectors.joining(" or "));
                lore.addAll(wrapLore("Regrows only in " + climates + " climates.", c -> c.color(GRAY)));
            }
        } else {
            lore.addAll(wrapLore("Left-click the farmland to harvest.", c -> c.color(GRAY)));
        }
        if (lifetime.limitedPerennial()) {
            final int count = lifetime.maxDormancies();
            lore.addAll(wrapLore("Survives " + count + (count == 1 ? " off-season." : " off-seasons."), c -> c.color(GRAY)));
        } else if (rules.perennial()) {
            lore.addAll(wrapLore("This plant keeps its growth in the off-season.", c -> c.color(GRAY)));
        }
    }

    private void addPlantingWindows(final List<Component> lore, final SeasonSchedule planting) {
        for (Climate climate : Climate.values()) {
            final String windows = planting.describe(climate);
            if (!windows.isEmpty()) {
                lore.addAll(wrapLore(climate.getDisplayName() + " plots can be planted in " + windows + ".", c -> c.color(GRAY)));
            }
        }
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }

    @Override
    public void onPlayerRightClick(final PlayerInteractEvent event, final Player player, final ItemStack item) {
        if (event.useItemInHand() == Event.Result.DENY || event.useInteractedBlock() == Event.Result.DENY) return;
        event.setUseItemInHand(Event.Result.DENY);
        final Block clicked = event.getClickedBlock();
        final BlockFace face = variety.getRules() instanceof GlowBerryRules ? BlockFace.DOWN : BlockFace.UP;
        if (clicked == null || event.getBlockFace() != face) return;
        final Farming farming = mytemsPlugin().getFarming();
        final CropBlock plant = farming.getCrop(variety);
        final FruitTree tree = farming.getFruitTree(variety);
        if (blockRegistry().getPlacements().isMarked(clicked)) return;
        final PlantSegments.Column column = farming.getColumn(variety);
        if (column == null && (plant != null ? !plant.getRules().accepts(clicked.getType()) : clicked.getType() != Material.FARMLAND)) return;
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, clicked)) return;
        final Block root = clicked;
        final Instant now = Instant.now();
        final World.Environment environment = root.getWorld().getEnvironment();
        if (column != null) {
            final String error = column.plant(player, root, now);
            if (error != null) {
                denyPlanting(player, error);
                return;
            }
            finishPlanting(event, player, item, clicked);
            return;
        }
        if (variety.getRules() instanceof EndStoneRules) {
            if (environment != World.Environment.THE_END) {
                denyPlanting(player, "This crop grows in the End.");
                return;
            }
        } else if (variety.getRules() instanceof DragonbloomRules) {
            if (environment != World.Environment.NORMAL || Climate.of(root) != Climate.HOT) {
                denyPlanting(player, "Midnight Dragonbloom needs a hot Overworld climate.");
                return;
            }
        } else if (variety.getRules() instanceof GlowrootRules) {
            if (environment != World.Environment.NORMAL) {
                denyPlanting(player, "Glowroot grows in the Overworld.");
                return;
            }
            if (root.getY() + 1 >= root.getWorld().getMaxHeight()
                || !PlayerBlockAbilityQuery.Action.BUILD.query(player, root.getRelative(BlockFace.UP))) return;
        } else if (variety.getRules() instanceof NetherWartRules wart) {
            if (!wart.habitat().allows(root)) {
                denyPlanting(player, "This crop grows in " + wart.habitat().description() + ".");
                return;
            }
        } else if (variety.getRules() instanceof SpicyFigRules) {
            if (environment != World.Environment.NETHER) {
                denyPlanting(player, "This crop grows in the Nether.");
                return;
            }
        } else {
            final SeasonSchedule planting;
            if (variety.getRules() instanceof SeasonalCropRules rules) {
                planting = rules.planting();
            } else if (tree != null && variety.getRules() instanceof FruitTreeRules rules) {
                planting = rules.tree().planting();
            } else {
                return;
            }
            if (environment == World.Environment.NETHER || environment == World.Environment.THE_END) {
                denyPlanting(player, "This crop grows in the Overworld.");
                return;
            }
            final Climate climate = Climate.of(root);
            final SeasonCycle.Window season = Farming.seasons().current(now);
            if (season == null) {
                denyPlanting(player, "Waiting for the authoritative farming season.");
                return;
            }
            if (!planting.allows(climate, season.season())) {
                final String windows = planting.describe(climate);
                final String climateName = climate.getDisplayName().toLowerCase(Locale.ROOT);
                final String reason = windows.isEmpty()
                    ? "This crop cannot grow in a " + climateName + " climate."
                    : "This plot is " + climateName + ". You can plant here in " + windows + ".";
                denyPlanting(player, reason);
                return;
            }
        }
        if (variety.getRules() instanceof PitayaRules || variety.getRules() instanceof DragonbloomRules) {
            if (root.getY() + 2 >= root.getWorld().getMaxHeight()
                || !PlayerBlockAbilityQuery.Action.BUILD.query(player, root.getRelative(0, 1, 0))
                || !PlayerBlockAbilityQuery.Action.BUILD.query(player, root.getRelative(0, 2, 0))) return;
        }
        if (plant != null) {
            if (!plant.plant(root)) return;
        } else {
            final String error = tree.plant(player, root, now);
            if (error != null) {
                denyPlanting(player, error);
                return;
            }
        }
        finishPlanting(event, player, item, clicked);
    }

    private void finishPlanting(final PlayerInteractEvent event, final Player player, final ItemStack item, final Block clicked) {
        event.setUseInteractedBlock(Event.Result.DENY);
        if (player.getGameMode() != GameMode.CREATIVE) item.subtract(1);
        clicked.getWorld().playSound(clicked.getLocation().add(0.5, 1.5, 0.5), Sound.ITEM_CROP_PLANT, SoundCategory.MASTER, 1f, 1f);
    }

    private void denyPlanting(final Player player, final String reason) {
        player.sendMessage(textOfChildren(
                               key,
                               text(variety.getDisplayName() + "  ", GOLD),
                               text(reason, RED)));
        player.playSound(player, Sound.BLOCK_VAULT_CLOSE_SHUTTER, SoundCategory.MASTER, 1f, 0.5f);
    }
}
