package com.github.franckyi.ibeeditor.common.item;

import net.minecraft.util.text.TextComponentTranslation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ModifierValidator {
    private ModifierValidator() {
    }

    public static String normalizeAttributeName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return trimmed;
    }

    public static boolean isValidAttributeName(String name) {
        String normalized = normalizeAttributeName(name);
        if (normalized.isEmpty()) {
            return false;
        }
        return !normalized.contains(" ");
    }

    public static boolean isValidAmount(double amount) {
        return Double.isFinite(amount);
    }

    public static boolean isValidOperation(int operation) {
        return operation >= 0 && operation <= 2;
    }

    public static boolean isValidSlot(ModifierSource source, String slot) {
        return slot != null && !slot.trim().isEmpty();
    }

    public static boolean isValidUuid(UUID uuid) {
        return uuid != null && (uuid.getMostSignificantBits() != 0L || uuid.getLeastSignificantBits() != 0L);
    }

    public static UUID generateUniqueUuid(Collection<UUID> usedUuids) {
        Set<UUID> used = new HashSet<>(usedUuids);
        UUID uuid;
        do {
            uuid = UUID.randomUUID();
        } while (!isValidUuid(uuid) || used.contains(uuid));
        return uuid;
    }

    public static List<String> validateDraft(ModifierDraft draft, UUID resolvedUuid) {
        return validateDraft(draft, resolvedUuid, true);
    }

    public static List<String> validateDraft(ModifierDraft draft, UUID resolvedUuid, boolean uuidRequired) {
        List<String> errors = new ArrayList<>();
        if (!isValidAttributeName(draft.attributeName())) {
            errors.add(new TextComponentTranslation("ibeeditor.message.modifier.invalid_attribute", draft.attributeName()).getUnformattedText());
        }
        if (!isValidAmount(draft.amount())) {
            errors.add(new TextComponentTranslation("ibeeditor.message.modifier.invalid_amount", draft.amount()).getUnformattedText());
        }
        if (!isValidOperation(draft.operation())) {
            errors.add(new TextComponentTranslation("ibeeditor.message.modifier.invalid_operation", draft.operation()).getUnformattedText());
        }
        if (!isValidSlot(draft.source(), draft.slot())) {
            errors.add(new TextComponentTranslation("ibeeditor.message.modifier.invalid_slot", draft.slot()).getUnformattedText());
        }
        if (uuidRequired && !isValidUuid(resolvedUuid)) {
            errors.add(new TextComponentTranslation("ibeeditor.message.modifier.invalid_uuid").getUnformattedText());
        }
        return errors;
    }
}
