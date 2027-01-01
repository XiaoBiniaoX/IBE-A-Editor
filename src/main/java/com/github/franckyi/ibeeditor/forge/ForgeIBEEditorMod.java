package com.github.franckyi.ibeeditor.forge;

import com.github.franckyi.ibeeditor.common.*;
import com.github.franckyi.ibeeditor.common.network.NetworkManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@Mod("ibeeditor")
public final class ForgeIBEEditorMod {
    public ForgeIBEEditorMod(IEventBus bus) {
        CommonInit.init();
        CommonInit.setup();
        bus.addListener(NetworkManager::setup);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> ServerCommandHandler.registerCommand(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> ServerEventHandler.onPlayerJoin((ServerPlayer) event.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> ServerEventHandler.onPlayerLeave((ServerPlayer) event.getEntity()));
    }
}
