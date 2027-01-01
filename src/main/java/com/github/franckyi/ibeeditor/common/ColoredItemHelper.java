package com.github.franckyi.ibeeditor.common;

import com.github.franckyi.guapi.api.Color;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.List;
import java.util.Optional;

public final class ColoredItemHelper {
    private ColoredItemHelper() {
    }

    public static ItemStack createColoredPotionItem(ResourceLocation potionId, int color) {
        Optional<Holder<Potion>> potion = Optional.empty();
        if (potionId != null) {
            potion = BuiltInRegistries.POTION.getHolder(ResourceKey.create(Registries.POTION, potionId))
                    .map(holder -> (Holder<Potion>) holder);
        }
        ItemStack stack = new ItemStack(Items.POTION);
        stack.set(DataComponents.POTION_CONTENTS,
                new PotionContents(potion, color == Color.NONE ? Optional.empty() : Optional.of(color), List.of()));
        return stack;
    }

    public static ItemStack createColoredArmorItem(ItemStack armorItem, int color) {
        ItemStack stack = armorItem.copy();
        if (color == Color.NONE) {
            stack.remove(DataComponents.DYED_COLOR);
        } else {
            stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
        }
        return stack;
    }
}
