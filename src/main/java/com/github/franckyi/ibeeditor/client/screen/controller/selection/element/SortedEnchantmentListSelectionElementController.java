package com.github.franckyi.ibeeditor.client.screen.controller.selection.element;

import com.github.franckyi.ibeeditor.client.screen.model.selection.element.SortedEnchantmentListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.element.ItemListSelectionElementView;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.util.text.TextFormatting;
import com.github.franckyi.guapi.api.Component;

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
            view.getNameLabel().setLabel(view.getNameLabel().getLabel().copy().withStyle(TextFormatting.RED));
        } else if (model.canApply()) {
            view.getNameLabel().setLabel(view.getNameLabel().getLabel().copy().withStyle(TextFormatting.GREEN));
        }
        view.getNameLabel().setLabel(view.getNameLabel().getLabel().copy()
                .append(text("  "))
                .append(ModTexts.maxLevel(model.getMaxLevel()).withStyle(TextFormatting.GRAY)));

        java.util.List<Component> tooltip = new ArrayList<Component>();
        tooltip.add(view.getNameLabel().getLabel());
        tooltip.add(view.getIdLabel().getLabel().copy().withStyle(TextFormatting.GRAY));
        tooltip.add(model.canApply() ? ModTexts.gui("enchantment.applicable").withStyle(TextFormatting.GREEN)
                : ModTexts.gui("enchantment.inapplicable").withStyle(TextFormatting.RED));
        if (!model.getExamples().isEmpty()) {
            tooltip.add(ModTexts.gui("enchantment.examples").withStyle(TextFormatting.GOLD));
            for (net.minecraft.item.ItemStack stack : model.getExamples()) tooltip.add(text("  ").append(stack.getDisplayName()));
        }
        view.getItemView().getTooltip().setAll(tooltip);
        view.getNameLabel().getTooltip().setAll(tooltip);
        view.getIdLabel().getTooltip().setAll(tooltip);
    }
}
