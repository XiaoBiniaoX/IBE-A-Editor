package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.guapi.api.mvc.Model;
import com.github.franckyi.ibeeditor.client.screen.model.category.item.ItemDisplayCategoryModel;
import com.github.franckyi.ibeeditor.client.util.item.ItemTooltipNbt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class TooltipEditorModel implements Model {
    private final ItemDisplayCategoryModel displayCategory;
    private final MutableComponent initialName;
    private final List<MutableComponent> initialLore;

    public TooltipEditorModel(ItemDisplayCategoryModel displayCategory) {
        this.displayCategory = displayCategory;
        this.initialName = displayCategory.getCustomNameValue().copy();
        this.initialLore = displayCategory.getLoreValues();
    }

    public MutableComponent getInitialName() {
        return initialName;
    }

    public List<MutableComponent> getInitialLore() {
        return initialLore;
    }

    public ItemStack getItemStack() {
        return displayCategory.getParent().getContext().getItemStack();
    }

    public ItemStack createPreviewStack(MutableComponent name, List<MutableComponent> lore) {
        CompoundTag tag = displayCategory.getParent().getContext().getTag();
        ItemStack source = tag == null || tag.isEmpty()
                ? getItemStack()
                : EditorData.parse(tag).result().orElse(ItemStack.EMPTY);
        return ItemTooltipNbt.createPreviewStack(source, name, lore);
    }

    public void apply(MutableComponent name, List<MutableComponent> lore) {
        displayCategory.setTooltipContent(name, lore);
    }
}
