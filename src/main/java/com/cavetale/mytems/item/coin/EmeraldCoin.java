package com.cavetale.mytems.item.coin;

import com.cavetale.mytems.Mytem;
import com.cavetale.mytems.Mytems;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.inventory.ItemStack;
import static com.cavetale.mytems.util.Items.tooltip;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.format.NamedTextColor.*;

/**
 * Currency of the farming economy. Unlike the other coins it is not
 * deposited as money. Farming trades it for seeds and crops.
 */
@Getter
@RequiredArgsConstructor
public final class EmeraldCoin implements Mytem {
    public static final TextColor COLOR = TextColor.color(0x17C85A);
    private final Mytems key;
    private ItemStack prototype;
    private Component displayName;

    @Override
    public void enable() {
        displayName = text("Emerald Coin", COLOR);
        prototype = new ItemStack(key.material);
        tooltip(prototype, List.of(displayName, text("Farming currency", GRAY)));
        key.markItemStack(prototype);
    }

    @Override
    public ItemStack createItemStack() {
        return prototype.clone();
    }

    @Override
    public int getMaxStackSize() {
        return 99;
    }
}
