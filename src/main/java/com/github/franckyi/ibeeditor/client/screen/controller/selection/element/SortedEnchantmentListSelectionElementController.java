package com.github.franckyi.ibeeditor.client.screen.controller.selection.element;

import com.github.franckyi.ibeeditor.client.screen.model.selection.element.SortedEnchantmentListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.element.ItemListSelectionElementView;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.ChatFormatting;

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
        view.getIdLabel().setLabel(text(model.getId().toString()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        var supported = model.getEnchantment().definition().supportedItems();
        var summary = switch (supported.size()) {
            case 0 -> ModTexts.gui("no_supported_items");
            case 1 -> translated("ibeeditor.gui.applies_to", model.getItem().getHoverName());
            default -> translated("ibeeditor.gui.applies_to_many", model.getItem().getHoverName(), supported.size());
        };
        summary.withStyle(ChatFormatting.AQUA);
        var tooltip = text().append(view.getNameLabel().getLabel()).append("  ")
                .append(ModTexts.maxLevel(model.getMaxLevel()).withStyle(ChatFormatting.GRAY))
                .append("\n").append(view.getIdLabel().getLabel()).append("\n").append(summary);
        supported.unwrapKey().ifPresent(tag -> tooltip.append("\n").append(text("#" + tag.location()).withStyle(ChatFormatting.GRAY)));
        if (supported.size() > 1) {
            supported.stream().limit(5).forEach(item -> tooltip.append("\n").append(item.value().getDescription()));
            if (supported.size() > 5) tooltip.append("\n…");
        }
        view.setEnchantmentDetails(translated("ibeeditor.gui.max_level_short", model.getMaxLevel()).withStyle(ChatFormatting.GRAY),
                summary, tooltip);
    }
}
