package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.FloatEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.FoodEffectEntryModel;
import com.github.franckyi.ibeeditor.compat.FoodCompat;
import com.github.franckyi.ibeeditor.common.EffectNbt;
import com.github.franckyi.ibeeditor.common.FoodNbt;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;

import java.util.ArrayList;
import java.util.List;

public class ItemFoodCategoryModel extends ItemEditorCategoryModel {
    private int newNutrition;
    private float newSaturation;
    private List<FoodProperties.PossibleEffect> newEffects;
    private FoodProperties baseFood;

    public ItemFoodCategoryModel(ItemEditorModel editor) {
        super(ModTexts.FOOD, editor);
    }

    @Override
    protected void setupEntries() {
        ItemStack stack = getParent().getContext().getItemStack();
        baseFood = FoodNbt.createFoodProperties(stack, null);
        if (baseFood == null) {
            baseFood = stack.get(DataComponents.FOOD);
        }
        if (baseFood == null) {
            baseFood = FoodCompat.getFoodProperties(stack, null);
        }
        if (baseFood == null) {
            return;
        }
        getEntries().add(new IntegerEntryModel(this, ModTexts.NUTRITION, baseFood.nutrition(),
                value -> newNutrition = value, value -> value >= 0));
        getEntries().add(new FloatEntryModel(this, ModTexts.SATURATION, FoodNbt.getSaturation(baseFood),
                value -> newSaturation = value, value -> value >= 0.0F && Float.isFinite(value)));
        baseFood.effects().stream()
                .map(pair -> createFoodEffectEntry(pair.effect(), pair.probability()))
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 2;
    }

    @Override
    public EntryModel createNewListEntry() {
        return new FoodEffectEntryModel(this, EffectNbt.effectId(MobEffects.MOVEMENT_SPEED),
                0, 200, false, true, true, 1.0F, this::addFoodEffect);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private FoodEffectEntryModel createFoodEffectEntry(MobEffectInstance effect, float probability) {
        return new FoodEffectEntryModel(this, EffectNbt.effectId(effect.getEffect()),
                effect.getAmplifier(), effect.getDuration(), effect.isAmbient(), effect.isVisible(), effect.showIcon(),
                probability, this::addFoodEffect);
    }

    @Override
    public void apply() {
        newNutrition = 0;
        newSaturation = 0.0F;
        newEffects = new ArrayList<>();
        super.apply();
        CompoundTag customData = getCustomData();
        customData.remove(FoodNbt.TAG);
        setCustomData(customData);
        int nutrition = Math.max(0, newNutrition);
        float saturationModifier = nutrition == 0 ? 0.0F : Math.max(0.0F, newSaturation) / (nutrition * 2.0F);
        getStack().set(DataComponents.FOOD, new FoodProperties(nutrition, saturationModifier,
                baseFood.canAlwaysEat(), baseFood.eatSeconds(), baseFood.usingConvertsTo(), newEffects));
    }

    private void addFoodEffect(String id, int amplifier, int duration, boolean ambient, boolean showParticles,
                               boolean showIcon, float probability) {
        var effect = EffectNbt.resolve(id);
        if (effect != null) {
            MobEffectInstance instance = new MobEffectInstance(effect, duration, amplifier, ambient, showParticles, showIcon);
            newEffects.add(new FoodProperties.PossibleEffect(() -> instance, Math.max(0.0F, Math.min(1.0F, probability))));
        }
    }
}
