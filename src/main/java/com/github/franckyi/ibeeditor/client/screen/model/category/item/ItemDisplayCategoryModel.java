package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import net.minecraft.core.component.DataComponents;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.AddListEntryEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

public class ItemDisplayCategoryModel extends ItemEditorCategoryModel {
    private ListTag newLore;

    public ItemDisplayCategoryModel(ItemEditorModel editor) {
        super(ModTexts.DISPLAY, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().add(new TextEntryModel(this, ModTexts.CUSTOM_NAME, getItemName(), this::setItemName));
        stack().getOrDefault(DataComponents.LORE, net.minecraft.world.item.component.ItemLore.EMPTY).lines().stream()
                .map(net.minecraft.network.chat.Component::copy)
                .map(this::createLoreEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 1;
    }

    @Override
    public MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.LORE_ADD;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createLoreEntry(null);
    }

    @Override
    public void addEntryInList() {
        ModScreenHandler.openTooltipEditor(this);
    }

    public MutableComponent getCustomNameValue() {
        if (!getEntries().isEmpty() && getEntries().get(0) instanceof TextEntryModel nameEntry) {
            return nameEntry.getValue();
        }
        return Component.empty();
    }

    public List<MutableComponent> getLoreValues() {
        List<MutableComponent> lore = new ArrayList<>();
        for (int i = 1; i < getEntries().size(); i++) {
            if (getEntries().get(i) instanceof TextEntryModel loreEntry) {
                lore.add(loreEntry.getValue().copy());
            }
        }
        return lore;
    }

    public void setTooltipContent(MutableComponent name, List<MutableComponent> lore) {
        if (!getEntries().isEmpty() && getEntries().get(0) instanceof TextEntryModel nameEntry) {
            nameEntry.setValue(name == null ? Component.empty() : name);
        }
        boolean hasAddButton = !getEntries().isEmpty()
                && getEntries().get(getEntries().size() - 1) instanceof AddListEntryEntryModel;
        int end = hasAddButton ? getEntries().size() - 1 : getEntries().size();
        for (int i = end - 1; i >= 1; i--) {
            if (getEntries().get(i) instanceof TextEntryModel) {
                getEntries().remove(i);
            }
        }
        int insertIndex = hasAddButton ? getEntries().size() - 1 : getEntries().size();
        for (MutableComponent line : lore) {
            getEntries().add(insertIndex++, createLoreEntry(line == null ? Component.empty() : line));
        }
    }

    private EntryModel createLoreEntry(MutableComponent value) {
        TextEntryModel entry = new TextEntryModel(this, null, value, this::addLore);
        entry.listIndexProperty().addListener(index -> entry.setLabel(ModTexts.lore(index + 1)));
        return entry;
    }

    @Override
    public void apply() {
        newLore = new ListTag();
        super.apply();
        var original = stack().getOrDefault(DataComponents.LORE, net.minecraft.world.item.component.ItemLore.EMPTY);
        if (!original.lines().equals(getLoreValues())) write(DataComponents.LORE, newLore);
    }

    private MutableComponent getItemName() {
        var name = stack().get(DataComponents.CUSTOM_NAME);
        return name == null ? null : name.copy();
    }

    private void setItemName(MutableComponent value) {
        var old = getItemName();
        if (value == null || (old == null ? value.getString().isEmpty() : old.equals(value))) return;
        write(DataComponents.CUSTOM_NAME, value.getString().isEmpty()
                ? null
                : EditorData.encode(net.minecraft.network.chat.ComponentSerialization.CODEC, value));
    }

    private void addLore(MutableComponent value) {
        newLore.add(EditorData.encode(net.minecraft.network.chat.ComponentSerialization.CODEC, value));
    }
}
