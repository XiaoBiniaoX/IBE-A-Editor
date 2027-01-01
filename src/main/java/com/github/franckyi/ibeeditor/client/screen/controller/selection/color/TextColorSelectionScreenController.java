package com.github.franckyi.ibeeditor.client.screen.controller.selection.color;

import com.github.franckyi.ibeeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.color.TextColorSelectionScreenView;
import net.minecraft.util.text.TextFormatting;

import static com.github.franckyi.guapi.api.GuapiHelper.translated;

public class TextColorSelectionScreenController extends ColorSelectionScreenController<TextColorSelectionScreenView> {
    public TextColorSelectionScreenController(ColorSelectionScreenModel model, TextColorSelectionScreenView view) {
        super(model, view);
    }

    @Override
    protected void updateExample() {
        super.updateExample();
        com.github.franckyi.guapi.api.Component sample = translated("ibeeditor.gui.color_sample");
        com.github.franckyi.guapi.api.Component text = sample.copy().append(" ")
                .append(sample.copy().withStyle(TextFormatting.BOLD)).append(" ")
                .append(sample.withStyle(TextFormatting.ITALIC));
        text.withStyle(model.getHexValue());
        view.getExampleLabel().setLabel(text);
        view.getExampleLabel().getTooltip().setAll(text);
    }
}
