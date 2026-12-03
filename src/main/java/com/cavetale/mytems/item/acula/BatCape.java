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
public final class BatCape extends AculaItem {
    private final String rawDisplayName = "Bat Cape";
    private final String description = "The wrinkles can be ironed out.";

    public BatCape(final Mytems key) {
        super(key);
    }

    @Override
    protected ItemStack getRawItemStack() {
        final ItemStack item = createArmorItem();
        item.setData(
            DataComponentTypes.ATTRIBUTE_MODIFIERS,
            itemAttributes()
            .addModifier(Attribute.ARMOR, Attr.of("bat_cape_armor", 8.0, Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST))
            .addModifier(Attribute.ARMOR_TOUGHNESS, Attr.of("bat_cape_armor_toughness", 3.0, Operation.ADD_NUMBER, EquipmentSlotGroup.CHEST))
        );
        return item;
    }
}
