package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.category.item.*;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.item.*;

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
                new ItemBlockListCategoryModel(ModTexts.CAN_DESTROY, this, "CanDestroy")
        );
        Item item = getContext().getItemStack().getItem();
        if (item instanceof ItemPotion || item instanceof ItemTippedArrow) {
            getCategories().add(new ItemPotionEffectsCategoryModel(this));
        }
        if (item instanceof ItemFood) {
            getCategories().add(new ItemFoodCategoryModel(this));
        }
        if (item instanceof ItemArmor && ((ItemArmor) item).getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER) {
            getCategories().add(new ItemDyeableCategoryModel(this));
        }
        if (item instanceof ItemBlock) {
            getCategories().add(new ItemBlockListCategoryModel(ModTexts.CAN_PLACE_ON, this, "CanPlaceOn"));
        }
        /*if (item instanceof SpawnEggItem) {
            getCategories().add(new ItemSpawnEggCategoryModel(this, (SpawnEggItem) item));
        }*/
    }

    @Override
    public void apply() {
        super.apply();
        net.minecraft.nbt.NBTTagCompound tag = getContext().getTag();
        if (tag.hasKey("tag", (byte) 10) && tag.getCompoundTag("tag").isEmpty()) {
            tag.removeTag("tag");
        }
    }

}
