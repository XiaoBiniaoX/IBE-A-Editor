package com.github.franckyi.ibeeditor.client.util.texteditor;

import net.minecraft.util.text.TextFormatting;
import com.github.franckyi.guapi.api.Component;

import java.util.Objects;

public class StyleFormatting extends Formatting {
    private StyleType target;

    public StyleFormatting(int start, int end, StyleType target) {
        super(start, end);
        this.target = target;
    }

    public StyleType getType() {
        return target;
    }

    public void setType(StyleType target) {
        this.target = target;
    }

    @Override
    public void apply(Component text) {
        switch (target) {
            case BOLD: text.withStyle(TextFormatting.BOLD); break;
            case ITALIC: text.withStyle(TextFormatting.ITALIC); break;
            case UNDERLINED: text.withStyle(TextFormatting.UNDERLINE); break;
            case STRIKETHROUGH: text.withStyle(TextFormatting.STRIKETHROUGH); break;
            case OBFUSCATED: text.withStyle(TextFormatting.OBFUSCATED); break;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        StyleFormatting that = (StyleFormatting) o;
        return target == that.target;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), target);
    }
}
