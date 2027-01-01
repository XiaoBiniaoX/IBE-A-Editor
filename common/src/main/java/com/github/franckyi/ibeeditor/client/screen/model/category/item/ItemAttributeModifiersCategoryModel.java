package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.AttributeModifierEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.item.ModifierDraft;
import com.github.franckyi.ibeeditor.common.item.ModifierEditor;
import com.github.franckyi.ibeeditor.common.item.ModifierSnapshot;
import com.github.franckyi.ibeeditor.common.item.ModifierSource;
import com.github.franckyi.ibeeditor.common.item.ModifierValidator;
import com.github.franckyi.ibeeditor.compat.CuriosCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ItemAttributeModifiersCategoryModel extends ItemEditorCategoryModel {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String ATTRIBUTE_MODIFIERS_KEY = "AttributeModifiers";
    private static final String CURIO_ATTRIBUTE_MODIFIERS_KEY = "CurioAttributeModifiers";

    private ModifierEditor modifierEditor;
    private List<AttributeModifierEntryModel.Slot> availableSlots;

    public ItemAttributeModifiersCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ATTRIBUTE_MODIFIERS, editor);
    }

    @Override
    protected void setupEntries() {
        modifierEditor = ModifierEditor.from(getParent().getContext().getItemStack(), getData());
        List<AttributeModifierEntryModel.Slot> allSlots = getAvailableSlots();
        for (ModifierSnapshot snapshot : modifierEditor.getSnapshots()) {
            List<AttributeModifierEntryModel.Slot> slots = getSlotsForSnapshot(snapshot, allSlots);
            AttributeModifierEntryModel.Slot slot = resolveSnapshotSlot(snapshot);
            if (!slots.contains(slot)) {
                List<AttributeModifierEntryModel.Slot> copy = new ArrayList<>(slots);
                copy.add(slot);
                slots = List.copyOf(copy);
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
        return new AttributeModifierEntryModel(this, getAvailableSlots(),
                AttributeModifierEntryModel.Slot.MAINHAND, nextUuid());
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.MODIFIER;
    }

    @Override
    public void apply() {
        List<ModifierDraft> drafts = new ArrayList<>();
        for (EntryModel entry : getEntries()) {
            if (entry instanceof AttributeModifierEntryModel modifier) {
                drafts.add(modifier.toDraft());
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

    private List<AttributeModifierEntryModel.Slot> getAvailableSlots() {
        if (availableSlots == null) {
            availableSlots = buildAvailableSlots();
        }
        return availableSlots;
    }

    private List<AttributeModifierEntryModel.Slot> buildAvailableSlots() {
        LinkedHashMap<String, AttributeModifierEntryModel.Slot> slots = new LinkedHashMap<>();
        for (AttributeModifierEntryModel.Slot slot : AttributeModifierEntryModel.Slot.vanillaValues()) {
            slots.put("vanilla:" + slot.getValue(), slot);
        }
        if (CuriosCompat.isLoaded()) {
            for (CuriosCompat.Slot slot : CuriosCompat.getPlayerSlots()) {
                slots.putIfAbsent("curio:" + slot.id(),
                        AttributeModifierEntryModel.Slot.curio(slot.id(), slot.displayName()));
            }
        }
        getTag().getList(CURIO_ATTRIBUTE_MODIFIERS_KEY, Tag.TAG_COMPOUND).stream()
                .map(CompoundTag.class::cast)
                .map(tag -> tag.getString("Slot"))
                .filter(id -> !id.isBlank())
                .forEach(id -> slots.putIfAbsent("curio:" + id, AttributeModifierEntryModel.Slot.curio(id)));
        if (slots.values().stream().noneMatch(AttributeModifierEntryModel.Slot::isCurio)) {
            slots.put("curio:curio", AttributeModifierEntryModel.Slot.curio("curio"));
        }
        return List.copyOf(slots.values());
    }

    private List<AttributeModifierEntryModel.Slot> getSlotsForSnapshot(ModifierSnapshot snapshot,
                                                                        List<AttributeModifierEntryModel.Slot> allSlots) {
        return allSlots.stream()
                .filter(slot -> slot.isCurio() == snapshot.getSource().isCurio())
                .toList();
    }

    private AttributeModifierEntryModel.Slot resolveSnapshotSlot(ModifierSnapshot snapshot) {
        String slotId = snapshot.getSlot();
        if (snapshot.getSource().isCurio()) {
            return AttributeModifierEntryModel.Slot.curio(slotId.isBlank() ? "curio" : slotId);
        }
        return AttributeModifierEntryModel.Slot.vanillaOrCustom(slotId);
    }

    private UUID nextUuid() {
        Set<UUID> used = new HashSet<>(modifierEditor.getUsedUuids());
        for (EntryModel entry : getEntries()) {
            if (entry instanceof AttributeModifierEntryModel modifier && modifier.getUuid() != null) {
                used.add(modifier.getUuid());
            }
        }
        return ModifierValidator.generateUniqueUuid(used);
    }
}
