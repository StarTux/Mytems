package com.cavetale.mytems.farming;

import com.cavetale.core.event.block.PlayerBlockAbilityQuery;
import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import java.time.Instant;
import java.util.Objects;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.core.util.CamelCase.toCamelCase;
import static com.cavetale.mytems.MytemsPlugin.mytemsPlugin;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.util.Items.tooltip;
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
        final PlantLore lore = new PlantLore(displayName);
        variety.getRules().addLore(lore);
        variety.getFruiting().addLore(lore);
        tooltip(prototype, lore.lines());
        key.markItemStack(prototype);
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
        final PlantBehavior plant = mytemsPlugin().getFarming().getPlant(variety);
        if (clicked == null || event.getBlockFace() != plant.plantingFace()) return;
        if (blockRegistry().getPlacements().isMarked(clicked) || !PlayerBlockAbilityQuery.Action.BUILD.query(player, clicked)) return;
        final String error = plant.plant(player, clicked, Instant.now());
        if (error != null) {
            denyPlanting(player, error);
            return;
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
