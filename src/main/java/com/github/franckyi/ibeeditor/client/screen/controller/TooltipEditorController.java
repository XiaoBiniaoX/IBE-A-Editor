package com.github.franckyi.ibeeditor.client.screen.controller;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.franckyi.guapi.api.node.TexturedButton;
import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.screen.model.TooltipEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.franckyi.ibeeditor.client.screen.view.TooltipEditorView;
import com.github.franckyi.ibeeditor.client.util.texteditor.TextEditorActionHandler;
import com.github.franckyi.ibeeditor.client.util.texteditor.TextFormattingBuffer;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class TooltipEditorController extends AbstractController<TooltipEditorModel, TooltipEditorView> {
    private final TextFormattingBuffer nameFormatting;
    private final TextFormattingBuffer loreFormatting;
    private TextEditorActionHandler activeFormatting;
    private String customColor = "#ffffff";

    public TooltipEditorController(TooltipEditorModel model, TooltipEditorView view) {
        super(model, view);
        nameFormatting = new TextFormattingBuffer(view.getNameField()::getCursorPosition,
                view.getNameField()::getHighlightPosition);
        loreFormatting = new TextFormattingBuffer(view.getLoreField()::getCursorPosition,
                view.getLoreField()::getHighlightPosition);
    }

    @Override
    public void bind() {
        view.getNameField().setText(model.getInitialName().getString());
        nameFormatting.init(model.getInitialName());
        view.getNameField().setTextRenderer(nameFormatting::render);
        MutableComponent initialLore = combineLore(model.getInitialLore());
        view.getLoreField().setText(initialLore.getString());
        loreFormatting.init(initialLore);

        view.getNameField().setOnTextUpdate((oldCursor, oldHighlight, oldText, newCursor, newText) -> {
            nameFormatting.onTextUpdate(oldCursor, oldHighlight, oldText, newCursor, newText);
            updatePreview();
        });
        view.getNameField().textProperty().addListener(value -> updatePreview());
        nameFormatting.getFormattings().addListener(this::updatePreview);

        view.getLoreField().setOnTextUpdate((oldCursor, oldHighlight, oldText, newCursor, newText) -> {
            loreFormatting.onTextUpdate(oldCursor, oldHighlight, oldText, newCursor, newText);
            updatePreview();
        });
        view.getLoreField().textProperty().addListener(value -> updatePreview());
        loreFormatting.getFormattings().addListener(this::updatePreview);

        view.getNameField().focusedProperty().addListener(focused -> updateActiveFormatting());
        view.getLoreField().focusedProperty().addListener(focused -> updateActiveFormatting());
        view.getFormattingToolbar().setTextEditorSupplier(() -> activeFormatting);
        view.getFormattingToolbar().getCustomColorButton().onAction(e -> {
            if (activeFormatting != null) {
                e.consume();
                activeFormatting.addColorFormatting(customColor);
            }
        });
        view.getFormattingToolbar().getChooseCustomColorButton().onAction(e -> {
            e.consume();
            TextEditorActionHandler target = activeFormatting;
            ModScreenHandler.openColorSelectionScreen(ColorSelectionScreenModel.Target.TEXT,
                    Color.fromHex(customColor), hex -> {
                        customColor = hex;
                        TexturedButton customColorButton = view.getFormattingToolbar().getCustomColorButton();
                        customColorButton.setBackgroundColor(Color.fromHex(hex));
                        customColorButton.setVisible(true);
                        if (target != null) {
                            target.addColorFormatting(hex);
                        }
                    });
        });
        view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
        view.getDoneButton().onAction(() -> {
            MutableComponent name = nameFormatting.createText(view.getNameField().getText());
            model.apply(name, createLoreLines(view.getLoreField().getText()));
            Guapi.getScreenHandler().hideScene();
        });
        updatePreview();
    }

    private void updateActiveFormatting() {
        if (view.getNameField().isFocused()) {
            activeFormatting = nameFormatting;
        } else if (view.getLoreField().isFocused()) {
            activeFormatting = loreFormatting;
        } else {
            activeFormatting = null;
        }
    }

    private void updatePreview() {
        String nameText = view.getNameField().getText();
        MutableComponent name = nameText.isEmpty() ? null : nameFormatting.createText(nameText);
        view.getTooltipPreview().setItemStack(model.createPreviewStack(name, createLoreLines(view.getLoreField().getText())));
    }

    private MutableComponent combineLore(List<MutableComponent> lines) {
        MutableComponent combined = text().append(text(""));
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                combined.append(text("\n"));
            }
            combined.append(lines.get(i).copy());
        }
        return combined;
    }

    private List<MutableComponent> createLoreLines(String value) {
        if (value.isEmpty()) {
            return List.of();
        }
        String[] lines = value.split("\n", -1);
        List<MutableComponent> result = new ArrayList<>(lines.length);
        int offset = 0;
        for (String line : lines) {
            result.add(loreFormatting.createLine(line, offset));
            offset += line.length() + 1;
        }
        return result;
    }
}
