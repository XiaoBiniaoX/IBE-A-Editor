package com.github.franckyi.ibeeditor.client.util.item;

import net.minecraft.core.component.DataComponents;


import net.minecraft.network.chat.MutableComponent;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ItemTooltipNbt {
    private ItemTooltipNbt() {
    }

    public static ItemStack createPreviewStack(ItemStack source, MutableComponent name, List<MutableComponent> lore) {
        ItemStack preview = source.copy();
        if (preview.isEmpty()) return preview;
        if (name == null || name.getString().isEmpty()) preview.remove(DataComponents.CUSTOM_NAME);
        else preview.set(DataComponents.CUSTOM_NAME, name.copy());
        preview.set(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(new java.util.ArrayList<>(lore)));
        return preview;
    }
}
