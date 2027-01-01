package com.github.franckyi.ibeeditor.client.screen.model.entry.vault;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.client.screen.model.category.vault.VaultItemCategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class VaultItemEntryModel extends EntryModel {
    private final ObjectProperty<ItemStack> itemStackProperty;

    private final CompoundTag unreadable;

    public VaultItemEntryModel(VaultItemCategoryModel parent, ItemStack itemStack) {
        this(parent, itemStack, null);
    }

    public VaultItemEntryModel(VaultItemCategoryModel parent, ItemStack itemStack, CompoundTag unreadable) {
        super(parent);
        this.unreadable = unreadable;
        itemStackProperty = ObjectProperty.create(itemStack);
    }

    public CompoundTag getUnreadable() {
        return unreadable;
    }

    public ItemStack getItemStack() {
        return itemStackProperty().getValue();
    }

    public ObjectProperty<ItemStack> itemStackProperty() {
        return itemStackProperty;
    }

    public void setItemStack(ItemStack value) {
        itemStackProperty().setValue(value);
    }

    @Override
    public void apply() {
        if (unreadable != null) Vault.getInstance().saveItem(unreadable);
        else if (!getItemStack().isEmpty()) Vault.getInstance().saveItem(EditorData.save(getItemStack()));
    }

    @Override
    public Type getType() {
        return Type.VAULT_ITEM;
    }
}
