package com.github.franckyi.ibeeditor.client.util.texteditor;

import com.github.franckyi.databindings.api.ObservableList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.IntSupplier;
import java.util.function.Predicate;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class TextFormattingBuffer implements TextEditorActionHandler {
    private final ObservableList<Formatting> formattings = ObservableList.create();
    private final IntSupplier cursorPosition;
    private final IntSupplier highlightPosition;

    public TextFormattingBuffer(IntSupplier cursorPosition, IntSupplier highlightPosition) {
        this.cursorPosition = cursorPosition;
        this.highlightPosition = highlightPosition;
    }

    public ObservableList<Formatting> getFormattings() {
        return formattings;
    }

    public void init(MutableComponent text) {
        TextEditorInputParser parser = new TextEditorInputParser();
        parser.parse(text);
        formattings.setAll(parser.getFormattings());
    }

    public void onTextUpdate(int oldCursorPos, int oldHighlightPos, String oldText, int newCursorPos, String newText) {
        int amount = newText.length() - oldText.length();
        if (amount == 0) {
            return;
        }
        if (oldCursorPos == oldHighlightPos && oldCursorPos != newCursorPos) {
            formattings.removeIf(formatting -> {
                if (oldCursorPos <= formatting.getStart()) {
                    formatting.setStart(formatting.getStart() + amount);
                    formatting.setEnd(formatting.getEnd() + amount);
                } else if (oldCursorPos > formatting.getStart() && oldCursorPos <= formatting.getEnd()) {
                    formatting.setEnd(formatting.getEnd() + amount);
                }
                return formatting.getStart() >= formatting.getEnd();
            });
        } else {
            int pos = Math.min(oldCursorPos, oldHighlightPos);
            formattings.removeIf(formatting -> {
                if (pos < formatting.getStart()) {
                    formatting.setStart(formatting.getStart() + amount);
                    formatting.setEnd(formatting.getEnd() + amount);
                } else if (pos >= formatting.getStart() && pos <= formatting.getEnd()) {
                    formatting.setEnd(formatting.getEnd() + amount);
                }
                return formatting.getStart() >= formatting.getEnd();
            });
        }
    }

    public Component render(String str, int firstCharacterIndex) {
        if (str.isEmpty()) {
            return EMPTY_TEXT;
        }
        TextEditorOutputFormatter formatter = new TextEditorOutputFormatter(text().append(text("")));
        formatter.format(str, firstCharacterIndex, formattings);
        return formatter.getText();
    }

    public MutableComponent createText(String text) {
        if (text.isEmpty()) {
            return text();
        }
        TextEditorOutputFormatter formatter = new TextEditorOutputFormatter(text().append(text("")));
        formatter.format(text, 0, formattings);
        return formatter.getText();
    }

    public MutableComponent createLine(String text, int lineStart) {
        if (text.isEmpty()) {
            return text();
        }
        int lineEnd = lineStart + text.length();
        List<Formatting> lineFormattings = new ArrayList<>();
        for (Formatting formatting : formattings) {
            int start = Math.max(lineStart, formatting.getStart());
            int end = Math.min(lineEnd, formatting.getEnd());
            if (start >= end) {
                continue;
            }
            int relativeStart = start - lineStart;
            int relativeEnd = end - lineStart;
            if (formatting instanceof ColorFormatting colorFormatting) {
                lineFormattings.add(new ColorFormatting(relativeStart, relativeEnd, colorFormatting.getColor()));
            } else if (formatting instanceof StyleFormatting styleFormatting) {
                lineFormattings.add(new StyleFormatting(relativeStart, relativeEnd, styleFormatting.getType()));
            }
        }
        TextEditorOutputFormatter formatter = new TextEditorOutputFormatter(text().append(text("")));
        formatter.format(text, 0, lineFormattings);
        return formatter.getText();
    }

    @Override
    public void removeColorFormatting() {
        int i = cursorPosition.getAsInt();
        int j = highlightPosition.getAsInt();
        if (i == j) {
            return;
        }
        resizeOtherColorFormattings(new ColorFormatting(Math.min(i, j), Math.max(i, j), null), false);
    }

    @Override
    public void addColorFormatting(String color) {
        int i = cursorPosition.getAsInt();
        int j = highlightPosition.getAsInt();
        if (i == j) {
            return;
        }
        ColorFormatting formatting = new ColorFormatting(Math.min(i, j), Math.max(i, j), color);
        if (formattings.contains(formatting)) {
            return;
        }
        mergeIdenticalFormattings(ColorFormatting.class, other -> other.getColor().equals(color), formatting);
        resizeOtherColorFormattings(formatting, true);
    }

    @Override
    public void addStyleFormatting(StyleType target) {
        int i = cursorPosition.getAsInt();
        int j = highlightPosition.getAsInt();
        if (i == j) {
            return;
        }
        StyleFormatting formatting = new StyleFormatting(Math.min(i, j), Math.max(i, j), target);
        if (formattings.contains(formatting)) {
            formattings.remove(formatting);
            return;
        }
        Optional<StyleFormatting> surrounding = getSurroundingStyleFormatting(formatting);
        if (surrounding.isPresent()) {
            removeStyleFormatting(formatting, surrounding.get());
        } else {
            mergeIdenticalFormattings(StyleFormatting.class, other -> other.getType().equals(target), formatting);
            formattings.add(formatting);
        }
    }

    private <T extends Formatting> void mergeIdenticalFormattings(Class<T> formattingClass,
                                                                   Predicate<T> identicalPredicate, T formatting) {
        Iterator<Formatting> it = formattings.iterator();
        while (it.hasNext()) {
            Formatting f = it.next();
            if (formattingClass.isInstance(f)) {
                T other = formattingClass.cast(f);
                if (identicalPredicate.test(other)) {
                    boolean remove = false;
                    if (other.getEnd() >= formatting.getStart() && other.getEnd() <= formatting.getEnd()) {
                        remove = true;
                        if (other.getStart() < formatting.getStart()) {
                            formatting.setStart(other.getStart());
                        }
                    }
                    if (other.getStart() >= formatting.getStart() && other.getStart() <= formatting.getEnd()) {
                        remove = true;
                        if (other.getEnd() > formatting.getEnd()) {
                            formatting.setEnd(other.getEnd());
                        }
                    }
                    if (remove) {
                        it.remove();
                    }
                }
            }
        }
    }

    private void resizeOtherColorFormattings(ColorFormatting formatting, boolean add) {
        List<Formatting> addedFormattings = new ArrayList<>();
        if (add) {
            addedFormattings.add(formatting);
        }
        Iterator<Formatting> it = formattings.iterator();
        while (it.hasNext()) {
            Formatting f = it.next();
            if (f instanceof ColorFormatting other && !other.getColor().equals(formatting.getColor())) {
                if (formatting.getStart() <= other.getStart() && formatting.getEnd() >= other.getEnd()) {
                    it.remove();
                    continue;
                }
                if (formatting.getStart() <= other.getStart() && formatting.getEnd() > other.getStart() && formatting.getEnd() <= other.getEnd()) {
                    other.setStart(formatting.getEnd());
                }
                if (formatting.getEnd() >= other.getEnd() && formatting.getStart() < other.getEnd() && formatting.getStart() >= other.getStart()) {
                    other.setEnd(formatting.getStart());
                }
                if (formatting.getStart() >= other.getStart() && formatting.getEnd() > other.getStart() && formatting.getEnd() <= other.getEnd()) {
                    addedFormattings.add(new ColorFormatting(formatting.getEnd(), other.getEnd(), other.getColor()));
                    other.setEnd(formatting.getStart());
                }
                if (other.getStart() >= other.getEnd()) {
                    it.remove();
                }
            }
        }
        formattings.addAll(addedFormattings);
    }

    private Optional<StyleFormatting> getSurroundingStyleFormatting(StyleFormatting formatting) {
        return formattings.stream()
                .filter(StyleFormatting.class::isInstance)
                .map(StyleFormatting.class::cast)
                .filter(other -> other.getType().equals(formatting.getType()))
                .filter(other -> formatting.getStart() >= other.getStart() && formatting.getEnd() <= other.getEnd())
                .findFirst();
    }

    private void removeStyleFormatting(StyleFormatting formatting, StyleFormatting other) {
        if (formatting.getStart() == other.getStart()) {
            other.setStart(formatting.getEnd());
        } else if (formatting.getEnd() == other.getEnd()) {
            other.setEnd(formatting.getStart());
        } else {
            int otherEnd = other.getEnd();
            other.setEnd(formatting.getStart());
            formatting.setStart(formatting.getEnd());
            formatting.setEnd(otherEnd);
            formattings.add(formatting);
        }
    }
}
