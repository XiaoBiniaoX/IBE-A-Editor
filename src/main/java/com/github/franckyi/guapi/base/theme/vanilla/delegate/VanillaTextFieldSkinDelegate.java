package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.Component;
import com.github.franckyi.guapi.api.GuiGraphics;
import com.github.franckyi.guapi.api.event.*;
import com.github.franckyi.guapi.api.node.TextArea;
import com.github.franckyi.guapi.api.node.TextField;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import java.util.ArrayList;
import java.util.List;

/** Legacy input and rendering for the GUAPI EditBox and MultiLineEditBox nodes. */
public final class VanillaTextFieldSkinDelegate<N extends TextField> implements VanillaWidgetSkinDelegate {
    private final N node;
    private final FontRenderer font = Minecraft.getMinecraft().fontRenderer;
    private final boolean multiline;
    private final List<Integer> starts = new ArrayList<>();
    private int first, left, ticks;
    private boolean reflow = true, reveal = true, dragging;

    public VanillaTextFieldSkinDelegate(N node) {
        this.node = node;
        multiline = node instanceof TextArea;
        node.textProperty().addListener(() -> reflow = true);
        node.widthProperty().addListener(() -> reflow = true);
        node.cursorPositionProperty().addListener(() -> reveal = true);
    }

    private int width() { return Math.max(1, node.getWidth() - (multiline ? 16 : 10)); }
    private int rows() { return multiline ? Math.max(1, (node.getHeight() - 8) / font.FONT_HEIGHT) : 1; }
    private int end(int line) {
        if (line + 1 == starts.size()) return node.getText().length();
        int next = starts.get(line + 1);
        return node.getText().charAt(next - 1) == '\n' ? next - 1 : next;
    }
    private int lineOf(int cursor) {
        int i = java.util.Collections.binarySearch(starts, cursor);
        return i < 0 ? -i - 2 : i;
    }

    private void layout() {
        String text = node.getText();
        if (reflow) {
            starts.clear();
            starts.add(0);
            if (multiline) {
                int size = 0, space = -1, start = 0;
                for (int i = 0; i < text.length(); i++) {
                    char c = text.charAt(i);
                    size += font.getCharWidth(c);
                    if (c == '\n' || size > width() && i > start) {
                        start = c == '\n' ? i + 1 : space >= start ? space + 1 : i;
                        starts.add(start);
                        i = start - 1;
                        size = 0;
                    } else if (c == ' ') space = i;
                }
            }
            reflow = false;
            reveal = true;
        }
        if (reveal) {
            int pos = node.getCursorPosition();
            if (multiline) {
                int line = lineOf(pos);
                first = MathHelper.clamp(first, Math.max(0, line - rows() + 1), line);
            } else {
                left = Math.min(left, pos);
                if (widthOf(left, pos) > width()) {
                    left = pos - font.trimStringToWidth(text.substring(0, pos), width(), true).length();
                    while (left < pos && widthOf(left, pos) > width()) left++;
                }
                if (left > 0 && widthOf(0, text.length()) <= width()) left = 0;
            }
            reveal = false;
        }
    }

    private Component run(int start, int end) {
        String part = node.getText().substring(start, end);
        return node.getTextRenderer() == null ? Component.literal(part) : node.getTextRenderer().render(part, start);
    }
    private int widthOf(int start, int end) {
        return font.getStringWidth(run(start, end).formatted());
    }
    private int index(int line, int x) {
        int start = starts.get(line) + left;
        int i = start + font.trimStringToWidth(node.getText().substring(start, end(line)), Math.max(0, x)).length();
        while (i > start && widthOf(start, i) > x) i--;
        return i;
    }
    private int at(MouseEvent event) {
        int line = multiline ? first + ((int) event.getMouseY() - node.getY() - 4) / font.FONT_HEIGHT : 0;
        return index(MathHelper.clamp(line, 0, starts.size() - 1), (int)event.getMouseX() - node.getX() - (multiline ? 4 : 5));
    }
    private void move(int pos, boolean selecting) {
        int cursor = MathHelper.clamp(pos, 0, node.getText().length());
        node.setCursorPosition(cursor);
        if (!selecting) node.setHighlightPosition(cursor);
        ticks = 0;
    }
    private void replace(String inserted, int boundary) {
        int cursor = node.getCursorPosition(), anchor = node.getHighlightPosition();
        int start = Math.min(cursor, boundary), end = Math.max(cursor, boundary);
        String text = node.getText();
        int remaining = node.getMaxLength() - (text.length() - (end - start));
        if (inserted.length() > remaining) inserted = inserted.substring(0, Math.max(0, remaining));
        String changed = text.substring(0, start) + inserted + text.substring(end);
        if (node.isValidationForced() && !node.getValidator().test(changed)) return;
        node.setText(changed);
        move(start + inserted.length(), false);
        node.onTextUpdate(cursor, anchor, text, node.getCursorPosition(), node.getText());
    }

    @Override public void charTyped(TypeEvent e) { replace(String.valueOf(e.getCharacter()), node.getHighlightPosition()); }
    @Override public void keyPressed(KeyEvent e) {
        layout();
        String text = node.getText();
        boolean ctrl = GuiScreen.isCtrlKeyDown(), shift = GuiScreen.isShiftKeyDown();
        int cursor = node.getCursorPosition(), anchor = node.getHighlightPosition();
        int line = lineOf(cursor), key = e.getKeyCode();
        if (ctrl) {
            switch (key) {
                case Keyboard.KEY_A: node.setHighlightPosition(0); move(text.length(), true); return;
                case Keyboard.KEY_C: case Keyboard.KEY_X:
                    GuiScreen.setClipboardString(text.substring(Math.min(cursor, anchor), Math.max(cursor, anchor)));
                    if (key == Keyboard.KEY_X) replace("", anchor);
                    return;
                case Keyboard.KEY_V:
                    String clip = GuiScreen.getClipboardString().replace("\r", "");
                    replace(multiline ? clip : clip.replace("\n", ""), anchor);
                    return;
            }
        }
        int prev = Math.max(0, cursor - 1), next = Math.min(text.length(), cursor + 1);
        if (ctrl) {
            while (prev > 0 && Character.isWhitespace(text.charAt(prev))) prev--;
            while (prev > 0 && !Character.isWhitespace(text.charAt(prev - 1))) prev--;
            while (next < text.length() && !Character.isWhitespace(text.charAt(next))) next++;
            while (next < text.length() && Character.isWhitespace(text.charAt(next))) next++;
        }
        switch (key) {
            case Keyboard.KEY_LEFT: move(prev, shift); break;
            case Keyboard.KEY_RIGHT: move(next, shift); break;
            case Keyboard.KEY_UP: case Keyboard.KEY_DOWN:
                int to = line + (key == Keyboard.KEY_UP ? -1 : 1);
                if (to >= 0 && to < starts.size()) move(index(to, widthOf(starts.get(line), cursor)), shift);
                break;
            case Keyboard.KEY_HOME: move(ctrl ? 0 : starts.get(line), shift); break;
            case Keyboard.KEY_END: move(ctrl ? text.length() : end(line), shift); break;
            case Keyboard.KEY_BACK: replace("", anchor == cursor ? prev : anchor); break;
            case Keyboard.KEY_DELETE: replace("", anchor == cursor ? next : anchor); break;
            case Keyboard.KEY_RETURN: case Keyboard.KEY_NUMPADENTER: if (multiline) replace("\n", anchor); break;
        }
    }
    @Override public void mouseClicked(MouseButtonEvent e) {
        if (e.getButton() != 0 || node.isDisabled()) return;
        layout();
        dragging = multiline && e.getMouseX() >= node.getRight() - 8;
        if (!dragging) move(at(e), GuiScreen.isShiftKeyDown());
    }
    @Override public void mouseDragged(MouseDragEvent e) {
        if (e.getButton() != 0 || !node.isFocused()) return;
        layout();
        if (dragging) scroll((int)(e.getDeltaY() * starts.size() / node.getHeight()));
        else move(at(e), true);
    }
    private void scroll(int delta) {
        first = MathHelper.clamp(first + delta, 0, Math.max(0, starts.size() - rows()));
    }
    @Override public void mouseScrolled(MouseScrollEvent e) { if (multiline) scroll((int)(-e.getDeltaY() * 3)); }
    @Override public void doTick() { ticks++; }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        layout();
        int x = node.getX(), y = node.getY(), bottom = node.getBottom(), right = node.getRight() - (multiline ? 8 : 0);
        g.fill(x, y, right, bottom, node.isFocused() ? -1 : -6250336);
        g.fill(x + 1, y + 1, right - 1, bottom - 1, 0xff000000);
        int tx = x + (multiline ? 4 : 5), ty = y + (multiline ? 4 : (node.getHeight() - 8) / 2);
        int cursor = node.getCursorPosition(), anchor = node.getHighlightPosition();
        int color = node.isDisabled() ? 0x707070 : 0xe0e0e0;
        if (node.getText().isEmpty() && (!multiline || !node.isFocused())) {
            g.drawString(font, node.getPlaceholder(), multiline ? tx : tx - 1, ty, multiline ? 0xcce0e0e0 : 0x808080);
        }
        for (int i = first; i < starts.size() && i < first + rows(); i++, ty += font.FONT_HEIGHT) {
            int start = starts.get(i) + left, end = multiline ? end(i) : index(i, width());
            int a = Math.max(start, Math.min(cursor, anchor)), b = Math.min(end, Math.max(cursor, anchor));
            if (end > start) g.drawString(font, run(start, end), tx, ty, color);
            if (node.isFocused() && ticks / 6 % 2 == 0 && cursor >= start && cursor <= end && lineOf(cursor) == i) {
                int cx = tx + widthOf(start, cursor);
                if (cursor == node.getText().length() && cursor < node.getMaxLength()) font.drawStringWithShadow("_", cx, ty, color);
                else g.fill(cx - 1, ty - 1, cx, ty + 10, -3092272);
            }
            if (b > a) {
                int last = multiline && Math.max(cursor, anchor) > end ? right - 4 : tx + widthOf(start, b);
                GlStateManager.enableColorLogic();
                GlStateManager.colorLogicOp(GlStateManager.LogicOp.OR_REVERSE);
                g.fill(tx + widthOf(start, a), ty - 1, last, ty + 10, 0xff0000ff);
                GlStateManager.disableColorLogic();
            }
        }
        if (multiline && starts.size() > rows()) {
            int h = Math.max(32, node.getHeight() * rows() / starts.size());
            int top = y + first * (node.getHeight() - h) / (starts.size() - rows());
            g.fill(right, top, right + 8, top + h, 0xff808080);
            g.fill(right, top, right + 7, top + h - 1, 0xffc0c0c0);
        }
    }
}
