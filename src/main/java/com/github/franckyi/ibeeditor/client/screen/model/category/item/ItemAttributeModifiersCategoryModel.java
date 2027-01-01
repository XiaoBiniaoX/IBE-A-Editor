package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.AttributeModifierEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.item.ModifierDraft;
import com.github.franckyi.ibeeditor.common.item.ModifierEditor;
import com.github.franckyi.ibeeditor.common.item.ModifierSnapshot;
import com.github.franckyi.ibeeditor.common.item.ModifierValidator;
import com.github.franckyi.guapi.api.Component;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ItemAttributeModifiersCategoryModel extends ItemEditorCategoryModel {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String ATTRIBUTE_MODIFIERS_KEY = "AttributeModifiers";

    private ModifierEditor modifierEditor;

    public ItemAttributeModifiersCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ATTRIBUTE_MODIFIERS, editor);
    }

    @Override
    protected void setupEntries() {
        modifierEditor = ModifierEditor.from(getParent().getContext().getItemStack(), getData());
        List<AttributeModifierEntryModel.Slot> allSlots = AttributeModifierEntryModel.Slot.vanillaValues();
        for (ModifierSnapshot snapshot : modifierEditor.getSnapshots()) {
            List<AttributeModifierEntryModel.Slot> slots = allSlots;
            AttributeModifierEntryModel.Slot slot = AttributeModifierEntryModel.Slot.vanillaOrCustom(snapshot.getSlot());
            if (!slots.contains(slot)) {
                List<AttributeModifierEntryModel.Slot> copy = new ArrayList<>(slots);
                copy.add(slot);
                slots = java.util.Collections.unmodifiableList(copy);
            }
            AttributeModifierEntryModel.Operation operation =
                    AttributeModifierEntryModel.Operation.from(snapshot.getOperation());
            if (operation == null) {
                operation = AttributeModifierEntryModel.Operation.ADD;
            }
            getEntries().add(new AttributeModifierEntryModel(this, slots, snapshot, snapshot.getAttributeName(),
                    slot, operation, snapshot.getAmount(), snapshot.getUuid()));
        }
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    public EntryModel createNewListEntry() {
        return new AttributeModifierEntryModel(this, AttributeModifierEntryModel.Slot.vanillaValues(),
                AttributeModifierEntryModel.Slot.MAINHAND, nextUuid());
    }

    @Override
    protected Component getAddListEntryButtonTooltip() {
        return ModTexts.MODIFIER;
    }

    @Override
    public void apply() {
        List<ModifierDraft> drafts = new ArrayList<>();
        for (EntryModel entry : getEntries()) {
            if (entry instanceof AttributeModifierEntryModel) {
                drafts.add(((AttributeModifierEntryModel) entry).toDraft());
            }
        }
        ModifierEditor.ApplyResult result = modifierEditor.apply(getData(), drafts);
        if (!result.succeeded()) {
            LOGGER.warn("Failed to apply attribute modifiers: {}", result.errors());
            ClientUtil.showMessage(ModTexts.Messages.modifierValidationFailed(String.join("; ", result.errors())));
            return;
        }
        super.apply();
    }

    private UUID nextUuid() {
        Set<UUID> used = new HashSet<>(modifierEditor.getUsedUuids());
        for (EntryModel entry : getEntries()) {
            if (entry instanceof AttributeModifierEntryModel && ((AttributeModifierEntryModel) entry).getUuid() != null) {
                used.add(((AttributeModifierEntryModel) entry).getUuid());
            }
        }
        return ModifierValidator.generateUniqueUuid(used);
    }
}
