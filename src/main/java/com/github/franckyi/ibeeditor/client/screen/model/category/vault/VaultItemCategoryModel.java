package com.github.franckyi.ibeeditor.client.screen.model.category.vault;

import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.client.screen.model.VaultScreenModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.vault.VaultItemEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.item.ItemStack;

public class VaultItemCategoryModel extends VaultCategoryModel {
    public VaultItemCategoryModel(VaultScreenModel parent) {
        super(ModTexts.ITEM, parent);
    }

    @Override
    protected void setupEntries() {
        Vault.items.stream().map(tag -> new ItemStack(tag.copy()))
                .forEach(itemStack -> getEntries().add(new VaultItemEntryModel(this, itemStack)));
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    public EntryModel createNewListEntry() {
        return new VaultItemEntryModel(this, ItemStack.EMPTY);
    }

    @Override
    protected Component getAddListEntryButtonTooltip() {
        return ModTexts.ITEM;
    }
}
