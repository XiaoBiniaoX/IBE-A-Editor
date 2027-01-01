package com.github.franckyi.ibeeditor;

import com.github.franckyi.guapi.api.Component;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import java.io.IOException;
import java.io.InputStream;

public final class ClientPlatformUtil {
    public interface Logo { InputStream get() throws IOException; }

    public static final class ModInfo {
        private final String namespace;
        private final Component name;
        private final Logo logo;

        public ModInfo(String namespace, Component name, Logo logo) {
            this.namespace = namespace;
            this.name = name;
            this.logo = logo;
        }
        public String namespace() { return namespace; }
        public Component name() { return name; }
        public Logo logo() { return logo; }
    }

    public static ModInfo getModInfo(String namespace) {
        ModContainer mod = Loader.instance().getIndexedModList().get(namespace);
        if (mod == null) return new ModInfo(namespace, Component.literal(namespace), null);
        String file = mod.getMetadata().logoFile;
        Logo logo = file == null || file.isEmpty() ? null : () -> {
            InputStream stream = mod.getMod().getClass().getResourceAsStream(file.startsWith("/") ? file : "/" + file);
            if (stream == null) throw new IOException(file);
            return stream;
        };
        return new ModInfo(namespace, Component.literal(mod.getName()), logo);
    }
}
