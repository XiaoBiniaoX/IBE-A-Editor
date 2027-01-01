package com.github.franckyi.ibeeditor.client.screen.controller.selection.element;

import com.github.franckyi.ibeeditor.client.screen.model.selection.element.SortedEnchantmentListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.element.ItemListSelectionElementView;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class SortedEnchantmentListSelectionElementController extends ItemListSelectionElementController<SortedEnchantmentListSelectionElementModel, ItemListSelectionElementView> {
    public SortedEnchantmentListSelectionElementController(SortedEnchantmentListSelectionElementModel model, ItemListSelectionElementView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        var label = view.getNameLabel();
        var name = label.getLabel().copy();
        if (model.isCurse()) {
            name.withStyle(ChatFormatting.RED);
        } else if (model.canApply()) {
            name.withStyle(ChatFormatting.GREEN);
        }
        var level = ModTexts.maxLevel(model.getMaxLevel()).withStyle(ChatFormatting.GRAY);
        var full = text("").append(name).append("  ").append(level);
        label.setLabel(full);
        label.widthProperty().addListener(width -> {
            var font = Minecraft.getInstance().font;
            if (font.width(full) <= width) {
                label.setLabel(full);
                label.getTooltip().clear();
                return;
            }
            var suffix = text("  ").append(translated("ibeeditor.gui.max_level_short", model.getMaxLevel())).withStyle(ChatFormatting.GRAY);
            int available = width - font.width(suffix);
            var title = name;
            if (font.width(name) > available) {
                var dots = text("…").setStyle(name.getStyle());
                var prefix = font.substrByWidth(name, Math.max(0, available - font.width(dots)));
                title = text(prefix.getString()).setStyle(name.getStyle()).append(dots);
            }
            label.setLabel(text("").append(title).append(suffix));
            label.getTooltip().setAll(name, level);
        });
    }
}
