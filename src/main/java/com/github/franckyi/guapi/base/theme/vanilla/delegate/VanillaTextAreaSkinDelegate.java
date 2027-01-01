package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.node.TextArea;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.client.gui.screens.Screen;

public class VanillaTextAreaSkinDelegate<N extends TextArea> extends MultiLineEditBox implements VanillaWidgetSkinDelegate {
    private final N node;

    public VanillaTextAreaSkinDelegate(N node) {
        super(Minecraft.getInstance().font, node.getX(), node.getY(), node.getWidth() - 8, node.getHeight(), node.getPlaceholder(), node.getLabel(), -2039584, true, -3092272, true, true);
        this.node = node;
        active = !node.isDisabled();
        setCharacterLimit(node.getMaxLength());
        setValue(node.getText());
        setFocused(node.isFocused());
        setValueListener(node::setText);
        node.xProperty().addListener(this::setX);
        node.yProperty().addListener(this::setY);
        node.widthProperty().addListener(newVal -> {
            setWidth(newVal - 8);
            textField.width = Math.max(1, newVal - 8 - totalInnerPadding());
            textField.reflowDisplayLines();
        });
        node.heightProperty().addListener(newVal -> height = newVal);
        node.disabledProperty().addListener(newVal -> active = !newVal);
        node.labelProperty().addListener(this::setMessage);
        node.maxLengthProperty().addListener(this::setCharacterLimit);
        node.textProperty().addListener(this::updateText);
        node.focusedProperty().addListener(this::setFocused);
        textField.seekCursor(Whence.ABSOLUTE, 0); // fix in order to render text
        syncSelection();
    }

    private void updateText(String text) {
        if (!text.equals(getValue())) setValue(text);
        syncSelection();
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean twice) {
        boolean result = super.mouseClicked(event, twice);
        syncSelection();
        return result;
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        boolean result = super.mouseDragged(event, dx, dy);
        syncSelection();
        return result;
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int oldCursor = node.getCursorPosition();
        int oldHighlight = node.getHighlightPosition();
        String oldText = getValue();
        boolean result = super.keyPressed(event);
        syncSelection();
        String newText = getValue();
        if (!oldText.equals(newText)) {
            node.onTextUpdate(oldCursor, oldHighlight, oldText, node.getCursorPosition(), newText);
        }
        return result;
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent event) {
        int oldCursor = node.getCursorPosition();
        int oldHighlight = node.getHighlightPosition();
        String oldText = getValue();
        boolean result = super.charTyped(event);
        syncSelection();
        String newText = getValue();
        if (!oldText.equals(newText)) {
            node.onTextUpdate(oldCursor, oldHighlight, oldText, node.getCursorPosition(), newText);
        }
        return result;
    }

    private void syncSelection() {
        node.setCursorPosition(textField.cursor());
        node.setHighlightPosition(textField.selectCursor);
    }
}
