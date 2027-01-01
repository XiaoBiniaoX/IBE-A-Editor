package com.github.franckyi.ibeeditor.compat.forge;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public final class FoodCompatImpl {
    private FoodCompatImpl() {
    }

    public static FoodProperties getFoodProperties(ItemStack stack, LivingEntity entity) {
        return stack.getItem().getFoodProperties(stack, entity);
    }
}
