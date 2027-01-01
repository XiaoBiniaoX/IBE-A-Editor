package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.ArmorColorEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.NBTTagCompound;

public class ItemDyeableCategoryModel extends ItemEditorCategoryModel {
    public ItemDyeableCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ARMOR_COLOR, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().add(new ArmorColorEntryModel(this, getColor(), this::setColor));
    }

    private int getColor() {
        NBTTagCompound display = getTag().getCompoundTag("display");
        return display.hasKey("color", (byte) 3) ? display.getInteger("color") : Color.NONE;
    }

    private void setColor(int value) {
        if (value == Color.NONE) {
            getSubTag("display").removeTag("color");
        } else {
            getOrCreateSubTag("display").setInteger("color", value);
        }
    }
}
