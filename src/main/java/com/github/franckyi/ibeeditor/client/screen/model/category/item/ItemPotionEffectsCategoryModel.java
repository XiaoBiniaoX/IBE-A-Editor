package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import net.minecraft.core.component.DataComponents;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionSelectionEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.MutableComponent;

public class ItemPotionEffectsCategoryModel extends ItemEditorCategoryModel {
    private ListTag potionEffectList;
    private CompoundTag potion;

    public ItemPotionEffectsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.POTION_EFFECTS, editor);
    }

    @Override
    protected void setupEntries() {
        potion = effective(DataComponents.POTION_CONTENTS) instanceof CompoundTag c ? c : new CompoundTag();
        getEntries().add(new PotionSelectionEntryModel(this, ModTexts.DEFAULT_POTION,
                potion.getStringOr("potion", ""), potion.getIntOr("custom_color", Color.NONE),
                id -> { if (id.isBlank()) potion.remove("potion"); else potion.putString("potion", id); },
                color -> { if (color == Color.NONE) potion.remove("custom_color"); else potion.putInt("custom_color", color & 0xffffff); }));
        potion.getListOrEmpty("custom_effects").stream()
                .map(CompoundTag.class::cast)
                .map(this::createPotionEffectEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 1;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createPotionEffectEntry(null);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private EntryModel createPotionEffectEntry(CompoundTag tag) {
        CompoundTag base = tag == null ? new CompoundTag() : tag;
        boolean particles = base.getBooleanOr("show_particles", true);
        return new PotionEffectEntryModel(this, base.getStringOr("id", "minecraft:speed"), base.getIntOr("amplifier", 0),
                base.getIntOr("duration", tag == null ? 1 : 0), base.getBooleanOr("ambient", false), particles,
                base.getBooleanOr("show_icon", particles), (id, amp, duration, ambient, visible, icon) ->
                potionEffectList.add(EditorData.effect(base, id, amp, duration, ambient, visible, icon)));
    }

    @Override
    public void apply() {
        potionEffectList = new ListTag();
        super.apply();
        if (potionEffectList.isEmpty()) potion.remove("custom_effects");
        else potion.put("custom_effects", potionEffectList);
        if (!potion.equals(effective(DataComponents.POTION_CONTENTS)) && (!potion.isEmpty() || stack().has(DataComponents.POTION_CONTENTS))) {
            write(DataComponents.POTION_CONTENTS, potion);
        }
    }
}
