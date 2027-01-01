package com.github.franckyi.ibeeditor.client.screen.model;

import net.minecraft.core.component.DataComponents;

import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.category.item.*;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.world.item.*;

public class ItemEditorModel extends StandardEditorModel {
    public ItemEditorModel(ItemEditorContext context) {
        super(context);
    }

    @Override
    public ItemEditorContext getContext() {
        return (ItemEditorContext) super.getContext();
    }

    @Override
    protected void setupCategories() {
        getCategories().addAll(
                new ItemGeneralCategoryModel(this),
                new ItemDisplayCategoryModel(this),
                new ItemEnchantmentsCategoryModel(this),
                new ItemAttributeModifiersCategoryModel(this),
                new ItemHideFlagsCategoryModel(this),
                new ItemBlockListCategoryModel(ModTexts.CAN_DESTROY, this, "minecraft:can_break")
        );
        var stack = getContext().getItemStack();
        Item item = stack.getItem();
        if (stack.has(DataComponents.POTION_CONTENTS) || item instanceof PotionItem || item == Items.TIPPED_ARROW) {
            getCategories().add(new ItemPotionEffectsCategoryModel(this));
        }
        if (item == Items.SUSPICIOUS_STEW || stack.has(DataComponents.SUSPICIOUS_STEW_EFFECTS)) {
            getCategories().add(new ItemSuspiciousStewEffectsCategoryModel(this));
        }
        if (stack.has(DataComponents.FOOD)) {
            getCategories().add(new ItemFoodCategoryModel(this));
        }
        if (stack.has(DataComponents.DYED_COLOR) || stack.is(net.minecraft.tags.ItemTags.CAULDRON_CAN_REMOVE_DYE)) {
            getCategories().add(new ItemDyeableCategoryModel(this));
        }
        if (item instanceof BlockItem) {
            getCategories().add(new ItemBlockListCategoryModel(ModTexts.CAN_PLACE_ON, this, "minecraft:can_place_on"));
        }

    }

    @Override
    public void apply() {
        getContext().setTag(com.github.franckyi.ibeeditor.client.EditorData.save(getContext().getItemStack()));
        super.apply();
        var tag = getContext().getTag();
        if (tag.getCompoundOrEmpty("components").isEmpty()) {
            tag.remove("components");
        }
    }

}
