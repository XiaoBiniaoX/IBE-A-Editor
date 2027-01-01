package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.SuspiciousStewEffectEntryModel;
import com.github.franckyi.ibeeditor.common.EffectNbt;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.item.component.SuspiciousStewEffects;

import java.util.List;

public class ItemSuspiciousStewEffectsCategoryModel extends ItemEditorCategoryModel {
    private List<SuspiciousStewEffects.Entry> effectList;

    public ItemSuspiciousStewEffectsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.SUSPICIOUS_STEW_EFFECTS, editor);
    }

    @Override
    protected void setupEntries() {
        getStack().getOrDefault(DataComponents.SUSPICIOUS_STEW_EFFECTS, SuspiciousStewEffects.EMPTY).effects().stream()
                .map(effect -> createStewEffectEntry(EffectNbt.effectId(effect.effect()), effect.duration()))
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    public EntryModel createNewListEntry() {
        return new SuspiciousStewEffectEntryModel(this,
                EffectNbt.effectId(MobEffects.MOVEMENT_SPEED),
                SuspiciousStewItem.DEFAULT_DURATION,
                this::addStewEffect);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private EntryModel createStewEffectEntry(String id, int duration) {
        return new SuspiciousStewEffectEntryModel(this, id, duration, this::addStewEffect);
    }

    @Override
    public void apply() {
        effectList = new java.util.ArrayList<>();
        super.apply();
        getStack().set(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(effectList));
    }

    private void addStewEffect(String id, int duration) {
        Holder<MobEffect> effect = EffectNbt.resolve(id);
        if (effect != null) {
            effectList.add(new SuspiciousStewEffects.Entry(effect, duration));
        }
    }
}
