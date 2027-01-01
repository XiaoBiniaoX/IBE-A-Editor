package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.SuspiciousStewEffectEntryModel;
import com.github.franckyi.ibeeditor.common.EffectNbt;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.SuspiciousStewItem;

public class ItemSuspiciousStewEffectsCategoryModel extends ItemEditorCategoryModel {
    private ListTag effectList;

    public ItemSuspiciousStewEffectsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.SUSPICIOUS_STEW_EFFECTS, editor);
    }

    @Override
    protected void setupEntries() {
        getTag().getList(SuspiciousStewItem.EFFECTS_TAG, Tag.TAG_COMPOUND).stream()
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
                EffectNbt.effectId(MobEffects.MOVEMENT_SPEED),
                SuspiciousStewItem.DEFAULT_DURATION,
                this::addStewEffect);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private EntryModel createStewEffectEntry(CompoundTag tag) {
        String id = EffectNbt.readStewEffectId(tag);
        int duration = tag.contains(EffectNbt.STEW_DURATION, Tag.TAG_INT)
                ? tag.getInt(EffectNbt.STEW_DURATION) : SuspiciousStewItem.DEFAULT_DURATION;
        return new SuspiciousStewEffectEntryModel(this, id, duration, this::addStewEffect);
    }

    @Override
    public void apply() {
        effectList = new ListTag();
        super.apply();
        if (!effectList.isEmpty()) {
            getOrCreateTag().put(SuspiciousStewItem.EFFECTS_TAG, effectList);
        } else if (getOrCreateTag().contains(SuspiciousStewItem.EFFECTS_TAG)) {
            getOrCreateTag().remove(SuspiciousStewItem.EFFECTS_TAG);
        }
    }

    private void addStewEffect(String id, int duration) {
        CompoundTag tag = new CompoundTag();
        EffectNbt.writeStewEffect(tag, id, duration);
        effectList.add(tag);
    }
}
