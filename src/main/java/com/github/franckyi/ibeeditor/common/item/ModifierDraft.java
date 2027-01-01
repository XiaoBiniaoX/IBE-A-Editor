package com.github.franckyi.ibeeditor.common.item;

import java.util.UUID;

public final class ModifierDraft {
    private final int snapshotId;
    private final ModifierSource source;
    private final String attributeName;
    private final String slot;
    private final int operation;
    private final double amount;
    private final UUID uuid;
    private final boolean editable;

    public ModifierDraft(int snapshotId, ModifierSource source, String attributeName, String slot,
                            int operation, double amount, UUID uuid, boolean editable) {
        attributeName = attributeName == null ? "" : attributeName;
        slot = slot == null ? "" : slot;
        this.snapshotId = snapshotId;
        this.source = source;
        this.attributeName = attributeName;
        this.slot = slot;
        this.operation = operation;
        this.amount = amount;
        this.uuid = uuid;
        this.editable = editable;
    }

    public int snapshotId() { return snapshotId; }
    public ModifierSource source() { return source; }
    public String attributeName() { return attributeName; }
    public String slot() { return slot; }
    public int operation() { return operation; }
    public double amount() { return amount; }
    public UUID uuid() { return uuid; }
    public boolean editable() { return editable; }

    public boolean isNew() {
        return snapshotId < 0;
    }

    public ModifierDraft withUuid(UUID newUuid) {
        return new ModifierDraft(snapshotId, source, attributeName, slot, operation, amount, newUuid, editable);
    }
}
