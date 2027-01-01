package com.github.franckyi.ibeeditor.common.item;

import net.minecraft.nbt.*;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ModifierAdapter {
    private static final String ITEM_TAG_KEY = "tag";

    private ModifierAdapter() {
    }

    public static List<ModifierSnapshot> read(NBTTagCompound itemData, ItemStack itemStack) {
        return read(materializeDefaults(itemData, itemStack));
    }

    public static List<ModifierSnapshot> read(NBTTagCompound itemData) {
        NBTTagCompound itemTag = getItemTag(itemData);
        if (itemTag == null) {
            return java.util.Collections.emptyList();
        }
        List<ModifierSnapshot> snapshots = new ArrayList<>();
        int nextId = 0;
        for (ModifierSource source : ModifierSource.values()) {
            int sourceIndex = 0;
            NBTBase raw = itemTag.getTag(source.getTagKey());
            if (!(raw instanceof NBTTagList) || ((NBTTagList) raw).getTagType() != 10) {
                continue;
            }
            NBTTagList list = (NBTTagList) raw;
            for (int i = 0; i < list.tagCount(); i++) {
                snapshots.add(createSnapshot(nextId++, source, sourceIndex++, list.getCompoundTagAt(i)));
            }
        }
        return java.util.Collections.unmodifiableList(snapshots);
    }

    public static boolean isSupportedList(NBTTagCompound itemData, ModifierSource source) {
        NBTTagCompound itemTag = getItemTag(itemData);
        if (itemTag == null || !itemTag.hasKey(source.getTagKey())) {
            return true;
        }
        NBTBase raw = itemTag.getTag(source.getTagKey());
        if (!(raw instanceof NBTTagList)) {
            return false;
        }
        return raw.isEmpty() || ((NBTTagList) raw).getTagType() == 10;
    }

    public static NBTTagCompound updateTag(ModifierSnapshot snapshot, ModifierDraft draft, UUID resolvedUuid) {
        NBTTagCompound updated = snapshot.copyRawTag();
        String oldAttribute = ModifierValidator.normalizeAttributeName(snapshot.getAttributeName());
        String newAttribute = ModifierValidator.normalizeAttributeName(draft.attributeName());
        if (!oldAttribute.equals(newAttribute)) {
            updated.setString("AttributeName", newAttribute);
        }
        if (Double.compare(snapshot.getAmount(), draft.amount()) != 0) {
            updated.setDouble("Amount", draft.amount());
        }
        if (snapshot.getOperation() != draft.operation()) {
            updated.setInteger("Operation", draft.operation());
        }
        if (!snapshot.getResolvedSlot().equals(draft.slot())) {
            if ("all".equals(draft.slot())) {
                updated.removeTag("Slot");
            } else {
                updated.setString("Slot", draft.slot());
            }
        }
        if (resolvedUuid != null && !resolvedUuid.equals(snapshot.getUuid())) {
            updated.setUniqueId("UUID", resolvedUuid);
        }
        return updated;
    }

    public static NBTTagCompound createTag(ModifierDraft draft, UUID uuid) {
        NBTTagCompound tag = new NBTTagCompound();
        String attributeName = ModifierValidator.normalizeAttributeName(draft.attributeName());
        tag.setString("AttributeName", attributeName);
        tag.setString("Name", attributeName);
        tag.setDouble("Amount", draft.amount());
        tag.setInteger("Operation", draft.operation());
        tag.setUniqueId("UUID", uuid);
        if (!"all".equals(draft.slot())) {
            tag.setString("Slot", draft.slot());
        }
        return tag;
    }

    public static void commit(NBTTagCompound itemData, Map<ModifierSource, NBTTagList> changedLists) {
        for (Map.Entry<ModifierSource, NBTTagList> entry : changedLists.entrySet()) {
            NBTTagCompound itemTag = getItemTag(itemData);
            if (itemTag == null) {
                itemTag = new NBTTagCompound();
                itemData.setTag(ITEM_TAG_KEY, itemTag);
            }
            // Keep an empty list so vanilla fallback defaults stay suppressed.
            itemTag.setTag(entry.getKey().getTagKey(), entry.getValue());
        }
    }

    private static NBTTagCompound materializeDefaults(NBTTagCompound itemData, ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty() || !needsDefaultModifiers(itemData)) {
            return itemData;
        }
        NBTTagCompound copy = itemData == null ? new NBTTagCompound() : itemData.copy();
        NBTTagCompound itemTag = copy.hasKey(ITEM_TAG_KEY, 10)
                ? copy.getCompoundTag(ITEM_TAG_KEY) : new NBTTagCompound();
        if (!copy.hasKey(ITEM_TAG_KEY, 10)) {
            copy.setTag(ITEM_TAG_KEY, itemTag);
        }
        itemTag.setTag(ModifierSource.ATTRIBUTE_MODIFIERS.getTagKey(), readDefaultAttributeModifiers(itemStack));
        return copy;
    }

    private static boolean needsDefaultModifiers(NBTTagCompound itemData) {
        NBTTagCompound itemTag = getItemTag(itemData);
        // Mirrors ItemStack#getAttributeModifiers: a list tag, even when empty, replaces the item defaults.
        return itemTag == null
                || !itemTag.hasKey(ModifierSource.ATTRIBUTE_MODIFIERS.getTagKey(), 9);
    }

    private static NBTTagList readDefaultAttributeModifiers(ItemStack itemStack) {
        NBTTagList list = new NBTTagList();
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            for (Map.Entry<String, AttributeModifier> entry : itemStack.getAttributeModifiers(slot).entries()) {
                NBTTagCompound tag = SharedMonsterAttributes.writeAttributeModifierToNBT(entry.getValue());
                tag.setString("AttributeName", entry.getKey());
                tag.setString("Slot", slot.getName());
                list.appendTag(tag);
            }
        }
        return list;
    }

    private static NBTTagCompound getItemTag(NBTTagCompound itemData) {
        return itemData != null && itemData.hasKey(ITEM_TAG_KEY, 10)
                ? itemData.getCompoundTag(ITEM_TAG_KEY) : null;
    }

    private static ModifierSnapshot createSnapshot(int id, ModifierSource source, int sourceIndex, NBTTagCompound raw) {
        String attributeName = raw.hasKey("AttributeName", 8) ? raw.getString("AttributeName") : "";
        String slot = raw.hasKey("Slot", 8) ? raw.getString("Slot") : "";
        int operation = raw.hasKey("Operation", 3) ? raw.getInteger("Operation") : 0;
        double amount = raw.hasKey("Amount", 99) ? raw.getDouble("Amount") : 0.0;
        UUID uuid = raw.hasUniqueId("UUID") ? raw.getUniqueId("UUID") : null;
        boolean editable = ModifierValidator.isValidAttributeName(attributeName)
                && raw.hasKey("Amount", 99) && ModifierValidator.isValidAmount(amount)
                && raw.hasKey("Operation", 3) && ModifierValidator.isValidOperation(operation)
                && (!raw.hasKey("Slot") || raw.hasKey("Slot", 8))
                && ModifierValidator.isValidUuid(uuid);
        return new ModifierSnapshot(id, source, sourceIndex, raw, attributeName, slot, operation, amount, uuid, editable);
    }
}
