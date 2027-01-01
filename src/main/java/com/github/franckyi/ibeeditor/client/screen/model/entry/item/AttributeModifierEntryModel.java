package com.github.franckyi.ibeeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.StringProperty;
import com.github.franckyi.ibeeditor.client.screen.model.category.CategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.compat.CuriosCompat;
import com.github.franckyi.ibeeditor.common.item.ModifierDraft;
import com.github.franckyi.ibeeditor.common.item.ModifierSnapshot;
import com.github.franckyi.ibeeditor.common.item.ModifierSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class AttributeModifierEntryModel extends EntryModel {
    private final StringProperty attributeNameProperty;
    private final ObjectProperty<Slot> slotProperty;
    private final ObjectProperty<Operation> operationProperty;
    private final ObjectProperty<Double> amountProperty;
    private final List<Slot> availableSlots;
    private final ModifierSnapshot snapshot;
    private final UUID uuid;
    private String defaultAttributeName;
    private Slot defaultSlot;
    private Operation defaultOperation;
    private double defaultAmount;

    public AttributeModifierEntryModel(CategoryModel category, List<Slot> availableSlots, Slot defaultSlot, UUID uuid) {
        this(category, availableSlots, null, "", defaultSlot, Operation.ADD, 0, uuid);
    }

    public AttributeModifierEntryModel(CategoryModel category, List<Slot> availableSlots, ModifierSnapshot snapshot,
                                       String attributeName, Slot slot, Operation operation, double amount, UUID uuid) {
        super(category);
        this.availableSlots = List.copyOf(availableSlots);
        attributeNameProperty = StringProperty.create(attributeName);
        slotProperty = ObjectProperty.create(slot);
        operationProperty = ObjectProperty.create(operation);
        amountProperty = ObjectProperty.create(amount);
        this.snapshot = snapshot;
        this.uuid = uuid;
        defaultAttributeName = attributeName;
        defaultSlot = slot;
        defaultOperation = operationProperty.getValue();
        defaultAmount = amount;
    }

    public String getAttributeName() {
        return attributeNameProperty().getValue();
    }

    @Override
    public int getHeight() {
        return 50;
    }

    public StringProperty attributeNameProperty() {
        return attributeNameProperty;
    }

    public void setAttributeName(String value) {
        attributeNameProperty().setValue(value);
    }

    public Slot getSlot() {
        return slotProperty().getValue();
    }

    public ObjectProperty<Slot> slotProperty() {
        return slotProperty;
    }

    public void setSlot(Slot value) {
        slotProperty().setValue(value);
    }

    public Operation getOperation() {
        return operationProperty().getValue();
    }

    public ObjectProperty<Operation> operationProperty() {
        return operationProperty;
    }

    public void setOperation(Operation value) {
        operationProperty().setValue(value);
    }

    public double getAmount() {
        return amountProperty().getValue();
    }

    public ObjectProperty<Double> amountProperty() {
        return amountProperty;
    }

    public void setAmount(Double value) {
        amountProperty().setValue(value);
    }

    public List<Slot> getAvailableSlots() {
        return availableSlots;
    }

    public ModifierSnapshot getSnapshot() {
        return snapshot;
    }

    public UUID getUuid() {
        return uuid;
    }

    public boolean isEditable() {
        return snapshot == null || snapshot.isEditable();
    }

    public ModifierSource getModifierSource() {
        if (snapshot != null) {
            return snapshot.getSource();
        }
        return getSlot().isCurio() ? ModifierSource.CURIO_ATTRIBUTE_MODIFIERS : ModifierSource.ATTRIBUTE_MODIFIERS;
    }

    public ModifierDraft toDraft() {
        int snapshotId = snapshot == null ? -1 : snapshot.getId();
        return new ModifierDraft(snapshotId, getModifierSource(), getAttributeName(), getSlot().getValue(),
                getOperation().getValue(), getAmount(), uuid, isEditable());
    }

    @Override
    public void apply() {
        defaultAttributeName = getAttributeName();
        defaultSlot = getSlot();
        defaultOperation = getOperation();
        defaultAmount = getAmount();
    }

    @Override
    public void reset() {
        amountProperty().unbind();
        setAttributeName(defaultAttributeName);
        setSlot(defaultSlot);
        setOperation(defaultOperation);
        setAmount(defaultAmount);
    }

    @Override
    public Type getType() {
        return Type.ATTRIBUTE_MODIFIER;
    }

    public static final class Slot {
        public static final Slot MAINHAND = new Slot("mainhand", Component.translatable("ibeeditor.gui.mainhand"), false);
        public static final Slot OFFHAND = new Slot("offhand", Component.translatable("ibeeditor.gui.offhand"), false);
        public static final Slot FEET = new Slot("feet", Component.translatable("ibeeditor.gui.feet"), false);
        public static final Slot LEGS = new Slot("legs", Component.translatable("ibeeditor.gui.legs"), false);
        public static final Slot CHEST = new Slot("chest", Component.translatable("ibeeditor.gui.chest"), false);
        public static final Slot HEAD = new Slot("head", Component.translatable("ibeeditor.gui.head"), false);
        public static final Slot ALL = new Slot("all", Component.translatable("ibeeditor.gui.all"), false);
        private static final List<Slot> VANILLA_VALUES = List.of(
                MAINHAND, OFFHAND, FEET, LEGS, CHEST, HEAD, ALL,
                new Slot("hand", Component.translatable("ibeeditor.gui.hand"), false),
                new Slot("armor", Component.translatable("ibeeditor.gui.armor"), false),
                new Slot("body", Component.translatable("ibeeditor.gui.body"), false),
                new Slot("saddle", Component.translatable("ibeeditor.gui.saddle"), false)
        );

        private final String value;
        private final Component text;
        private final boolean curio;

        private Slot(String value, Component text, boolean curio) {
            this.value = value;
            this.text = text;
            this.curio = curio;
        }

        public static List<Slot> vanillaValues() {
            return VANILLA_VALUES;
        }

        public static Slot vanilla(String value) {
            return vanillaOrCustom(value);
        }

        public static Slot vanillaOrCustom(String value) {
            if (value == null || value.isBlank() || "all".equals(value)) {
                return ALL;
            }
            for (Slot slot : VANILLA_VALUES) {
                if (Objects.equals(slot.value, value)) {
                    return slot;
                }
            }
            return new Slot(value, Component.literal(value), false);
        }

        public static Slot curio(String value) {
            return curio(value, CuriosCompat.slotName(value));
        }

        public static Slot curio(String value, Component text) {
            return new Slot(value, text, true);
        }

        public String getValue() {
            return value;
        }

        public Component getText() {
            return text;
        }

        public boolean isCurio() {
            return curio;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Slot slot)) return false;
            return curio == slot.curio && Objects.equals(value, slot.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value, curio);
        }

        @Override
        public String toString() {
            return value;
        }
    }

    public enum Operation {
        ADD, MULTIPLY_BASE, MULTIPLY;

        private final MutableComponent text, tooltip;

        Operation() {
            text = ModTexts.attributeModifierOperationText(getValue());
            tooltip = ModTexts.attributeModifierOperationTooltip(getValue());
        }

        public static Operation from(int value) {
            for (Operation operation : values()) {
                if (operation.getValue() == value) {
                    return operation;
                }
            }
            return null;
        }

        public int getValue() {
            return ordinal();
        }

        public MutableComponent getText() {
            return text;
        }

        public MutableComponent getTooltip() {
            return tooltip;
        }

        @Override
        public String toString() {
            return name();
        }
    }
}
