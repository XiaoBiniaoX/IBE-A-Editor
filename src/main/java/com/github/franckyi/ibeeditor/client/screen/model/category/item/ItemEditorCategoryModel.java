package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.EditorCategoryModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

public abstract class ItemEditorCategoryModel extends EditorCategoryModel {
    protected ItemEditorCategoryModel(Component name, ItemEditorModel parent) {
        super(name, parent);
    }

    @Override
    public ItemEditorModel getParent() {
        return (ItemEditorModel) super.getParent();
    }

    protected CompoundTag getData() {
        return getContext().getTag();
    }

    protected ItemStack stack() {
        return getParent().getContext().getItemStack();
    }

    protected CompoundTag getTag() {
        return getData().getCompoundOrEmpty("components");
    }

    protected CompoundTag getOrCreateTag() {
        var components = getTag();
        getData().put("components", components);
        return components;
    }

    protected <T> Tag effective(DataComponentType<T> type) {
        T value = stack().get(type);
        return value == null ? null : EditorData.encode(type.codec(), value);
    }

    protected void write(DataComponentType<?> type, Tag value) {
        String key = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type).toString();
        CompoundTag components = getOrCreateTag();
        components.remove("!" + key);
        components.remove(key);
        if (value != null) components.put(key, value);
        else if (stack().getPrototype().has(type)) components.put("!" + key, new CompoundTag());
    }
}
