package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.EditorCategoryModel;
import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public abstract class ItemEditorCategoryModel extends EditorCategoryModel {
    protected ItemEditorCategoryModel(Component name, ItemEditorModel parent) {
        super(name, parent);
    }

    @Override
    public ItemEditorModel getParent() {
        return (ItemEditorModel) super.getParent();
    }

    @Override
    public ItemEditorContext getContext() {
        return getParent().getContext();
    }

    protected CompoundTag getData() {
        return getContext().getTag();
    }

    protected ItemStack getStack() {
        return getContext().getItemStack();
    }

    protected CompoundTag getCustomData() {
        CustomData customData = getStack().get(DataComponents.CUSTOM_DATA);
        return customData == null ? new CompoundTag() : customData.copyTag();
    }

    protected void setCustomData(CompoundTag data) {
        if (data.isEmpty()) {
            getStack().remove(DataComponents.CUSTOM_DATA);
        } else {
            getStack().set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        }
    }
}
