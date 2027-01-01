package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.HideFlagEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.util.Unit;


import java.util.Arrays;
import java.util.Locale;

public class ItemHideFlagsCategoryModel extends ItemEditorCategoryModel {
    private int newHideFlags;

    public ItemHideFlagsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.HIDE_FLAGS, editor);
    }

    @Override
    protected void setupEntries() {
        Arrays.stream(HideFlag.values())
                .map(flag -> new HideFlagEntryModel(this, flag, isHidden(flag), value -> setFlag(flag, value)))
                .forEach(getEntries()::add);
    }

    @Override
    public void apply() {
        newHideFlags = 0;
        super.apply();
        setTooltip(DataComponents.ENCHANTMENTS, HideFlag.ENCHANTMENTS);
        setTooltip(DataComponents.ATTRIBUTE_MODIFIERS, HideFlag.ATTRIBUTE_MODIFIERS);
        setTooltip(DataComponents.UNBREAKABLE, HideFlag.UNBREAKABLE);
        setTooltip(DataComponents.CAN_BREAK, HideFlag.CAN_DESTROY);
        setTooltip(DataComponents.CAN_PLACE_ON, HideFlag.CAN_PLACE_ON);
        setTooltip(DataComponents.DYED_COLOR, HideFlag.DYED);
        setTooltip(DataComponents.TRIM, HideFlag.ARMOR_TRIMS);
        if (isFlagHidden(HideFlag.OTHER)) {
            getStack().set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
        } else {
            getStack().remove(DataComponents.HIDE_ADDITIONAL_TOOLTIP);
        }
    }

    private boolean isHidden(HideFlag flag) {
        return switch (flag) {
            case ENCHANTMENTS -> !getStack().getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
                    .equals(getStack().getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).withTooltip(true));
            case ATTRIBUTE_MODIFIERS -> !getStack().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).showInTooltip();
            case UNBREAKABLE -> { Unbreakable value = getStack().get(DataComponents.UNBREAKABLE); yield value != null && !value.showInTooltip(); }
            case CAN_DESTROY -> { var value = getStack().get(DataComponents.CAN_BREAK); yield value != null && !value.showInTooltip(); }
            case CAN_PLACE_ON -> { var value = getStack().get(DataComponents.CAN_PLACE_ON); yield value != null && !value.showInTooltip(); }
            case OTHER -> getStack().has(DataComponents.HIDE_ADDITIONAL_TOOLTIP);
            case DYED -> { DyedItemColor value = getStack().get(DataComponents.DYED_COLOR); yield value != null && !value.showInTooltip(); }
            case ARMOR_TRIMS -> { var value = getStack().get(DataComponents.TRIM); yield value != null && !value.equals(value.withTooltip(true)); }
        };
    }

    private boolean isFlagHidden(HideFlag flag) {
        return (newHideFlags & flag.getValue()) != 0;
    }

    private <T> void setTooltip(DataComponentType<T> type, HideFlag flag) {
        // Component-specific withTooltip methods take the inverse of HideFlags.
        T value = getStack().get(type);
        if (value != null) {
            getStack().set(type, withTooltip(value, !isFlagHidden(flag)));
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T withTooltip(T value, boolean visible) {
        if (value instanceof ItemEnchantments enchantments) return (T) enchantments.withTooltip(visible);
        if (value instanceof ItemAttributeModifiers modifiers) return (T) modifiers.withTooltip(visible);
        if (value instanceof Unbreakable unbreakable) return (T) unbreakable.withTooltip(visible);
        if (value instanceof net.minecraft.world.item.AdventureModePredicate predicate) return (T) predicate.withTooltip(visible);
        if (value instanceof DyedItemColor color) return (T) color.withTooltip(visible);
        if (value instanceof net.minecraft.world.item.armortrim.ArmorTrim trim) return (T) trim.withTooltip(visible);
        return value;
    }

    private void setFlag(HideFlag flag, boolean value) {
        if (value) {
            newHideFlags += flag.getValue();
        }
    }

    public enum HideFlag {
        ENCHANTMENTS, ATTRIBUTE_MODIFIERS, UNBREAKABLE, CAN_DESTROY, CAN_PLACE_ON, OTHER, DYED, ARMOR_TRIMS;

        public MutableComponent getName() {
            return ModTexts.gui(name().toLowerCase(Locale.ROOT));
        }

        public int getValue() {
            return (int) Math.pow(2, ordinal());
        }
    }
}
