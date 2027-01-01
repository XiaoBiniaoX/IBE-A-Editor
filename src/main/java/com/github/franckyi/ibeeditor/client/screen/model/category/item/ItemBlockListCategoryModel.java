package com.github.franckyi.ibeeditor.client.screen.model.category.item;


import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BlockSelectionEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ItemBlockListCategoryModel extends ItemEditorCategoryModel {
    private final String tagName;
    private final ListTag original = new ListTag();
    private ListTag newBlocks;
    private final ListTag complex = new ListTag();

    public ItemBlockListCategoryModel(Component name, ItemEditorModel editor, String tagName) {
        super(name, editor);
        this.tagName = tagName;
    }

    @Override
    protected void setupEntries() {
        Tag raw = effective(tagName.equals("minecraft:can_break") ? net.minecraft.core.component.DataComponents.CAN_BREAK : net.minecraft.core.component.DataComponents.CAN_PLACE_ON);
        if (raw == null) return;
        if (raw instanceof ListTag list) list.forEach(this::readPredicate);
        else readPredicate(raw);
    }

    private void readPredicate(Tag raw) {
        if (raw instanceof net.minecraft.nbt.CompoundTag predicate && predicate.size() == 1) {
            Tag blocks = predicate.get("blocks");
            if (blocks instanceof ListTag list && list.size() == 1) blocks = list.get(0);
            if (blocks instanceof StringTag id && !id.value().startsWith("#")) {
                original.add(id);
                getEntries().add(createBlockEntry(id.value()));
                return;
            }
        }
        complex.add(raw);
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
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.BLOCK;
    }

    @Override
    public void apply() {
        newBlocks = new ListTag();
        super.apply();
        if (original.equals(newBlocks)) return;
        ListTag result = complex.copy();
        for (Tag id : newBlocks) {
            var predicate = new net.minecraft.nbt.CompoundTag();
            predicate.put("blocks", id);
            result.add(predicate);
        }
        write(tagName.equals("minecraft:can_break") ? net.minecraft.core.component.DataComponents.CAN_BREAK : net.minecraft.core.component.DataComponents.CAN_PLACE_ON, result.isEmpty() ? null : result);
    }

    private void addBlock(String id) {
        newBlocks.add(StringTag.valueOf(id));
    }
}
