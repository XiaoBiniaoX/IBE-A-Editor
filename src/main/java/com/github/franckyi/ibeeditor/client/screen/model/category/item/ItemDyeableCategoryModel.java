package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.ArmorColorEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;

public class ItemDyeableCategoryModel extends ItemEditorCategoryModel {
    public ItemDyeableCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ARMOR_COLOR, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().add(new ArmorColorEntryModel(this, getColor(), this::setColor));
    }

    private int getColor() {
        DyedItemColor color = getStack().get(DataComponents.DYED_COLOR);
        return color == null ? Color.NONE : color.rgb();
    }

    private void setColor(int value) {
        if (value == Color.NONE) {
            getStack().remove(DataComponents.DYED_COLOR);
        } else {
            getStack().set(DataComponents.DYED_COLOR, new DyedItemColor(value, true));
        }
    }
}
