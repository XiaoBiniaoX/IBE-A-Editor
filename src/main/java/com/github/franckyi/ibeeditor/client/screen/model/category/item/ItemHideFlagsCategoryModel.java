package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import net.minecraft.core.component.DataComponents;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.HideFlagEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;

public class ItemHideFlagsCategoryModel extends ItemEditorCategoryModel {
    private net.minecraft.world.item.component.TooltipDisplay display;

    public ItemHideFlagsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.HIDE_FLAGS, editor);
    }

    @Override
    protected void setupEntries() {
        display = stack().getOrDefault(DataComponents.TOOLTIP_DISPLAY, net.minecraft.world.item.component.TooltipDisplay.DEFAULT);
        for (HideFlag flag : HideFlag.values()) {
            boolean initial = display.hiddenComponents().contains(flag.type);
            getEntries().add(new HideFlagEntryModel(this, flag, initial, value -> {
                if (value != display.hiddenComponents().contains(flag.type)) display = display.withHidden(flag.type, value);
            }));
        }
    }

    @Override
    public void apply() {
        super.apply();
        if (!display.equals(stack().getOrDefault(DataComponents.TOOLTIP_DISPLAY, net.minecraft.world.item.component.TooltipDisplay.DEFAULT))) {
            write(DataComponents.TOOLTIP_DISPLAY, com.github.franckyi.ibeeditor.client.EditorData.encode(net.minecraft.world.item.component.TooltipDisplay.CODEC, display));
        }
    }

    public enum HideFlag {
        ENCHANTMENTS(DataComponents.ENCHANTMENTS), ATTRIBUTE_MODIFIERS(DataComponents.ATTRIBUTE_MODIFIERS),
        UNBREAKABLE(DataComponents.UNBREAKABLE), CAN_DESTROY(DataComponents.CAN_BREAK),
        CAN_PLACE_ON(DataComponents.CAN_PLACE_ON), OTHER(DataComponents.POTION_CONTENTS),
        DYED(DataComponents.DYED_COLOR), ARMOR_TRIMS(DataComponents.TRIM);

        final net.minecraft.core.component.DataComponentType<?> type;

        HideFlag(net.minecraft.core.component.DataComponentType<?> type) {
            this.type = type;
        }

        public MutableComponent getName() {
            return ModTexts.gui(name().toLowerCase(Locale.ROOT));
        }

        public int getValue() {
            return (int) Math.pow(2, ordinal());
        }
    }
}
