package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.guapi.api.mvc.Model;
import com.github.franckyi.ibeeditor.client.screen.model.category.item.ItemDisplayCategoryModel;
import com.github.franckyi.ibeeditor.client.util.item.ItemTooltipNbt;
import net.minecraft.nbt.NBTTagCompound;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.item.ItemStack;

import java.util.List;

public class TooltipEditorModel implements Model {
    private final ItemDisplayCategoryModel displayCategory;
    private final Component initialName;
    private final List<Component> initialLore;

    public TooltipEditorModel(ItemDisplayCategoryModel displayCategory) {
        this.displayCategory = displayCategory;
        this.initialName = displayCategory.getCustomNameValue().copy();
        this.initialLore = displayCategory.getLoreValues();
    }

    public Component getInitialName() {
        return initialName;
    }

    public List<Component> getInitialLore() {
        return initialLore;
    }

    public ItemStack getItemStack() {
        return displayCategory.getParent().getContext().getItemStack();
    }

    public ItemStack createPreviewStack(Component name, List<Component> lore) {
        NBTTagCompound tag = displayCategory.getParent().getContext().getTag();
        ItemStack source = tag == null || tag.isEmpty()
                ? getItemStack()
                : new ItemStack(tag.copy());
        return ItemTooltipNbt.createPreviewStack(source, name, lore);
    }

    public void apply(Component name, List<Component> lore) {
        displayCategory.setTooltipContent(name, lore);
    }
}
