package com.github.franckyi.ibeeditor.common;

import com.github.franckyi.ibeeditor.compat.FoodCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public final class FoodNbt {
    public static final String TAG = "IBEFood";
    public static final String NUTRITION = "nutrition";
    public static final String SATURATION = "saturation";
    public static final String EFFECTS = "effects";

    private FoodNbt() {
    }

    public static float getSaturation(FoodProperties properties) {
        return properties.getNutrition() * properties.getSaturationModifier() * 2.0F;
    }

    public static CompoundTag getFoodTag(ItemStack stack) {
        CompoundTag stackTag = stack.getTag();
        return stackTag != null && stackTag.contains(TAG, Tag.TAG_COMPOUND) ? stackTag.getCompound(TAG) : null;
    }

    public static boolean isValidProbabilityInput(String value) {
        try {
            float probability = Float.parseFloat(value);
            return Float.isFinite(probability) && probability >= 0.0F && probability <= 1.0F;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static FoodProperties createFoodProperties(ItemStack stack, LivingEntity entity) {
        CompoundTag data = getFoodTag(stack);
        if (data == null) {
            return null;
        }
        FoodProperties base = FoodCompat.getFoodProperties(stack, entity);
        if (base == null) {
            return null;
        }
        int nutrition = Math.max(0, data.contains(NUTRITION, Tag.TAG_INT) ? data.getInt(NUTRITION) : base.getNutrition());
        float saturation = Math.max(0.0F, data.contains(SATURATION, Tag.TAG_FLOAT) ? data.getFloat(SATURATION) : getSaturation(base));
        float saturationModifier = nutrition > 0 ? saturation / (nutrition * 2.0F) : 0.0F;
        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationMod(saturationModifier);
        if (base.isMeat()) {
            builder.meat();
        }
        if (base.canAlwaysEat()) {
            builder.alwaysEat();
        }
        if (base.isFastFood()) {
            builder.fast();
        }
        if (data.contains(EFFECTS, Tag.TAG_LIST)) {
            ListTag effects = data.getList(EFFECTS, Tag.TAG_COMPOUND);
            for (int i = 0; i < effects.size(); i++) {
                CompoundTag effectTag = effects.getCompound(i);
                MobEffectInstance effect = EffectNbt.readEffectInstance(effectTag);
                if (effect != null) {
                    float probability = effectTag.contains(EffectNbt.PROBABILITY, Tag.TAG_FLOAT)
                            ? effectTag.getFloat(EffectNbt.PROBABILITY) : 1.0F;
                    builder.effect(effect, Mth.clamp(probability, 0.0F, 1.0F));
                }
            }
        } else {
            base.getEffects().forEach(pair -> builder.effect(pair.getFirst(), pair.getSecond()));
        }
        return builder.build();
    }
}
