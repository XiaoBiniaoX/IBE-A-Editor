package com.github.franckyi.ibeeditor.neoforge;

import com.github.franckyi.ibeeditor.common.CommonInit;
import com.github.franckyi.ibeeditor.common.ServerCommandHandler;
import com.github.franckyi.ibeeditor.common.ServerEventHandler;
import com.github.franckyi.ibeeditor.common.network.NetworkManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(NeoForgeIBEEditorMod.MOD_ID)
public final class NeoForgeIBEEditorMod {
    public static final String MOD_ID = "ibeeditor";

    public NeoForgeIBEEditorMod(IEventBus modEventBus) {
        CommonInit.init();
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedOut);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        CommonInit.setup();
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        NetworkManager.register(event.registrar("3"));
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        ServerCommandHandler.registerCommand(event.getDispatcher());
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        ServerEventHandler.onPlayerJoin((ServerPlayer) event.getEntity());
    }

    private void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ServerEventHandler.onPlayerLeave((ServerPlayer) event.getEntity());
    }
}
