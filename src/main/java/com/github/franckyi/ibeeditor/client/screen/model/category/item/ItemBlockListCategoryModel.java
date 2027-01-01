package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BlockSelectionEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import com.github.franckyi.guapi.api.Component;

public class ItemBlockListCategoryModel extends ItemEditorCategoryModel {
    private final String tagName;
    private NBTTagList newBlocks;

    public ItemBlockListCategoryModel(Component name, ItemEditorModel editor, String tagName) {
        super(name, editor);
        this.tagName = tagName;
    }

    @Override
    protected void setupEntries() {
        java.util.stream.StreamSupport.stream(getTag().getTagList(tagName, (byte) 8).spliterator(), false)
                .map(v -> ((net.minecraft.nbt.NBTTagString) v).getString())
                .map(this::createBlockEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createBlockEntry("");
    }

    private EntryModel createBlockEntry(String id) {
        return new BlockSelectionEntryModel(this, null, id, this::addBlock);
    }

    @Override
    protected Component getAddListEntryButtonTooltip() {
        return ModTexts.BLOCK;
    }

    @Override
    public void apply() {
        newBlocks = new NBTTagList();
        super.apply();
        if (!newBlocks.isEmpty()) {
            getOrCreateTag().setTag(tagName, newBlocks);
        } else if (getOrCreateTag().hasKey(tagName)) {
            getOrCreateTag().removeTag(tagName);
        }
    }

    private void addBlock(String id) {
        newBlocks.appendTag(new NBTTagString(id));
    }
}
