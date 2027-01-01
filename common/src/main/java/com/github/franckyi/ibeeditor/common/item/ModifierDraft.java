package com.github.franckyi.ibeeditor.common.item;

import java.util.UUID;

public record ModifierDraft(int snapshotId, ModifierSource source, String attributeName, String slot,
                            int operation, double amount, UUID uuid, boolean editable) {
    public ModifierDraft {
        attributeName = attributeName == null ? "" : attributeName;
        slot = slot == null ? "" : slot;
    }

    public boolean isNew() {
        return snapshotId < 0;
    }

    public ModifierDraft withUuid(UUID newUuid) {
        return new ModifierDraft(snapshotId, source, attributeName, slot, operation, amount, newUuid, editable);
    }
}
