package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import net.minecraft.core.component.DataComponents;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.FloatEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.FoodEffectEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public class ItemFoodCategoryModel extends ItemEditorCategoryModel {
    private int newNutrition;
    private float newSaturation;
    private ListTag newEffects;
    private CompoundTag consumable;
    private CompoundTag lastGroup;
    private int nextAction;
    private final java.util.Map<CompoundTag, Integer> groupPositions = new java.util.IdentityHashMap<>();

    public ItemFoodCategoryModel(ItemEditorModel editor) {
        super(ModTexts.FOOD, editor);
    }

    @Override
    protected void setupEntries() {
        ItemStack stack = getParent().getContext().getItemStack();
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null) {
            return;
        }
        getEntries().add(new IntegerEntryModel(this, ModTexts.NUTRITION, food.nutrition(),
                value -> newNutrition = value, value -> value >= 0));
        getEntries().add(new FloatEntryModel(this, ModTexts.SATURATION, food.saturation(),
                value -> newSaturation = value, value -> value >= 0.0F && Float.isFinite(value)));
        consumable = effective(DataComponents.CONSUMABLE) instanceof CompoundTag c ? c : new CompoundTag();
        var actions = consumable.getListOrEmpty("on_consume_effects");
        for (int i = 0; i < actions.size(); i++) {
            Tag entry = actions.get(i);
            if (entry instanceof CompoundTag group && group.getStringOr("type", "").equals("minecraft:apply_effects")) {
                groupPositions.put(group, i);
                for (Tag effect : group.getListOrEmpty("effects")) {
                    var tag = (CompoundTag) effect;
                    float chance = group.getFloatOr("probability", 1);
                    getEntries().add(createEffect(tag, chance, group));
                }
            }
        }
    }

    @Override
    public int getEntryListStart() {
        return 2;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createEffect(new CompoundTag(), 1, null);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private FoodEffectEntryModel createEffect(CompoundTag tag, float probability, CompoundTag source) {
        boolean particles = tag.getBooleanOr("show_particles", true);
        return new FoodEffectEntryModel(this, tag.getStringOr("id", "minecraft:speed"), tag.getIntOr("amplifier", 0),
                tag.getIntOr("duration", tag.isEmpty() ? 200 : 0), tag.getBooleanOr("ambient", false), particles,
                tag.getBooleanOr("show_icon", particles), probability, (id, amp, time, ambient, visible, icon, chance) ->
                addEffect(source, EditorData.effect(tag, id, amp, time, ambient, visible, icon), chance));
    }

    // Effects in one apply_effects action share a single probability roll.
    private void addEffect(CompoundTag source, CompoundTag effect, float chance) {
        var actions = consumable.getListOrEmpty("on_consume_effects");
        copyOtherActions(source == null ? actions.size() : groupPositions.get(source));
        if (source != null && source == lastGroup && newEffects.getCompoundOrEmpty(newEffects.size() - 1).getFloatOr("probability", 1) == chance) {
            newEffects.getCompoundOrEmpty(newEffects.size() - 1).getListOrEmpty("effects").add(effect);
            return;
        }
        CompoundTag group = new CompoundTag();
        group.putString("type", "minecraft:apply_effects");
        if (chance != 1) group.putFloat("probability", chance);
        ListTag effects = new ListTag();
        effects.add(effect);
        group.put("effects", effects);
        newEffects.add(group);
        lastGroup = source;
    }

    private void copyOtherActions(int end) {
        var actions = consumable.getListOrEmpty("on_consume_effects");
        while (nextAction < end) {
            var action = actions.getCompoundOrEmpty(nextAction++);
            if (!groupPositions.containsKey(action) || action.getListOrEmpty("effects").isEmpty()) {
                newEffects.add(action);
                lastGroup = null;
            }
        }
    }

    @Override
    public void apply() {
        newEffects = new ListTag();
        nextAction = 0;
        lastGroup = null;
        super.apply();
        var food = stack().get(DataComponents.FOOD);
        if (newNutrition != food.nutrition() || newSaturation != food.saturation()) {
            write(DataComponents.FOOD, EditorData.encode(FoodProperties.DIRECT_CODEC, new FoodProperties(newNutrition, newSaturation, food.canAlwaysEat())));
        }
        var original = consumable.getListOrEmpty("on_consume_effects");
        copyOtherActions(original.size());
        if (original.equals(newEffects)) return;
        var updated = consumable.copy();
        if (newEffects.isEmpty()) updated.remove("on_consume_effects");
        else updated.put("on_consume_effects", newEffects);
        write(DataComponents.CONSUMABLE, updated);
    }
}
