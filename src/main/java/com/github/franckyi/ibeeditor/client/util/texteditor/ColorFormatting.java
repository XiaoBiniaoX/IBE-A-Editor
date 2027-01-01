package com.github.franckyi.ibeeditor.client.util.texteditor;

import com.github.franckyi.guapi.api.Component;

import java.util.Objects;

public class ColorFormatting extends Formatting {
    private String color;

    public ColorFormatting(int start, int end, String color) {
        super(start, end);
        this.color = color;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @Override
    public void apply(Component text) {
        text.withStyle(color);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ColorFormatting that = (ColorFormatting) o;
        return Objects.equals(color, that.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), color);
    }
}
