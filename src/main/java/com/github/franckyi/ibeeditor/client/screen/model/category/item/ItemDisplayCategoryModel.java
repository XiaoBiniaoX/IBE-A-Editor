package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.AddListEntryEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.client.util.item.ItemTooltipNbt;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

public class ItemDisplayCategoryModel extends ItemEditorCategoryModel {
    private List<Component> newLore;

    public ItemDisplayCategoryModel(ItemEditorModel editor) {
        super(ModTexts.DISPLAY, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().add(new TextEntryModel(this, ModTexts.CUSTOM_NAME, getItemName(), this::setItemName));
        ItemLore lore = getStack().get(DataComponents.LORE);
        if (lore != null) {
            lore.lines().stream().map(Component::copy).map(this::createLoreEntry).forEach(getEntries()::add);
        }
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
        Component name = getStack().get(DataComponents.CUSTOM_NAME);
        return name == null ? Component.empty() : name.copy();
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
        apply();
    }

    private EntryModel createLoreEntry(MutableComponent value) {
        TextEntryModel entry = new TextEntryModel(this, null, value, this::addLore);
        entry.listIndexProperty().addListener(index -> entry.setLabel(ModTexts.lore(index + 1)));
        return entry;
    }

    @Override
    public void apply() {
        newLore = new ArrayList<>();
        super.apply();
        if (!newLore.isEmpty()) {
            getStack().set(DataComponents.LORE, new ItemLore(newLore));
        } else {
            getStack().remove(DataComponents.LORE);
        }
    }

    private MutableComponent getItemName() {
        Component name = getStack().get(DataComponents.CUSTOM_NAME);
        return name == null ? null : name.copy();
    }

    private void setItemName(MutableComponent value) {
        if (value == null || value.getString().isEmpty()) {
            getStack().remove(DataComponents.CUSTOM_NAME);
        } else {
            getStack().set(DataComponents.CUSTOM_NAME, value.copy());
        }
    }

    private void addLore(MutableComponent value) {
        newLore.add(value == null ? Component.empty() : value.copy());
    }
}
