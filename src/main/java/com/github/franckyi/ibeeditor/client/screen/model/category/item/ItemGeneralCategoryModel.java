package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import net.minecraft.core.component.DataComponents;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.ItemSelectionEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;

public class ItemGeneralCategoryModel extends ItemEditorCategoryModel {
    public ItemGeneralCategoryModel(ItemEditorModel editor) {
        super(ModTexts.GENERAL, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new ItemSelectionEntryModel(this, ModTexts.ITEM_ID, getData().getStringOr("id", "minecraft:air"), value -> getData().putString("id", value)),
                new IntegerEntryModel(this, ModTexts.COUNT, stack().getCount(), value -> getData().putInt("count", value), v -> v >= 1 && v <= 99),
                new IntegerEntryModel(this, ModTexts.DAMAGE, stack().getDamageValue(), value -> {
                    if (value != stack().getDamageValue()) write(DataComponents.DAMAGE, net.minecraft.nbt.IntTag.valueOf(value));
                }, v -> v >= 0),
                new BooleanEntryModel(this, ModTexts.UNBREAKABLE, stack().has(DataComponents.UNBREAKABLE), value -> {
                    if (value != stack().has(DataComponents.UNBREAKABLE)) write(DataComponents.UNBREAKABLE, value ? new net.minecraft.nbt.CompoundTag() : null);
                })
        );
    }
}
