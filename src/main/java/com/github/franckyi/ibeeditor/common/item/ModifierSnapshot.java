package com.github.franckyi.ibeeditor.common.item;

import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

public final class ModifierSnapshot {
    private final int id;
    private final ModifierSource source;
    private final int sourceIndex;
    private final CompoundTag rawTag;
    private final String attributeName;
    private final String slot;
    private final int operation;
    private final double amount;
    private final UUID uuid;
    private final boolean editable;

    public ModifierSnapshot(int id, ModifierSource source, int sourceIndex, CompoundTag rawTag, String attributeName,
                            String slot, int operation, double amount, UUID uuid, boolean editable) {
        this.id = id;
        this.source = source;
        this.sourceIndex = sourceIndex;
        this.rawTag = rawTag.copy();
        this.attributeName = attributeName == null ? "" : attributeName;
        this.slot = slot == null ? "" : slot;
        this.operation = operation;
        this.amount = amount;
        this.uuid = uuid;
        this.editable = editable;
    }

    public int getId() {
        return id;
    }

    public ModifierSource getSource() {
        return source;
    }

    public int getSourceIndex() {
        return sourceIndex;
    }

    public CompoundTag copyRawTag() {
        return rawTag.copy();
    }

    public String getAttributeName() {
        return attributeName;
    }

    public String getSlot() {
        return slot;
    }

    public String getResolvedSlot() {
        if (!slot.isEmpty()) {
            return slot;
        }
        return source.isCurio() ? "" : "all";
    }

    public int getOperation() {
        return operation;
    }

    public double getAmount() {
        return amount;
    }

    public UUID getUuid() {
        return uuid;
    }

    public boolean isEditable() {
        return editable;
    }
}
