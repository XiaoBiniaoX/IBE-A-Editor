package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.guapi.api.Color;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class ColoredItemHelper {
    private ColoredItemHelper() {
    }

    public static ItemStack createColoredPotionItem(Identifier potionId, int color) {
        ItemStack stack = new ItemStack(net.minecraft.world.item.Items.POTION);
        var potion = potionId == null ? java.util.Optional.<net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion>>empty()
                : net.minecraft.core.registries.BuiltInRegistries.POTION.get(potionId).<net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion>>map(h -> h);
        stack.set(DataComponents.POTION_CONTENTS, new net.minecraft.world.item.alchemy.PotionContents(potion,
                color == Color.NONE ? java.util.Optional.empty() : java.util.Optional.of(color & 0xffffff), java.util.List.of(), java.util.Optional.empty()));
        return stack;
    }

    public static ItemStack createColoredArmorItem(ItemStack armorItem, int color) {
        ItemStack stack = armorItem.copy();
        if (color == Color.NONE) stack.remove(DataComponents.DYED_COLOR);
        else stack.set(DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(color & 0xffffff));
        return stack;
    }
}
