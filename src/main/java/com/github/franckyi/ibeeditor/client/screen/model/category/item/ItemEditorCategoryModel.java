package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.EditorCategoryModel;
import net.minecraft.nbt.NBTTagCompound;
import com.github.franckyi.guapi.api.Component;

public abstract class ItemEditorCategoryModel extends EditorCategoryModel {
    protected ItemEditorCategoryModel(Component name, ItemEditorModel parent) {
        super(name, parent);
    }

    @Override
    public ItemEditorModel getParent() {
        return (ItemEditorModel) super.getParent();
    }

    protected NBTTagCompound getData() {
        return getContext().getTag();
    }

    protected NBTTagCompound getTag() {
        return getData().getCompoundTag("tag");
    }

    protected NBTTagCompound getSubTag(String name) {
        return getTag().getCompoundTag(name);
    }

    protected NBTTagCompound getOrCreateTag() {
        if (!getData().hasKey("tag", (byte) 10)) {
            net.minecraft.nbt.NBTTagCompound tag = new NBTTagCompound();
            getData().setTag("tag", tag);
            return tag;
        }
        return getTag();
    }

    protected NBTTagCompound getOrCreateSubTag(String name) {
        if (!getOrCreateTag().hasKey(name, (byte) 10)) {
            net.minecraft.nbt.NBTTagCompound tag = new NBTTagCompound();
            getTag().setTag(name, tag);
            return tag;
        }
        return getSubTag(name);
    }
}
