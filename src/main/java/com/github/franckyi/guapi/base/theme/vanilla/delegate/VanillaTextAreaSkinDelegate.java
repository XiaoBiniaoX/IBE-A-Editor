package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.node.TextArea;
import com.github.franckyi.ibeeditor.mixin.MultiLineEditBoxMixin;
import com.github.franckyi.ibeeditor.mixin.MultilineTextFieldMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.client.gui.screens.Screen;

public class VanillaTextAreaSkinDelegate<N extends TextArea> extends MultiLineEditBox implements VanillaWidgetSkinDelegate {
    private final N node;
    private final MultiLineEditBoxMixin self;
    private final MultilineTextFieldMixin textFieldMixin;

    public VanillaTextAreaSkinDelegate(N node) {
        super(Minecraft.getInstance().font, node.getX(), node.getY(), node.getWidth() - 8, node.getHeight(), node.getPlaceholder(), node.getLabel());
        this.node = node;
        self = (MultiLineEditBoxMixin) this;
        textFieldMixin = (MultilineTextFieldMixin) self.getTextField();
        active = !node.isDisabled();
        setCharacterLimit(node.getMaxLength());
        setValue(node.getText());
        setFocused(node.isFocused());
        setValueListener(node::setText);
        node.xProperty().addListener(this::setX);
        node.yProperty().addListener(this::setY);
        node.widthProperty().addListener(newVal -> {
            setWidth(newVal - 8);
            textFieldMixin.setWidth(newVal - 8);
            textFieldMixin.invokeReflowDisplayLines();
        });
        node.heightProperty().addListener(newVal -> height = newVal);
        node.disabledProperty().addListener(newVal -> active = !newVal);
        node.labelProperty().addListener(this::setMessage);
        node.maxLengthProperty().addListener(this::setCharacterLimit);
        node.textProperty().addListener(this::updateText);
        node.focusedProperty().addListener(this::setFocused);
        self.getTextField().seekCursor(Whence.ABSOLUTE, 0); // fix in order to render text
        syncSelection();
    }

    private void updateText(String text) {
        if (node.getValidator().test(text)) {
            if (text.length() > node.getMaxLength()) {
                textFieldMixin.setRawValue(text.substring(0, node.getMaxLength()));
            } else {
                textFieldMixin.setRawValue(text);
            }
            textFieldMixin.invokeReflowDisplayLines();
        }
        syncSelection();
    }

    // Mojang somehow broke moving the cursor with the mouse???
    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.withinContentAreaPoint(d, e) && i == 0) {
            self.getTextField().setSelecting(Screen.hasShiftDown());
            self.invokeSeekCursorScreen(d, e);
            syncSelection();
            return true;
        } else {
            boolean result = super.mouseClicked(d, e, i);
            syncSelection();
            return result;
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        boolean result = super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        syncSelection();
        return result;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean result = super.mouseReleased(mouseX, mouseY, button);
        syncSelection();
        return result;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int oldCursor = node.getCursorPosition();
        int oldHighlight = node.getHighlightPosition();
        String oldText = getValue();
        boolean result = super.keyPressed(keyCode, scanCode, modifiers);
        syncSelection();
        String newText = getValue();
        if (!oldText.equals(newText)) {
            node.onTextUpdate(oldCursor, oldHighlight, oldText, node.getCursorPosition(), newText);
        }
        return result;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        int oldCursor = node.getCursorPosition();
        int oldHighlight = node.getHighlightPosition();
        String oldText = getValue();
        boolean result = super.charTyped(chr, modifiers);
        syncSelection();
        String newText = getValue();
        if (!oldText.equals(newText)) {
            node.onTextUpdate(oldCursor, oldHighlight, oldText, node.getCursorPosition(), newText);
        }
        return result;
    }

    private void syncSelection() {
        node.setCursorPosition(textFieldMixin.getCursorValue());
        node.setHighlightPosition(textFieldMixin.getSelectCursorValue());
    }
}
