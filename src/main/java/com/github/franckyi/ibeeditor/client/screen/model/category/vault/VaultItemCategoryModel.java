package com.github.franckyi.ibeeditor.client.screen.model.category.vault;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.client.screen.model.VaultScreenModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.vault.VaultItemEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public class VaultItemCategoryModel extends VaultCategoryModel {
    public VaultItemCategoryModel(VaultScreenModel parent) {
        super(ModTexts.ITEM, parent);
    }

    @Override
    protected void setupEntries() {
        for (var tag : Vault.getInstance().getItems()) {
            var item = tag;
            if (tag.contains("Count") || tag.contains("tag")) {
                var fixed = net.minecraft.util.datafix.DataFixers.getDataFixer().update(
                        net.minecraft.util.datafix.fixes.References.ITEM_STACK,
                        new com.mojang.serialization.Dynamic<>(net.minecraft.nbt.NbtOps.INSTANCE, tag.copy()),
                        3465, net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version());
                item = (net.minecraft.nbt.CompoundTag) fixed.getValue();
            }
            var stack = EditorData.parse(item).result().orElse(ItemStack.EMPTY);
            getEntries().add(new VaultItemEntryModel(this, stack, stack.isEmpty() ? tag : null));
        }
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
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.ITEM;
    }
}
