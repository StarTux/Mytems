package com.cavetale.mytems.farming;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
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
        for (Climate climate : Climate.values()) {
            final String windows = rules.planting().describe(climate);
            if (!windows.isEmpty()) {
                lore.addAll(wrapLore(climate.getDisplayName() + " plots can be planted in " + windows + ".", c -> c.color(GRAY)));
            }
        }
        final String harvest = rules.doesRegrow()
            ? "Right-click the farmland with an empty hand to harvest and let it regrow."
            : "Left-click the farmland to harvest.";
        lore.add(empty());
        lore.addAll(wrapLore(harvest, c -> c.color(GRAY)));
        if (rules.perennial()) {
            lore.addAll(wrapLore("This plant keeps its growth in the off-season.", c -> c.color(GRAY)));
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
        final FarmlandPlantBlock plant = mytemsPlugin().getFarming().getFarmlandPlant(variety);
        if (farmland == null || plant == null) return;
        if (farmland.getType() != Material.FARMLAND || event.getBlockFace() != BlockFace.UP) return;
        if (blockRegistry().getPlacements().isMarked(farmland)) return;
        if (!PlayerBlockAbilityQuery.Action.BUILD.query(player, farmland)) return;
        final World.Environment environment = farmland.getWorld().getEnvironment();
        if (environment == World.Environment.NETHER || environment == World.Environment.THE_END) {
            denyPlanting(player, "This crop grows in the Overworld.");
            return;
        }
        final Climate climate = Climate.of(farmland);
        final SeasonSchedule planting = plant.getRules().planting();
        if (!planting.allows(climate, Instant.now())) {
            final String windows = planting.describe(climate);
            final String climateName = climate.getDisplayName().toLowerCase(Locale.ROOT);
            final String reason = windows.isEmpty()
                ? "This crop cannot grow in a " + climateName + " climate."
                : "This plot is " + climateName + ". You can plant here in " + windows + ".";
            denyPlanting(player, reason);
            return;
        }
        if (!plant.plant(farmland)) return;
        event.setUseInteractedBlock(Event.Result.DENY);
        if (player.getGameMode() != GameMode.CREATIVE) item.subtract(1);
        farmland.getWorld().playSound(farmland.getLocation().add(0.5, 1.5, 0.5), Sound.ITEM_CROP_PLANT, SoundCategory.MASTER, 1f, 1f);
    }

    private void denyPlanting(final Player player, final String reason) {
        player.sendMessage(textOfChildren(
                               key,
                               text(variety.getDisplayName() + "  ", GOLD),
                               text(reason, RED)));
        player.playSound(player, Sound.BLOCK_VAULT_CLOSE_SHUTTER, SoundCategory.MASTER, 1f, 0.5f);
    }
}
