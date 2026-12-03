package com.cavetale.mytems.item.acula;

import com.cavetale.mytems.Mytems;
import com.cavetale.mytems.util.Attr;
import io.papermc.paper.datacomponent.DataComponentTypes;
import lombok.Getter;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import static io.papermc.paper.datacomponent.item.ItemAttributeModifiers.itemAttributes;

@Getter
public final class BatMask extends AculaItem {
    private final String rawDisplayName = "Bat Mask";
    private final String description = ""
        + "It is unknown who made this mask or for what purpose it was worn,"
        + " but a team of specialists on the occult and vampirism has determined that it resembles a bat.";

    public BatMask(final Mytems key) {
        super(key);
    }

    @Override
    protected ItemStack getRawItemStack() {
        final ItemStack item = createArmorItem();
        item.setData(
            DataComponentTypes.ATTRIBUTE_MODIFIERS,
            itemAttributes()
            .addModifier(Attribute.ARMOR, Attr.of("bat_mask_armor", 3.0, Operation.ADD_NUMBER, EquipmentSlotGroup.HEAD))
            .addModifier(Attribute.ARMOR_TOUGHNESS, Attr.of("bat_mask_armor_toughness", 3.0, Operation.ADD_NUMBER, EquipmentSlotGroup.HEAD))
        );
        return item;
    }
}
