package com.github.franckyi.ibeeditor.client.util.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class ItemTooltipNbt {
    private ItemTooltipNbt() {
    }

    public static ItemStack createPreviewStack(ItemStack source, Component name, List<? extends Component> lore) {
        ItemStack preview = source.copy();
        if (name == null || name.getString().isEmpty()) {
            preview.remove(DataComponents.CUSTOM_NAME);
        } else {
            preview.set(DataComponents.CUSTOM_NAME, name.copy());
        }
        if (lore == null || lore.isEmpty()) {
            preview.remove(DataComponents.LORE);
        } else {
            preview.set(DataComponents.LORE, new ItemLore(lore.stream().map(value -> (Component) value.copy()).toList()));
        }
        return preview;
    }
}
