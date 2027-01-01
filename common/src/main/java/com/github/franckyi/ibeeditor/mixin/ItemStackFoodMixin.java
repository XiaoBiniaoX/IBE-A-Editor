package com.github.franckyi.ibeeditor.mixin;

import com.github.franckyi.ibeeditor.compat.FoodCompat;
import com.github.franckyi.ibeeditor.common.FoodNbt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public abstract class ItemStackFoodMixin {
    public FoodProperties getFoodProperties(LivingEntity entity) {
        ItemStack stack = (ItemStack) (Object) this;
        FoodProperties custom = FoodNbt.createFoodProperties(stack, entity);
        return custom != null ? custom : FoodCompat.getFoodProperties(stack, entity);
    }
}
