package com.github.franckyi.ibeeditor.client.screen.controller.selection.element;

import com.github.franckyi.ibeeditor.client.screen.model.selection.element.SortedEnchantmentListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.element.ItemListSelectionElementView;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class SortedEnchantmentListSelectionElementController extends ItemListSelectionElementController<SortedEnchantmentListSelectionElementModel, ItemListSelectionElementView> {
    public SortedEnchantmentListSelectionElementController(SortedEnchantmentListSelectionElementModel model, ItemListSelectionElementView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        if (model.isCurse()) {
            view.getNameLabel().setLabel(view.getNameLabel().getLabel().copy().withStyle(ChatFormatting.RED));
        } else if (model.canApply()) {
            view.getNameLabel().setLabel(view.getNameLabel().getLabel().copy().withStyle(ChatFormatting.GREEN));
        }
        view.getNameLabel().setLabel(view.getNameLabel().getLabel().copy()
                .append(text("  "))
                .append(ModTexts.maxLevel(model.getMaxLevel()).withStyle(ChatFormatting.GRAY)));

        var tooltip = new ArrayList<Component>();
        tooltip.add(view.getNameLabel().getLabel());
        tooltip.add(view.getIdLabel().getLabel().copy().withStyle(ChatFormatting.GRAY));
        tooltip.add(model.canApply() ? ModTexts.gui("enchantment.applicable").withStyle(ChatFormatting.GREEN)
                : ModTexts.gui("enchantment.inapplicable").withStyle(ChatFormatting.RED));
        if (!model.getExamples().isEmpty()) {
            tooltip.add(ModTexts.gui("enchantment.examples").withStyle(ChatFormatting.GOLD));
            for (var stack : model.getExamples()) tooltip.add(text("  ").append(stack.getHoverName()));
        }
        view.getItemView().getTooltip().setAll(tooltip);
        view.getNameLabel().getTooltip().setAll(tooltip);
        view.getIdLabel().getTooltip().setAll(tooltip);
    }
}
