package com.github.franckyi.ibeeditor.compat;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class CuriosCompat {
    private CuriosCompat() {
    }

    public static boolean isLoaded() {
        return com.github.franckyi.ibeeditor.compat.forge.CuriosCompatImpl.isLoaded();
    }

    public static List<Slot> getPlayerSlots() {
        return com.github.franckyi.ibeeditor.compat.forge.CuriosCompatImpl.getPlayerSlots();
    }

    public static Component slotName(String id) {
        String key = "curios.identifier." + id;
        if (Language.getInstance().has(key)) {
            return Component.translatable(key);
        }
        return Component.translatableWithFallback("ibeeditor.gui.curio_slot." + id, prettifySlotId(id));
    }

    private static String prettifySlotId(String id) {
        if (id == null || id.isBlank()) {
            return "Curio";
        }
        StringBuilder builder = new StringBuilder();
        for (String part : id.split("[_\\-\\s]+")) {
            if (part.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.length() == 0 ? id : builder.toString();
    }

    public record Slot(String id, Component displayName, int order) {
    }
}
