package com.cavetale.mytems.farming;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.core.util.CamelCase.toCamelCase;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.util.Items.tooltip;
import static com.cavetale.mytems.util.Text.wrapLore;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.*;

@RequiredArgsConstructor @Getter
public final class FarmingSeeds implements Mytem {
    private final Mytems key;
    private final FarmingPlantType farmingPlantType;
    private ItemStack prototype;
    private Component displayName;

    public FarmingSeeds(final Mytems key) {
        this.key = key;
        this.farmingPlantType = FarmingPlantType.ofSeedItem(key);
    }

    @Override
    public void enable() {
        displayName = text(toCamelCase(" ", key), GREEN);
        prototype = new ItemStack(key.material);
        prototype.editMeta(meta -> {
                final List<Component> tooltip = new ArrayList<>();
                tooltip.add(displayName);
                final List<String> seasonNames = new ArrayList<>();
                for (Season season : Season.values()) {
                    if (farmingPlantType.getSeasons().contains(season)) {
                        seasonNames.add(season.getDisplayName().toLowerCase());
                    }
                }
                final List<String> climateNames = new ArrayList<>();
                for (Climate climate : Climate.values()) {
                    if (farmingPlantType.getClimates().contains(climate)) {
                        climateNames.add(climate.getDisplayName().toLowerCase());
                    }
                }
                final String firstSection = "This "
                    + farmingPlantType.getPlantLocation().getDisplayName().toLowerCase()
                    + " plant grows in the " + String.join(" and ", seasonNames)
                    + " in " + String.join(" or ", climateNames) + " climates.";
                tooltip.addAll(wrapLore(firstSection, c -> c.color(GRAY)));
                if (farmingPlantType.getPlantLocation().isOnFarmland()) {
                    addFarmlandLore(tooltip);
                }
                tooltip(meta, tooltip);
                key.markItemMeta(meta);
            });
        farmingPlantType.enable();
    }

    private void addFarmlandLore(final List<Component> tooltip) {
        final long hours = farmingPlantType.getWateringNeed().getDrinkInterval().toHours();
        final int min = farmingPlantType.getMinYield();
        final int max = farmingPlantType.getMaxYield();
        final String yield = min == max ? Integer.toString(min) : min + "-" + max;
        final String light = switch (farmingPlantType.getLightRequirement()) {
        case FULL_SUN -> "full sun";
        case PARTIAL_SHADE -> "partial shade";
        case SHADE, NONE -> "shade";
        };
        tooltip.add(empty());
        tooltip.addAll(wrapLore("Plant on farmland in " + light + ". Water every "
                                + (hours == 1 ? "hour" : hours + " hours")
                                + " for a yield of " + yield + " after "
                                + farmingPlantType.getGrowthTime() + " hours of growth.", c -> c.color(GRAY)));
        final String harvest = farmingPlantType.doesRegrow()
            ? "Right-click the farmland with an empty hand to harvest and let it regrow."
            : "Left-click the farmland to harvest.";
        tooltip.add(empty());
        tooltip.addAll(wrapLore(harvest, c -> c.color(GRAY)));
        if (farmingPlantType.isPerennial()) {
            tooltip.addAll(wrapLore("This plant keeps its growth in the off-season.", c -> c.color(GRAY)));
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
        final Block farmland = event.getClickedBlock();
        if (farmland == null || !(farmingPlantType.getPlantBlock() instanceof FarmlandPlantBlock plant)) return;
        if (farmland.getType() != Material.FARMLAND || event.getBlockFace() != BlockFace.UP) return;
        if (blockRegistry().getPlacements().isMarked(farmland)) return;
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, farmland)) return;
        final Season season = Season.getCurrentSeason(Instant.now());
        if (!farmingPlantType.getSeasons().contains(season)) {
            player.sendMessage(textOfChildren(
                                   text("Cannot plant ", RED),
                                   key,
                                   text(farmingPlantType.getDisplayName(), GOLD),
                                   text(" during ", RED),
                                   text(season.getDisplayName(), GOLD)));
            player.playSound(player, Sound.BLOCK_VAULT_CLOSE_SHUTTER, SoundCategory.MASTER, 1f, 0.5f);
            return;
        }
        final Climate climate = Climate.of(farmland.getBiome());
        if (!farmingPlantType.getClimates().contains(climate)) {
            player.sendMessage(textOfChildren(
                                   text("Cannot plant ", RED),
                                   key,
                                   text(farmingPlantType.getDisplayName(), GOLD),
                                   text(" in a ", RED),
                                   text(climate.getDisplayName(), GOLD),
                                   text(" climate", RED)));
            player.playSound(player, Sound.BLOCK_VAULT_CLOSE_SHUTTER, SoundCategory.MASTER, 1f, 0.5f);
            return;
        }
        if (!plant.plant(farmland)) return;
        event.setUseInteractedBlock(Event.Result.DENY);
        if (player.getGameMode() != GameMode.CREATIVE) item.subtract(1);
        farmland.getWorld().playSound(farmland.getLocation().add(0.5, 1.5, 0.5), Sound.ITEM_CROP_PLANT, SoundCategory.MASTER, 1f, 1f);
    }
}
