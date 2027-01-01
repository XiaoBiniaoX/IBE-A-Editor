package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.FloatEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.FoodEffectEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.item.ItemFood;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTBase;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.item.ItemStack;

public class ItemFoodCategoryModel extends ItemEditorCategoryModel {
    private NBTTagCompound originalFood, foodTag;
    private NBTTagList newEffects;

    public ItemFoodCategoryModel(ItemEditorModel editor) {
        super(ModTexts.FOOD, editor);
    }

    @Override
    protected void setupEntries() {
        ItemStack stack = getParent().getContext().getItemStack();
        ItemFood food = (ItemFood) stack.getItem();
        originalFood = getSubTag("IBEFood");
        int nutrition = originalFood.hasKey("nutrition") ? originalFood.getInteger("nutrition") : food.getHealAmount(stack);
        float saturation = originalFood.hasKey("saturation") ? originalFood.getFloat("saturation") : 2 * food.getHealAmount(stack) * food.getSaturationModifier(stack);
        getEntries().add(new IntegerEntryModel(this, ModTexts.NUTRITION, nutrition, value -> {
            if (value != nutrition) foodTag.setInteger("nutrition", value);
        }, value -> value >= 0));
        getEntries().add(new FloatEntryModel(this, ModTexts.SATURATION, saturation, value -> {
            if (value != saturation) foodTag.setFloat("saturation", value);
        }, value -> value >= 0 && Float.isFinite(value)));
        for (NBTBase entry : originalFood.getTagList("effects", 10)) {
            NBTTagCompound effect = (NBTTagCompound) entry;
            getEntries().add(new FoodEffectEntryModel(this, effect.getString("id"), effect.getInteger("amplifier"), effect.getInteger("duration"),
                    effect.getBoolean("ambient"), effect.getBoolean("show_particles"), effect.getBoolean("show_icon"),
                    effect.hasKey("probability") ? effect.getFloat("probability") : 1F,
                    (id, amp, ticks, ambient, particles, icon, chance) -> addFoodEffect(effect.copy(), id, amp, ticks, ambient, particles, icon, chance)));
        }
    }

    @Override
    public int getEntryListStart() {
        return 2;
    }

    @Override
    public EntryModel createNewListEntry() {
        return new FoodEffectEntryModel(this, "minecraft:speed",
                0, 200, false, true, true, 1.0F,
                (id, amp, ticks, ambient, particles, icon, chance) -> addFoodEffect(new NBTTagCompound(), id, amp, ticks, ambient, particles, icon, chance));
    }

    @Override
    protected Component getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }


    @Override
    public void apply() {
        foodTag = originalFood.copy();
        newEffects = new NBTTagList();
        super.apply();
        if (!newEffects.equals(originalFood.getTagList("effects", 10))) foodTag.setTag("effects", newEffects);
        if (!foodTag.isEmpty() || getTag().hasKey("IBEFood")) getOrCreateTag().setTag("IBEFood", foodTag);
    }

    private void addFoodEffect(NBTTagCompound effectTag, String id, int amplifier, int duration, boolean ambient, boolean showParticles,
                               boolean showIcon, float probability) {
        boolean added = effectTag.isEmpty();
        if (!id.equals(effectTag.getString("id"))) effectTag.setString("id", id);
        if (added || amplifier != effectTag.getInteger("amplifier")) effectTag.setInteger("amplifier", amplifier);
        if (added || duration != effectTag.getInteger("duration")) effectTag.setInteger("duration", duration);
        if (added || ambient != effectTag.getBoolean("ambient")) effectTag.setBoolean("ambient", ambient);
        if (added || showParticles != effectTag.getBoolean("show_particles")) effectTag.setBoolean("show_particles", showParticles);
        if (added || showIcon != effectTag.getBoolean("show_icon")) effectTag.setBoolean("show_icon", showIcon);
        if (added || probability != (effectTag.hasKey("probability") ? effectTag.getFloat("probability") : 1F)) effectTag.setFloat("probability", probability);
        newEffects.appendTag(effectTag);
    }
}
