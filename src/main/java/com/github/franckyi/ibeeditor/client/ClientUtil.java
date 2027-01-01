package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.guapi.api.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;

public final class ClientUtil {
    public static void showMessage(Component message) {
        if (Minecraft.getMinecraft().player != null)
            Minecraft.getMinecraft().player.sendMessage(new TextComponentString(message.formatted()));
    }

    public static boolean isValidDurationInput(String value) {
        try {
            int duration = Integer.parseInt(value);
            return duration == -1 || duration > 0;
        } catch (NumberFormatException ignored) { return false; }
    }

    public static boolean isValidProbabilityInput(String value) {
        try {
            float probability = Float.parseFloat(value);
            return probability >= 0 && probability <= 1;
        } catch (NumberFormatException ignored) { return false; }
    }
}
