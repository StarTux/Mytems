package com.cavetale.mytems.item.linkportal;

import com.cavetale.mytems.MytemTag;
import com.cavetale.mytems.Mytems;
import org.bukkit.inventory.ItemStack;

/** Save the color, unless it is the default. */
public final class LinkPortalTag extends MytemTag {
    private LinkPortalColor color;

    @Override
    public boolean isEmpty() {
        return super.isEmpty() && color == null;
    }

    @Override
    public void load(final Mytems mytems, final ItemStack itemStack) {
        super.load(mytems, itemStack);
        final LinkPortalColor value = LinkPortalItem.getColor(itemStack);
        color = value != LinkPortalColor.DEFAULT ? value : null;
    }

    @Override
    public void store(final Mytems mytems, final ItemStack itemStack) {
        super.store(mytems, itemStack);
        if (color != null) LinkPortalItem.setColor(itemStack, color);
    }

    @Override
    public boolean isSimilar(final MytemTag other) {
        return super.isSimilar(other)
            && other instanceof LinkPortalTag that
            && this.color == that.color;
    }
}
