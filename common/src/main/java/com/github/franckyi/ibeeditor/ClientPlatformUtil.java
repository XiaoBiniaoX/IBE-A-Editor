package com.github.franckyi.ibeeditor;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;

public final class ClientPlatformUtil {
    @ExpectPlatform
    public static int getKeyCode(KeyMapping keyMapping) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static ModInfo getModInfo(String namespace) {
        throw new AssertionError();
    }

    public record ModInfo(String namespace, Component name, @Nullable IoSupplier<InputStream> logo) {}
}
