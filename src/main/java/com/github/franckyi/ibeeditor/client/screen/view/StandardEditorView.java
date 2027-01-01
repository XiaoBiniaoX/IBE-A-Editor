package com.github.franckyi.ibeeditor.client.screen.view;

import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.ibeeditor.client.screen.view.component.TextFormattingToolbar;
import com.github.franckyi.ibeeditor.client.util.texteditor.TextEditorActionHandler;

import java.util.function.Supplier;

public class StandardEditorView extends CategoryEntryScreenView {
    private TextFormattingToolbar formattingToolbar;

    public StandardEditorView() {
        super();
    }

    @Override
    public void build() {
        super.build();
        formattingToolbar = new TextFormattingToolbar();
        buttonBarRight.getChildren().add(0, formattingToolbar.getRoot());
    }

    public TexturedButton getCustomColorButton() {
        return formattingToolbar.getCustomColorButton();
    }

    public TexturedButton getChooseCustomColorButton() {
        return formattingToolbar.getChooseCustomColorButton();
    }

    public HBox getTextEditorButtons() {
        return formattingToolbar.getRoot();
    }

    public void setTextEditorSupplier(Supplier<TextEditorActionHandler> supplier) {
        formattingToolbar.setTextEditorSupplier(supplier);
    }
}
