package com.github.franckyi.ibeeditor.common.item;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ModifierAdapter {
    private static final List<String> OPERATIONS = List.of("add_value", "add_multiplied_base", "add_multiplied_total");

    public static List<ModifierSnapshot> read(CompoundTag data) {
        return read(data, null, null);
    }

    public static List<ModifierSnapshot> read(CompoundTag data, ItemStack stack, HolderLookup.Provider registries) {
        var components = data.getCompoundOrEmpty("components");
        List<ModifierSnapshot> result = new ArrayList<>();
        for (var source : ModifierSource.values()) {
            Tag raw = components.get(source.getTagKey());
            if (raw == null && stack != null) {
                var type = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(Identifier.parse(source.getTagKey()));
                var component = type == null ? null : stack.getTyped(type);
                if (component != null) {
                    raw = component.encodeValue(registries.createSerializationContext(NbtOps.INSTANCE)).getOrThrow();
                }
            }
            if (source.isCurio() && raw instanceof CompoundTag wrapper) raw = wrapper.get("modifiers");
            if (!(raw instanceof ListTag list)) continue;
            int index = 0;
            for (Tag value : list) {
                var tag = (CompoundTag) value;
                String attribute = tag.getStringOr("type", "");
                String id = tag.getStringOr("id", "");
                String slot = tag.getStringOr("slot", source.isCurio() ? "" : "all");
                if (source.isCurio() && tag.get("slot") instanceof CompoundTag predicate) {
                    var ids = predicate.getListOrEmpty("id");
                    slot = ids.size() == 1 ? ids.getStringOr(0, "") : predicate.getStringOr("id", "");
                }
                if (source.isCurio() && tag.get("slot") instanceof ListTag ids && ids.size() == 1) slot = ids.getStringOr(0, "");
                if (!source.isCurio() && slot.equals("any")) slot = "all";
                int operation = OPERATIONS.indexOf(tag.getStringOr("operation", ""));
                // Only the legacy UI uses a UUID. Preserve the actual namespaced ID in the snapshot.
                UUID uiId = UUID.nameUUIDFromBytes(id.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                boolean editable = !id.isBlank() && !slot.isBlank() && operation >= 0 && !attribute.isBlank();
                result.add(new ModifierSnapshot(result.size(), source, index++, tag, attribute, slot, operation,
                        tag.getDoubleOr("amount", 0), uiId, editable));
            }
        }
        return List.copyOf(result);
    }

    public static boolean isSupportedList(CompoundTag data, ModifierSource source) {
        var raw = data.getCompoundOrEmpty("components").get(source.getTagKey());
        return raw == null || raw instanceof ListTag || (source.isCurio() && raw instanceof CompoundTag c && c.get("modifiers") instanceof ListTag);
    }

    public static CompoundTag updateTag(ModifierSnapshot snapshot, ModifierDraft draft, UUID ignored) {
        CompoundTag tag = snapshot.copyRawTag();
        writeFields(tag, draft, !snapshot.getResolvedSlot().equals(draft.slot()));
        return tag;
    }

    public static CompoundTag createTag(ModifierDraft draft, UUID uuid) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", "ibeeditor:" + uuid);
        writeFields(tag, draft, true);
        return tag;
    }

    private static void writeFields(CompoundTag tag, ModifierDraft draft, boolean changeSlot) {
        tag.putString("type", ModifierValidator.normalizeAttributeName(draft.attributeName()));
        tag.putDouble("amount", draft.amount());
        tag.putString("operation", OPERATIONS.get(draft.operation()));
        if (!changeSlot) return;
        if (draft.source().isCurio()) {
            var slot = tag.getCompoundOrEmpty("slot");
            slot.putString("id", draft.slot());
            tag.put("slot", slot);
        } else if ("all".equals(draft.slot())) tag.remove("slot");
        else tag.putString("slot", draft.slot());
    }

    public static void commit(CompoundTag data, Map<ModifierSource, ListTag> changes) {
        var components = data.getCompoundOrEmpty("components");
        changes.forEach((source, list) -> {
            String key = source.getTagKey();
            components.remove("!" + key);
            if (source.isCurio()) {
                var wrapper = components.getCompoundOrEmpty(key);
                wrapper.put("modifiers", list);
                components.put(key, wrapper);
            } else components.put(key, list);
        });
        data.put("components", components);
    }
}
