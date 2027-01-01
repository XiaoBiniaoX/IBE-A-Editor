package com.github.franckyi.ibeeditor.client.screen.model.category.item;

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
                new ItemSelectionEntryModel(this, ModTexts.ITEM_ID, getData().getString("id"), value -> getContext().getTag().setString("id", value)),
                new IntegerEntryModel(this, ModTexts.COUNT, getData().getInteger("Count"), value -> getContext().getTag().setByte("Count", value.byteValue()), value -> value > 0 && value <= 127),
                new IntegerEntryModel(this, ModTexts.DAMAGE, getData().getInteger("Damage"), this::setDamage, value -> value >= 0 && value <= 32767),
                new BooleanEntryModel(this, ModTexts.UNBREAKABLE, getTag().getBoolean("Unbreakable"), this::setUnbreakable)
        );
    }

    private void setDamage(int value) {
        getData().setShort("Damage", (short) value);
    }

    private void setUnbreakable(boolean value) {
        if (value == getTag().getBoolean("Unbreakable")) return;
        if (value) {
            getOrCreateTag().setBoolean("Unbreakable", true);
        } else {
            getTag().removeTag("Unbreakable");
        }
    }
}
