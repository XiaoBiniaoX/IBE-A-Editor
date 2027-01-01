package com.github.franckyi.ibeeditor.common.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ModifierAdapter {
    private static final String ITEM_TAG_KEY = "tag";

    private ModifierAdapter() {
    }

    public static List<ModifierSnapshot> read(CompoundTag itemData, ItemStack itemStack) {
        return read(materializeDefaults(itemData, itemStack));
    }

    public static List<ModifierSnapshot> read(CompoundTag itemData) {
        CompoundTag itemTag = getItemTag(itemData);
        if (itemTag == null) {
            return List.of();
        }
        List<ModifierSnapshot> snapshots = new ArrayList<>();
        int nextId = 0;
        for (ModifierSource source : ModifierSource.values()) {
            int sourceIndex = 0;
            Tag raw = itemTag.get(source.getTagKey());
            if (!(raw instanceof ListTag list) || list.isEmpty() || list.getElementType() != Tag.TAG_COMPOUND) {
                continue;
            }
            for (int i = 0; i < list.size(); i++) {
                snapshots.add(createSnapshot(nextId++, source, sourceIndex++, list.getCompound(i)));
            }
        }
        return List.copyOf(snapshots);
    }

    public static boolean isSupportedList(CompoundTag itemData, ModifierSource source) {
        CompoundTag itemTag = getItemTag(itemData);
        if (itemTag == null || !itemTag.contains(source.getTagKey())) {
            return true;
        }
        Tag raw = itemTag.get(source.getTagKey());
        if (!(raw instanceof ListTag list)) {
            return false;
        }
        return list.isEmpty() || list.getElementType() == Tag.TAG_COMPOUND;
    }

    public static CompoundTag updateTag(ModifierSnapshot snapshot, ModifierDraft draft, UUID resolvedUuid) {
        CompoundTag updated = snapshot.copyRawTag();
        String oldAttribute = ModifierValidator.normalizeAttributeName(snapshot.getAttributeName());
        String newAttribute = ModifierValidator.normalizeAttributeName(draft.attributeName());
        if (!oldAttribute.equals(newAttribute)) {
            updated.putString("AttributeName", newAttribute);
        }
        if (Double.compare(snapshot.getAmount(), draft.amount()) != 0) {
            updated.putDouble("Amount", draft.amount());
        }
        if (snapshot.getOperation() != draft.operation()) {
            updated.putInt("Operation", draft.operation());
        }
        if (!snapshot.getResolvedSlot().equals(draft.slot())) {
            if (snapshot.getSource().isCurio()) {
                updated.putString("Slot", draft.slot());
            } else if ("all".equals(draft.slot())) {
                updated.remove("Slot");
            } else {
                updated.putString("Slot", draft.slot());
            }
        }
        if (resolvedUuid != null && !resolvedUuid.equals(snapshot.getUuid())) {
            updated.putUUID("UUID", resolvedUuid);
        }
        return updated;
    }

    public static CompoundTag createTag(ModifierDraft draft, UUID uuid) {
        CompoundTag tag = new CompoundTag();
        String attributeName = ModifierValidator.normalizeAttributeName(draft.attributeName());
        tag.putString("AttributeName", attributeName);
        tag.putString("Name", attributeName);
        tag.putDouble("Amount", draft.amount());
        tag.putInt("Operation", draft.operation());
        tag.putUUID("UUID", uuid);
        if (draft.source().isCurio() || !"all".equals(draft.slot())) {
            tag.putString("Slot", draft.slot());
        }
        return tag;
    }

    public static void commit(CompoundTag itemData, Map<ModifierSource, ListTag> changedLists) {
        for (Map.Entry<ModifierSource, ListTag> entry : changedLists.entrySet()) {
            CompoundTag itemTag = getItemTag(itemData);
            if (itemTag == null) {
                itemTag = new CompoundTag();
                itemData.put(ITEM_TAG_KEY, itemTag);
            }
            // Keep an empty list so vanilla/Curios fallback defaults stay suppressed.
            itemTag.put(entry.getKey().getTagKey(), entry.getValue());
        }
    }

    public static CompoundTag materializeDefaults(CompoundTag itemData, ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return itemData;
        }
        CompoundTag itemTag = getItemTag(itemData);
        Tag raw = itemTag == null ? null : itemTag.get(ModifierSource.ATTRIBUTE_MODIFIERS.getTagKey());
        ListTag customModifiers = raw instanceof ListTag list && !list.isEmpty()
                && list.getElementType() == Tag.TAG_COMPOUND ? list : null;
        if (!needsDefaultModifiers(itemData) && customModifiers == null) {
            return itemData;
        }
        CompoundTag copy = itemData == null ? new CompoundTag() : itemData.copy();
        CompoundTag copiedItemTag = copy.contains(ITEM_TAG_KEY, Tag.TAG_COMPOUND)
                ? copy.getCompound(ITEM_TAG_KEY) : new CompoundTag();
        if (!copy.contains(ITEM_TAG_KEY, Tag.TAG_COMPOUND)) {
            copy.put(ITEM_TAG_KEY, copiedItemTag);
        }
        ListTag modifiers = readDefaultAttributeModifiers(itemStack);
        if (customModifiers != null) {
            for (int i = 0; i < customModifiers.size(); i++) {
                modifiers.add(customModifiers.getCompound(i).copy());
            }
        }
        copiedItemTag.put(ModifierSource.ATTRIBUTE_MODIFIERS.getTagKey(), modifiers);
        return copy;
    }

    private static boolean needsDefaultModifiers(CompoundTag itemData) {
        CompoundTag itemTag = getItemTag(itemData);
        // Mirrors ItemStack#getAttributeModifiers: a list tag, even when empty, replaces the item defaults.
        return itemTag == null
                || !itemTag.contains(ModifierSource.ATTRIBUTE_MODIFIERS.getTagKey(), Tag.TAG_LIST);
    }

    private static ListTag readDefaultAttributeModifiers(ItemStack itemStack) {
        ListTag list = new ListTag();
        ItemAttributeModifiers modifiers = itemStack.getItem().getDefaultAttributeModifiers();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
                if (!entry.slot().test(slot)) {
                    continue;
                }
                Attribute attribute = entry.attribute().value();
                AttributeModifier modifier = entry.modifier();
                ResourceLocation attributeId = attribute == null ? null : BuiltInRegistries.ATTRIBUTE.getKey(attribute);
                if (attributeId == null || modifier == null) {
                    continue;
                }
                CompoundTag tag = new CompoundTag();
                tag.putString("AttributeName", attributeId.toString());
                tag.putString("Name", modifier.id().toString());
                tag.putDouble("Amount", modifier.amount());
                tag.putInt("Operation", modifier.operation().ordinal());
                tag.putUUID("UUID", UUID.nameUUIDFromBytes((modifier.id() + ":" + slot.getName()).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
                tag.putString("Slot", slot.getName());
                list.add(tag);
            }
        }
        return list;
    }

    private static CompoundTag getItemTag(CompoundTag itemData) {
        return itemData != null && itemData.contains(ITEM_TAG_KEY, Tag.TAG_COMPOUND)
                ? itemData.getCompound(ITEM_TAG_KEY) : null;
    }

    private static ModifierSnapshot createSnapshot(int id, ModifierSource source, int sourceIndex, CompoundTag raw) {
        String attributeName = raw.contains("AttributeName", Tag.TAG_STRING) ? raw.getString("AttributeName") : "";
        String slot = raw.contains("Slot", Tag.TAG_STRING) ? raw.getString("Slot") : "";
        int operation = raw.contains("Operation", Tag.TAG_INT) ? raw.getInt("Operation") : 0;
        double amount = isNumeric(raw.getTagType("Amount")) ? raw.getDouble("Amount") : 0.0;
        UUID uuid = raw.contains("UUID") ? NbtUtils.loadUUID(raw.get("UUID")) : null;
        boolean slotTypeValid = !raw.contains("Slot") || raw.contains("Slot", Tag.TAG_STRING);
        boolean uuidTypeValid = !raw.contains("UUID")
                || (raw.contains("UUID", Tag.TAG_INT_ARRAY) && ModifierValidator.isValidUuid(uuid));
        boolean editable = ModifierValidator.isValidAttributeName(attributeName)
                && raw.contains("Amount")
                && isNumeric(raw.getTagType("Amount"))
                && ModifierValidator.isValidAmount(amount)
                && raw.contains("Operation", Tag.TAG_INT)
                && ModifierValidator.isValidOperation(operation)
                && slotTypeValid
                && ModifierValidator.isValidSlot(source, source.isCurio() ? slot : "all")
                && uuidTypeValid;
        return new ModifierSnapshot(id, source, sourceIndex, raw, attributeName, slot, operation, amount, uuid, editable);
    }

    private static boolean isNumeric(int tagType) {
        return tagType == Tag.TAG_BYTE || tagType == Tag.TAG_SHORT || tagType == Tag.TAG_INT
                || tagType == Tag.TAG_LONG || tagType == Tag.TAG_FLOAT || tagType == Tag.TAG_DOUBLE;
    }
}
