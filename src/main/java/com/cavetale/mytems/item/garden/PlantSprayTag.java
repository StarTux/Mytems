package com.cavetale.mytems.item.garden;

import com.cavetale.mytems.MytemTag;
import com.cavetale.mytems.Mytems;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.Objects;
import org.bukkit.inventory.ItemStack;

/**
 * Keeps the uses a spray has spent, so that refreshing the item does
 * not fill it up again. A full spray has an empty tag, like the water
 * of a watering can.
 */
public final class PlantSprayTag extends MytemTag {
    /** Uses spent, shown as item damage. */
    protected Integer uses;

    @Override
    public boolean isEmpty() {
        return super.isEmpty() && (uses == null || uses == 0);
    }

    @Override
    public void load(final Mytems mytems, final ItemStack itemStack) {
        super.load(mytems, itemStack);
        final Integer value = itemStack.getData(DataComponentTypes.DAMAGE);
        uses = value != null && value > 0 ? value : null;
    }

    @Override
    public void store(final Mytems mytems, final ItemStack itemStack) {
        super.store(mytems, itemStack);
        if (uses != null && uses > 0) itemStack.setData(DataComponentTypes.DAMAGE, Math.min(uses, PlantSpray.uses(mytems) - 1));
    }

    @Override
    public boolean isSimilar(final MytemTag other) {
        return super.isSimilar(other)
            && other instanceof PlantSprayTag that
            && Objects.equals(this.uses, that.uses);
    }
}
