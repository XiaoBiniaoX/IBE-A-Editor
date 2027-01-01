package com.github.franckyi.ibeeditor.forge;

import com.github.franckyi.ibeeditor.ClientPlatformUtil.ModInfo;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.resource.ResourcePackLoader;

public class ClientPlatformUtilImpl {
    public static int getKeyCode(KeyMapping keyMapping) {
        return keyMapping.getKey().getValue();
    }

    public static ModInfo getModInfo(String namespace) {
        return ModList.get().getModContainerById(namespace).map(container -> {
            var info = container.getModInfo();
            var logo = info.getLogoFile().flatMap(file -> ResourcePackLoader.getPackFor(namespace)
                    .map(pack -> pack.getRootResource(file)));
            return new ModInfo(namespace, Component.literal(info.getDisplayName()), logo.orElse(null));
        }).orElseGet(() -> new ModInfo(namespace, Component.literal(namespace), null));
    }
}
