package com.github.franckyi.ibeeditor.client.screen.controller.entry;

import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.TextEntryView;
import com.github.franckyi.ibeeditor.client.util.texteditor.StyleType;
import com.github.franckyi.ibeeditor.client.util.texteditor.TextEditorActionHandler;
import com.github.franckyi.ibeeditor.client.util.texteditor.TextFormattingBuffer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class TextEntryController extends ValueEntryController<TextEntryModel, TextEntryView> implements TextEditorActionHandler {
    private final TextFormattingBuffer formatting;
    private boolean isResettingModel;

    public TextEntryController(TextEntryModel model, TextEntryView view) {
        super(model, view);
        formatting = new TextFormattingBuffer(view.getTextField()::getCursorPosition,
                view.getTextField()::getHighlightPosition);
    }

    @Override
    public void bind() {
        super.bind();
        view.getTextField().setText(model.getValue().getString());
        view.getTextField().setTextRenderer(formatting::render);
        view.getTextField().focusedProperty().addListener(this::onTextFieldFocus);
        view.getTextField().setOnTextUpdate(formatting::onTextUpdate);
        view.getTextField().textProperty().addListener(this::updateModel);
        formatting.getFormattings().addListener(this::updateModel);
        view.getTextField().validProperty().addListener(model::setValid);
        isResettingModel = true;
        initFormattings(model.getValue());
        isResettingModel = false;
        model.resetDefaultValue();
    }

    private void updateModel() {
        if (!isResettingModel) {
            model.setValue(createText());
        }
    }

    @Override
    protected void resetModel() {
        super.resetModel();
        isResettingModel = true;
        view.getTextField().setText(model.getValue().getString());
        initFormattings(model.getValue());
        isResettingModel = false;
    }

    private Component renderText(String str, int firstCharacterIndex) {
        return formatting.render(str, firstCharacterIndex);
    }

    private MutableComponent createText() {
        return formatting.createText(view.getTextField().getText());
    }

    private void initFormattings(MutableComponent text) {
        formatting.init(text);
    }

    private void onTextFieldFocus(boolean focused) {
        if (focused) {
            model.getCategory().getParent().setActiveTextEditor(this);
        } else if (model.getCategory().getParent().getActiveTextEditor() == this) {
            model.getCategory().getParent().setActiveTextEditor(null);
        }
    }

    @Override
    public void removeColorFormatting() {
        formatting.removeColorFormatting();
    }

    @Override
    public void addColorFormatting(String color) {
        formatting.addColorFormatting(color);
    }

    @Override
    public void addStyleFormatting(StyleType target) {
        formatting.addStyleFormatting(target);
    }
}
