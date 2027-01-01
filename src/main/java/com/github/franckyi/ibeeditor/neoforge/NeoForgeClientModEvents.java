package com.github.franckyi.ibeeditor.neoforge;

import com.github.franckyi.ibeeditor.client.ClientConfiguration;
import com.github.franckyi.ibeeditor.client.ClientInit;
import com.github.franckyi.ibeeditor.client.KeyBindings;
import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

import java.util.UUID;

@EventBusSubscriber(modid = NeoForgeIBEEditorMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class NeoForgeClientModEvents {
    private NeoForgeClientModEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientInit.init();
            ClientInit.setup();
            ModList.get().getModContainerById(NeoForgeIBEEditorMod.MOD_ID).ifPresent(container ->
                    container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) (modContainer, screen) -> {
                        ModScreenHandler.openSettingsScreen();
                        return Minecraft.getInstance().screen;
                    }));
        });
    }

    @SubscribeEvent
    public static void onRegisterKeybindings(RegisterKeyMappingsEvent event) {
        ClientConfiguration.ensureLoaded();
        Minecraft minecraft = Minecraft.getInstance();
        net.minecraft.client.User user = minecraft == null ? null : minecraft.getUser();
        String playerName = user == null ? null : user.getName();
        UUID playerUuid = user == null ? null : user.getProfileId();
        if (!ClientConfiguration.INSTANCE.isKeyWhitelisted(playerName, playerUuid)) {
            return;
        }
        event.register(KeyBindings.getEditorKey());
        event.register(KeyBindings.getNBTEditorKey());
        event.register(KeyBindings.getSNBTEditorKey());
        event.register(KeyBindings.getVaultKey());
        KeyBindings.setRegistered(true);
    }
}
