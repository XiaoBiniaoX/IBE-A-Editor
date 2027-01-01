package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import net.minecraft.core.component.DataComponents;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.EnchantmentEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;

public class ItemEnchantmentsCategoryModel extends ItemEditorCategoryModel {
    private CompoundTag newEnch;
    private net.minecraft.core.component.DataComponentType<net.minecraft.world.item.enchantment.ItemEnchantments> type;

    public ItemEnchantmentsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ENCHANTMENTS, editor);
    }

    @Override
    protected void setupEntries() {
        type = stack().has(DataComponents.STORED_ENCHANTMENTS) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
        if (effective(type) instanceof CompoundTag levels) {
            levels.keySet().forEach(id -> getEntries().add(createEnchantment(id, levels.getIntOr(id, 1))));
        }
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.ENCHANTMENTS;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createEnchantment("", 1);
    }



    private EnchantmentEntryModel createEnchantment(String id, int level) {
        return new EnchantmentEntryModel(this, id, level, this::addEnchantment);
    }

    private void addEnchantment(String id, int lvl) {
        newEnch.putInt(id, lvl);
    }

    @Override
    public void apply() {
        newEnch = new CompoundTag();
        super.apply();
        if (!newEnch.equals(effective(type)) && (!newEnch.isEmpty() || stack().has(type))) write(type, newEnch);
    }
}
