package com.github.franckyi.ibeeditor.compat;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public final class FoodCompat {
    private FoodCompat() {
    }

    @ExpectPlatform
    public static FoodProperties getFoodProperties(ItemStack stack, LivingEntity entity) {
        throw new AssertionError();
    }
}
