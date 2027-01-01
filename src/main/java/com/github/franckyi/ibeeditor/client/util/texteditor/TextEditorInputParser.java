package com.github.franckyi.ibeeditor.client.util.texteditor;

import com.github.franckyi.guapi.api.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TextEditorInputParser {
    private final List<Formatting> formattings = new ArrayList<>();
    private int index;

    public void parse(Component text) {
        if (!text.content().isEmpty()) {
            int length = text.content().length();
            if (text.isBold()) {
                addStyleFormatting(new StyleFormatting(index, index + length, StyleType.BOLD));
            }
            if (text.isItalic()) {
                addStyleFormatting(new StyleFormatting(index, index + length, StyleType.ITALIC));
            }
            if (text.isUnderlined()) {
                addStyleFormatting(new StyleFormatting(index, index + length, StyleType.UNDERLINED));
            }
            if (text.isStrikethrough()) {
                addStyleFormatting(new StyleFormatting(index, index + length, StyleType.STRIKETHROUGH));
            }
            if (text.isObfuscated()) {
                addStyleFormatting(new StyleFormatting(index, index + length, StyleType.OBFUSCATED));
            }
            if (text.getColor() != null) {
                addColorFormatting(new ColorFormatting(index, index + length, text.getColor().toString()));
            }
            index += text.content().length();
        }
        if (text.getSiblings() != null) {
            text.getSiblings().stream()
                    .filter(Component.class::isInstance)
                    .map(Component.class::cast)
                    .forEach(this::parse);
        }
    }

    private void addStyleFormatting(StyleFormatting formatting) {
        Optional<StyleFormatting> merge = formattings.stream()
                .filter(StyleFormatting.class::isInstance)
                .map(StyleFormatting.class::cast)
                .filter(other -> other.getType() == formatting.getType() && other.getEnd() == formatting.getStart())
                .findAny();
        if (merge.isPresent()) {
            merge.get().setEnd(formatting.getEnd());
        } else {
            formattings.add(formatting);
        }
    }

    private void addColorFormatting(ColorFormatting formatting) {
        Optional<ColorFormatting> merge = formattings.stream()
                .filter(ColorFormatting.class::isInstance)
                .map(ColorFormatting.class::cast)
                .filter(other -> Objects.equals(other.getColor(), formatting.getColor()) && other.getEnd() == formatting.getStart())
                .findAny();
        if (merge.isPresent()) {
            merge.get().setEnd(formatting.getEnd());
        } else {
            formattings.add(formatting);
        }
    }

    public List<Formatting> getFormattings() {
        return formattings;
    }
}
