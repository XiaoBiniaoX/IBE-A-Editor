package com.github.franckyi.ibeeditor.client.screen.view;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextArea;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.node.VBox;
import com.github.franckyi.ibeeditor.client.screen.view.component.TextFormattingToolbar;
import com.github.franckyi.ibeeditor.client.screen.view.component.TooltipPreviewView;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class TooltipEditorView extends ScreenView {
    private TextField nameField;
    private TextArea loreField;
    private TooltipPreviewView tooltipPreview;
    private TextFormattingToolbar formattingToolbar;

    @Override
    protected MutableComponent getHeaderLabelText() {
        return ModTexts.TOOLTIP_EDITOR;
    }

    @Override
    protected Node createButtonBar() {
        Node result = super.createButtonBar();
        formattingToolbar = new TextFormattingToolbar();
        buttonBarRight.getChildren().add(0, formattingToolbar.getRoot());
        return result;
    }

    @Override
    protected Node createEditor() {
        return hBox(editor -> {
            editor.add(vBox(preview -> {
                preview.add(label(ModTexts.title(ModTexts.TOOLTIP_PREVIEW.copy())).textAlign(CENTER_LEFT));
                preview.add(tooltipPreview = new TooltipPreviewView(), 1);
                preview.setBackgroundColor(Color.fromRGBA(0, 0, 0, 0.65));
                preview.padding(10).spacing(6).fillWidth();
            }), 2);
            editor.add(vBox(content -> {
                content.add(label(ModTexts.CUSTOM_NAME).textAlign(CENTER_LEFT));
                content.add(nameField = textField().prefHeight(20).placeholder(ModTexts.CUSTOM_NAME));
                content.add(label(ModTexts.TOOLTIPS).textAlign(CENTER_LEFT));
                content.add(loreField = textArea().placeholder(ModTexts.TOOLTIP_LORE_PLACEHOLDER), 1);
                content.add(label(ModTexts.TOOLTIP_ENTER_HINT).textAlign(CENTER_LEFT));
                content.spacing(5).fillWidth();
            }), 3);
            editor.spacing(10).fillHeight();
        });
    }

    public TextField getNameField() {
        return nameField;
    }

    public TextArea getLoreField() {
        return loreField;
    }

    public TooltipPreviewView getTooltipPreview() {
        return tooltipPreview;
    }

    public TextFormattingToolbar getFormattingToolbar() {
        return formattingToolbar;
    }
}
