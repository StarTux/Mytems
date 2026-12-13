package com.cavetale.mytems.farming;

import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.block.PlacedBlock;
import java.time.Instant;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.core.font.Unicode.tiny;
import static com.cavetale.mytems.block.BlockRegistry.blockRegistry;
import static com.cavetale.mytems.util.Items.tooltip;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.textOfChildren;
import static net.kyori.adventure.text.format.NamedTextColor.GRAY;
import static net.kyori.adventure.text.format.NamedTextColor.GREEN;

@Getter
@RequiredArgsConstructor
public final class GreenThumb implements Mytem {
    private final Mytems key;
    private final Component displayName = text("Green Thumb", GREEN);
    private ItemStack prototype;

    @Override
    public void enable() {
        prototype = new ItemStack(key.material);
        tooltip(
            prototype,
            displayName,
            textOfChildren(
                Mytems.MOUSE_RIGHT,
                text(tiny(" inspect plant"), GRAY)
            )
        );
        key.markItemStack(prototype);
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }

    @Override
    public void onPlayerRightClick(final PlayerInteractEvent event, final Player player, final ItemStack item) {
        final Block block = event.getClickedBlock();
        final PlacedBlock part = block == null ? null : blockRegistry().getPlacements().findAt(block);
        showInspection(player, part, event);
    }

    public static void showInspection(final Player player, final PlacedBlock part, final Cancellable event) {
        final List<String> lines = part == null ? List.of() : inspect(part, Instant.now(), false);
        if (lines.isEmpty()) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, SoundCategory.MASTER, 0.6f, 0.7f);
            return;
        }
        event.setCancelled(true);
        player.playSound(player.getLocation(), Sound.ITEM_BONE_MEAL_USE, SoundCategory.MASTER, 0.7f, 1.2f);
        for (final String line : lines) {
            player.sendMessage(text(line, GREEN));
        }
    }

    public static List<String> inspect(final PlacedBlock part, final Instant now, final boolean detailed) {
        if (!(part.type().behavior() instanceof PlantBehavior plant)) return List.of();
        final List<String> lines = plant.inspect(part, now, detailed);
        if (lines.isEmpty()) return lines;
        final Block root = part.root();
        if (root != null && GrowthLock.isLocked(root)) {
            return List.of(lines.getFirst(), "Growth locked · Breaking this plant drops nothing.");
        }
        return lines;
    }
}
