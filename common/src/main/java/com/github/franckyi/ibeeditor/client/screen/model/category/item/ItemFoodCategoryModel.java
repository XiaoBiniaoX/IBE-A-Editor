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
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public class ItemFoodCategoryModel extends ItemEditorCategoryModel {
    private int newNutrition;
    private float newSaturation;
    private ListTag newEffects;

    public ItemFoodCategoryModel(ItemEditorModel editor) {
        super(ModTexts.FOOD, editor);
    }

    @Override
    protected void setupEntries() {
        ItemStack stack = getParent().getContext().getItemStack();
        FoodProperties food = FoodCompat.getFoodProperties(stack, null);
        if (food == null) {
            return;
        }
        getEntries().add(new IntegerEntryModel(this, ModTexts.NUTRITION, food.getNutrition(),
                value -> newNutrition = value, value -> value >= 0));
        getEntries().add(new FloatEntryModel(this, ModTexts.SATURATION, FoodNbt.getSaturation(food),
                value -> newSaturation = value, value -> value >= 0.0F && Float.isFinite(value)));
        food.getEffects().stream()
                .filter(pair -> pair.getFirst() != null)
                .map(pair -> createFoodEffectEntry(pair.getFirst(), pair.getSecond() == null ? 1.0F : pair.getSecond()))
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
        newEffects = new ListTag();
        super.apply();
        CompoundTag foodTag = new CompoundTag();
        foodTag.putInt(FoodNbt.NUTRITION, Math.max(0, newNutrition));
        foodTag.putFloat(FoodNbt.SATURATION, Math.max(0.0F, newSaturation));
        foodTag.put(FoodNbt.EFFECTS, newEffects);
        getOrCreateTag().put(FoodNbt.TAG, foodTag);
    }

    private void addFoodEffect(String id, int amplifier, int duration, boolean ambient, boolean showParticles,
                               boolean showIcon, float probability) {
        CompoundTag effectTag = new CompoundTag();
        EffectNbt.writeEffectInstance(effectTag, id, amplifier, duration, ambient, showParticles, showIcon,
                Math.max(0.0F, Math.min(1.0F, probability)));
        newEffects.add(effectTag);
    }
}
