package com.github.franckyi.ibeeditor.forge;

import com.github.franckyi.ibeeditor.ClientPlatformUtil;
import com.github.franckyi.ibeeditor.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.UUID;

@Mod(value = "ibeeditor", dist = Dist.CLIENT)
public final class IBEEditorClient {
    private static final Logger LOGGER = LogManager.getLogger();

    public IBEEditorClient(IEventBus bus, ModContainer container) {
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            ClientInit.init();
            ClientInit.setup();
        }));
        bus.addListener(ClientPlatformUtil::registerHandlers);
        bus.addListener(this::onRegisterKeybindings);
        NeoForge.EVENT_BUS.addListener(this::onKeyInput);
        NeoForge.EVENT_BUS.addListener(this::onKeyPressed);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggingIn);
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> {
            ModScreenHandler.openSettingsScreen();
            return Minecraft.getInstance().gui.screen();
        });
    }

    private void onRegisterKeybindings(RegisterKeyMappingsEvent event) {
        ClientConfiguration.ensureLoaded();
        Minecraft minecraft = Minecraft.getInstance();
        net.minecraft.client.User user = minecraft == null ? null : minecraft.getUser();
        String playerName = user == null ? null : user.getName();
        UUID playerUuid = user == null ? null : user.getProfileId();
        if (!ClientConfiguration.INSTANCE.isKeyWhitelisted(playerName, playerUuid)) {
            LOGGER.info("IBE Editor keybindings are not registered for {} (player is not in keyWhitelist)", playerName);
            return;
        }
        event.registerCategory(KeyBindings.CATEGORY);
        event.register(KeyBindings.getEditorKey());
        event.register(KeyBindings.getNBTEditorKey());
        event.register(KeyBindings.getSNBTEditorKey());
        event.register(KeyBindings.getVaultKey());
        KeyBindings.setRegistered(true);
    }

    private void onKeyInput(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().gui.screen() == null) {
            ClientEventHandler.onKeyInput();
        }
    }

    private void onKeyPressed(ScreenEvent.KeyPressed.Pre e) {
        if (e.getScreen() instanceof AbstractContainerScreen<?> screen) {
            e.setCanceled(ClientEventHandler.onScreenEvent(screen, e.getKeyCode()));
        }
    }

    private void onPlayerLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ClientCache.resetEnchantments();
        ClientContext.setModInstalledOnServer(false);
    }
}
