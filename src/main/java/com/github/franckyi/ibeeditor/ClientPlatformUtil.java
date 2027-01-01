package com.github.franckyi.ibeeditor;

import net.minecraft.client.KeyMapping;

public final class ClientPlatformUtil {
    public static int getKeyCode(KeyMapping keyMapping) {
        return keyMapping.getKey().getValue();
    }
}
