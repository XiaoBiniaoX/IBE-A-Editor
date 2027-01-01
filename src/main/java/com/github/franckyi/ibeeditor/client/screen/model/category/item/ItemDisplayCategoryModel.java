package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.AddListEntryEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.client.util.item.ItemTooltipNbt;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import com.github.franckyi.guapi.api.Component;

import java.util.ArrayList;
import java.util.List;

public class ItemDisplayCategoryModel extends ItemEditorCategoryModel {
    private NBTTagList newLore;

    public ItemDisplayCategoryModel(ItemEditorModel editor) {
        super(ModTexts.DISPLAY, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().add(new TextEntryModel(this, ModTexts.CUSTOM_NAME, getItemName(), this::setItemName));
        java.util.stream.StreamSupport.stream(getDisplay().getTagList("Lore", (byte) 8).spliterator(), false)
                .map(v -> ((net.minecraft.nbt.NBTTagString) v).getString())
                .map(Component::parse)
                .map(this::createLoreEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 1;
    }

    @Override
    public Component getAddListEntryButtonTooltip() {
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

    public Component getCustomNameValue() {
        if (!getEntries().isEmpty() && getEntries().get(0) instanceof TextEntryModel) {
            return ((TextEntryModel) getEntries().get(0)).getValue();
        }
        return Component.empty();
    }

    public List<Component> getLoreValues() {
        List<Component> lore = new ArrayList<>();
        for (int i = 1; i < getEntries().size(); i++) {
            if (getEntries().get(i) instanceof TextEntryModel) {
                lore.add(((TextEntryModel) getEntries().get(i)).getValue().copy());
            }
        }
        return lore;
    }

    public void setTooltipContent(Component name, List<Component> lore) {
        if (!getEntries().isEmpty() && getEntries().get(0) instanceof TextEntryModel) {
            // The old controller's apply callback still reads the field behind the tooltip editor.
            getEntries().set(0, new TextEntryModel(this, ModTexts.CUSTOM_NAME, name, this::setItemName));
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
        for (Component line : lore) {
            getEntries().add(insertIndex++, createLoreEntry(line == null ? Component.empty() : line));
        }
        apply();
    }

    private EntryModel createLoreEntry(Component value) {
        TextEntryModel entry = new TextEntryModel(this, null, value, this::addLore);
        entry.listIndexProperty().addListener(index -> entry.setLabel(ModTexts.lore(index + 1)));
        return entry;
    }

    @Override
    public void apply() {
        newLore = new NBTTagList();
        super.apply();
        if (!newLore.isEmpty()) {
            getOrCreateDisplay().setTag("Lore", newLore);
        } else {
            getDisplay().removeTag("Lore");
        }
        if (getDisplay().isEmpty()) {
            getTag().removeTag("display");
        }
    }

    private Component getItemName() {
        String s = getDisplay().getString("Name");
        return s.isEmpty() ? null : Component.parse(s);
    }

    private void setItemName(Component value) {
        if (Component.parse(getDisplay().getString("Name")).formatted().equals(value.formatted())) return;
        ItemTooltipNbt.writeCustomName(getOrCreateDisplay(), value);
    }

    private void addLore(Component value) {
        String previous = getDisplay().getTagList("Lore", 8).getStringTagAt(newLore.tagCount());
        String edited = ItemTooltipNbt.serializeLoreLine(value);
        newLore.appendTag(new NBTTagString(Component.parse(previous).formatted().equals(edited) ? previous : edited));
    }

    private NBTTagCompound getDisplay() {
        return getSubTag("display");
    }

    private NBTTagCompound getOrCreateDisplay() {
        return getOrCreateSubTag("display");
    }
}
