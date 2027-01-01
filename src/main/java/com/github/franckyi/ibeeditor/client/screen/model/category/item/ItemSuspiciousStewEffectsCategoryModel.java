package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import net.minecraft.core.component.DataComponents;


import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.SuspiciousStewEffectEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.MutableComponent;

public class ItemSuspiciousStewEffectsCategoryModel extends ItemEditorCategoryModel {
    private ListTag effectList;

    public ItemSuspiciousStewEffectsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.SUSPICIOUS_STEW_EFFECTS, editor);
    }

    @Override
    protected void setupEntries() {
        if (effective(DataComponents.SUSPICIOUS_STEW_EFFECTS) instanceof ListTag effects) effects.stream()
                .map(CompoundTag.class::cast)
                .map(this::createStewEffectEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    public EntryModel createNewListEntry() {
        return new SuspiciousStewEffectEntryModel(this,
                "minecraft:speed",
                160,
                this::addStewEffect);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private EntryModel createStewEffectEntry(CompoundTag tag) {
        String id = tag.getStringOr("id", "");
        int duration = tag.getIntOr("duration", 160);
        return new SuspiciousStewEffectEntryModel(this, id, duration, this::addStewEffect);
    }

    @Override
    public void apply() {
        effectList = new ListTag();
        super.apply();
        var type = DataComponents.SUSPICIOUS_STEW_EFFECTS;
        if (!effectList.equals(effective(type)) && (stack().has(type) || !effectList.isEmpty())) write(type, effectList);
    }

    private void addStewEffect(String id, int duration) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        if (duration != 160) tag.putInt("duration", duration);
        effectList.add(tag);
    }
}
