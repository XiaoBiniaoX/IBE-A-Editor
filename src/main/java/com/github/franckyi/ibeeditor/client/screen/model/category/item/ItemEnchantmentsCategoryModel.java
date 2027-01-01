package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.EnchantmentEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import com.github.franckyi.guapi.api.Component;

public class ItemEnchantmentsCategoryModel extends ItemEditorCategoryModel {
    private NBTTagList newEnch;

    public ItemEnchantmentsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ENCHANTMENTS, editor);
    }

    @Override
    protected void setupEntries() {
        java.util.stream.StreamSupport.stream(getTag().getTagList(key(), (byte) 10).spliterator(), false)
                .map(NBTTagCompound.class::cast)
                .map(this::createEnchantment)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    protected Component getAddListEntryButtonTooltip() {
        return ModTexts.ENCHANTMENTS;
    }

    @Override
    public EntryModel createNewListEntry() {
        return new EnchantmentEntryModel(this, "", 0, (id, level) -> addEnchantment(new NBTTagCompound(), id, level));
    }

    private EnchantmentEntryModel createEnchantment(NBTTagCompound tag) {
        Enchantment enchantment = Enchantment.getEnchantmentByID(tag.getShort("id"));
        String name = enchantment == null ? Short.toString(tag.getShort("id")) : enchantment.getRegistryName().toString();
        return new EnchantmentEntryModel(this, name, tag.getInteger("lvl"),
                (id, level) -> addEnchantment(tag.copy(), id, level));
    }

    private String key() {
        return getParent().getContext().getItemStack().getItem() == net.minecraft.init.Items.ENCHANTED_BOOK ? "StoredEnchantments" : "ench";
    }

    private void addEnchantment(NBTTagCompound tag, String id, int lvl) {
        Enchantment enchantment = Enchantment.getEnchantmentByLocation(id);
        short numericId = enchantment == null ? Short.parseShort(id) : (short) Enchantment.getEnchantmentID(enchantment);
        if (!tag.hasKey("id") || numericId != tag.getShort("id")) tag.setShort("id", numericId);
        if (!tag.hasKey("lvl") || lvl != tag.getInteger("lvl")) tag.setShort("lvl", (short) lvl);
        newEnch.appendTag(tag);
    }

    @Override
    public void apply() {
        newEnch = new NBTTagList();
        super.apply();
        if (!newEnch.isEmpty()) {
            getOrCreateTag().setTag(key(), newEnch);
        } else {
            getTag().removeTag(key());
        }
    }
}
