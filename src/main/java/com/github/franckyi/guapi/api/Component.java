package com.github.franckyi.guapi.api;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import java.util.*;

/** GUAPI text runs. Resolve translations at render time, and convert to legacy codes only at the NBT boundary. */
public final class Component {
    private final String value;
    private final Object[] args;
    private final List<Component> siblings = new ArrayList<>();
    private final EnumSet<TextFormatting> styles = EnumSet.noneOf(TextFormatting.class);
    private String color;

    private Component(String value, Object[] args) { this.value = value; this.args = args; }
    public static Component empty() { return literal(""); }
    public static Component literal(String value) { return new Component(value, null); }
    public static Component translatable(String key, Object... args) { return new Component(key, args); }
    public Component append(String text) { return append(literal(text)); }
    public Component append(Component text) { siblings.add(text); return this; }
    public List<Component> getSiblings() { return siblings; }
    public String content() { return args == null ? value : I18n.format(value, args); }
    public String getString() {
        StringBuilder out = new StringBuilder(content());
        for (Component part : siblings) out.append(part.getString());
        return out.toString();
    }
    public String toString() { return getString(); }
    public Component plainCopy() { return new Component(value, args); }
    public Component copy() {
        Component copy = plainCopy().setStyle(this);
        for (Component child : siblings) copy.append(child.copy());
        return copy;
    }
    public Component getStyle() { return this; }
    public Component setStyle(Component source) {
        color = source.color;
        styles.addAll(source.styles);
        return this;
    }
    public Component withStyle(String color) { this.color = color; return this; }
    public Component withStyle(TextFormatting... codes) {
        for (TextFormatting code : codes) {
            if (code.isColor()) color = code.name().toLowerCase(Locale.ROOT);
            else styles.add(code);
        }
        return this;
    }
    public String getColor() { return color; }
    public boolean isBold() { return styles.contains(TextFormatting.BOLD); }
    public boolean isItalic() { return styles.contains(TextFormatting.ITALIC); }
    public boolean isUnderlined() { return styles.contains(TextFormatting.UNDERLINE); }
    public boolean isStrikethrough() { return styles.contains(TextFormatting.STRIKETHROUGH); }
    public boolean isObfuscated() { return styles.contains(TextFormatting.OBFUSCATED); }

    public static Component parse(String text) {
        Component root = empty();
        Component run = root;
        int start = 0;
        for (int i = 0; i + 1 < text.length(); i++) {
            if (text.charAt(i) != '§') continue;
            int code = "0123456789abcdefklmnor".indexOf(Character.toLowerCase(text.charAt(i + 1)));
            if (code < 0) continue;
            if (i > start) root.append(literal(text.substring(start, i)).setStyle(run));
            TextFormatting style = TextFormatting.values()[code];
            if (code < 16 || style == TextFormatting.RESET) run = empty();
            if (style != TextFormatting.RESET) run.withStyle(style);
            start = ++i + 1;
        }
        if (start == 0) return literal(text);
        return root.append(literal(text.substring(start)).setStyle(run));
    }

    private TextFormatting legacyColor() {
        if (!color.startsWith("#")) return TextFormatting.getValueByName(color);
        int rgb = Color.fromHex(color), best = Integer.MAX_VALUE, nearest = 0;
        for (int i = 0; i < 16; i++) {
            int extra = (i >> 3) * 85;
            int r = Color.getRed(rgb) - ((i >> 2 & 1) * 170 + extra + (i == 6 ? 85 : 0));
            int g = Color.getGreen(rgb) - ((i >> 1 & 1) * 170 + extra);
            int b = Color.getBlue(rgb) - ((i & 1) * 170 + extra);
            int distance = r * r + g * g + b * b;
            if (distance < best) { best = distance; nearest = i; }
        }
        return TextFormatting.values()[nearest];
    }

    public String formatted() {
        StringBuilder out = new StringBuilder();
        if (color != null) out.append(legacyColor());
        styles.forEach(out::append);
        out.append(content());
        for (Component child : siblings) out.append(child.formatted());
        if (color != null || !styles.isEmpty()) out.append(TextFormatting.RESET);
        return out.toString();
    }

    int draw(FontRenderer font, int x, int y, int rgb, boolean shadow) {
        StringBuilder run = new StringBuilder();
        if (color != null) {
            if (color.startsWith("#")) rgb = Color.fromHex(color);
            else run.append(legacyColor());
        }
        styles.forEach(run::append);
        String text = run.append(content()).toString();
        if (!text.isEmpty()) {
            font.drawString(text, x, y, rgb, shadow);
            x += font.getStringWidth(text);
        }
        for (Component child : siblings) x = child.draw(font, x, y, rgb, shadow);
        return x;
    }
}
