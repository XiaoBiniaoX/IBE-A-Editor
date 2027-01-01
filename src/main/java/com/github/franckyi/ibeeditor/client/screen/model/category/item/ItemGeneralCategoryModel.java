package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.ItemSelectionEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.nbt.CompoundTag;

public class ItemGeneralCategoryModel extends ItemEditorCategoryModel {
    public ItemGeneralCategoryModel(ItemEditorModel editor) {
        super(ModTexts.GENERAL, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new ItemSelectionEntryModel(this, ModTexts.ITEM_ID, getData().getString("id"), this::setItemId),
                new IntegerEntryModel(this, ModTexts.COUNT, getStack().getCount(), value -> getStack().setCount(value)),
                new IntegerEntryModel(this, ModTexts.DAMAGE, getStack().getDamageValue(), this::setDamage),
                new BooleanEntryModel(this, ModTexts.UNBREAKABLE, getStack().has(DataComponents.UNBREAKABLE), this::setUnbreakable)
        );
    }

    private void setItemId(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location != null) {
            var item = BuiltInRegistries.ITEM.get(location);
            if (item != null && item != net.minecraft.world.item.Items.AIR) {
                CompoundTag data = getData().copy();
                data.putString("id", BuiltInRegistries.ITEM.getKey(item).toString());
                ItemStack.parse(ItemEditorContext.registryAccess(), data)
                        .ifPresent(stack -> getContext().setItemStack(stack));
            }
        }
    }

    private void setDamage(int value) {
        getStack().setDamageValue(Math.max(0, value));
    }

    private void setUnbreakable(boolean value) {
        if (value) {
            getStack().set(DataComponents.UNBREAKABLE, new Unbreakable(true));
        } else {
            getStack().remove(DataComponents.UNBREAKABLE);
        }
    }
}
