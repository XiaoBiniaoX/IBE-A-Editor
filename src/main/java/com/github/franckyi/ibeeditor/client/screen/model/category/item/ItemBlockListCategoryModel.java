package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BlockSelectionEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemBlockListCategoryModel extends ItemEditorCategoryModel {
    private final String tagName;
    private ListTag newBlocks;

    public ItemBlockListCategoryModel(Component name, ItemEditorModel editor, String tagName) {
        super(name, editor);
        this.tagName = tagName;
    }

    @Override
    protected void setupEntries() {
        List<String> ids = getCustomData().getList(tagName, Tag.TAG_STRING).stream().map(Tag::getAsString).toList();
        AdventureModePredicate predicate = getPredicate();
        if (ids.isEmpty() && predicate != null) {
            Tag encoded = AdventureModePredicate.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, predicate).getOrThrow();
            if (encoded instanceof net.minecraft.nbt.CompoundTag compound && compound.get("predicates") instanceof ListTag blocks) {
                ids = blocks.stream().filter(net.minecraft.nbt.CompoundTag.class::isInstance)
                        .map(net.minecraft.nbt.CompoundTag.class::cast)
                        .map(block -> block.get("blocks"))
                        .flatMap(value -> value instanceof ListTag list ? list.stream() : java.util.stream.Stream.ofNullable(value))
                        .filter(StringTag.class::isInstance).map(Tag::getAsString).toList();
            }
        }
        ids.stream()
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
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.BLOCK;
    }

    @Override
    public void apply() {
        newBlocks = new ListTag();
        super.apply();
        List<BlockPredicate> predicates = new ArrayList<>();
        newBlocks.stream().map(Tag::getAsString).map(ResourceLocation::tryParse)
                .filter(java.util.Objects::nonNull).map(BuiltInRegistries.BLOCK::get)
                .filter(block -> block != Blocks.AIR).map(Block::builtInRegistryHolder)
                .map(holder -> new BlockPredicate(Optional.of(HolderSet.direct(holder)), Optional.empty(), Optional.empty()))
                .forEach(predicates::add);
        AdventureModePredicate updated = predicates.isEmpty() ? null : new AdventureModePredicate(predicates, true);
        if (tagName.equals("CanDestroy")) {
            if (updated == null) getStack().remove(DataComponents.CAN_BREAK);
            else getStack().set(DataComponents.CAN_BREAK, updated);
        } else {
            if (updated == null) getStack().remove(DataComponents.CAN_PLACE_ON);
            else getStack().set(DataComponents.CAN_PLACE_ON, updated);
        }
        CompoundTag customData = getCustomData();
        customData.remove(tagName);
        setCustomData(customData);
    }

    private AdventureModePredicate getPredicate() {
        return tagName.equals("CanDestroy") ? getStack().get(DataComponents.CAN_BREAK) : getStack().get(DataComponents.CAN_PLACE_ON);
    }

    private void addBlock(String id) {
        newBlocks.add(StringTag.valueOf(id));
    }
}
