package com.github.franckyi.ibeeditor;

import com.github.franckyi.ibeeditor.client.ClientContext;
import com.github.franckyi.ibeeditor.client.logic.ClientEditorCommandLogic;
import com.github.franckyi.ibeeditor.client.logic.ClientEditorResponseLogic;
import com.github.franckyi.ibeeditor.common.network.NetworkHandler;
import com.github.franckyi.ibeeditor.common.network.NetworkManager;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Consumer;

public final class ClientPlatformUtil {
    private static final Logger LOGGER = LogManager.getLogger();

    public static int getKeyCode(KeyMapping keyMapping) {
        return keyMapping.getKey().getValue();
    }

    public static <P> void sendToServer(NetworkHandler.Server<P> handler, P packet) {
        LOGGER.debug("Sending {} packet to server", handler.getLocation());
        ClientPacketDistributor.sendToServer(new PlatformUtil.Message<>(handler, packet));
    }

    public static void registerHandlers(RegisterClientPayloadHandlersEvent event) {
        register(event, NetworkManager.SERVER_NOTIFICATION, ClientContext::onServerNotification);
        register(event, NetworkManager.EDITOR_COMMAND, ClientEditorCommandLogic::onEditorCommand);
        register(event, NetworkManager.MAIN_HAND_ITEM_EDITOR_RESPONSE, ClientEditorResponseLogic::onMainHandItemEditorResponse);
        register(event, NetworkManager.PLAYER_INVENTORY_ITEM_EDITOR_RESPONSE, ClientEditorResponseLogic::onPlayerInventoryItemEditorResponse);
        register(event, NetworkManager.BLOCK_INVENTORY_ITEM_EDITOR_RESPONSE, ClientEditorResponseLogic::onBlockInventoryItemEditorResponse);
        register(event, NetworkManager.ENTITY_INVENTORY_ITEM_EDITOR_RESPONSE, ClientEditorResponseLogic::onEntityInventoryItemEditorResponse);
        register(event, NetworkManager.BLOCK_EDITOR_RESPONSE, ClientEditorResponseLogic::onBlockEditorResponse);
        register(event, NetworkManager.ENTITY_EDITOR_RESPONSE, ClientEditorResponseLogic::onEntityEditorResponse);
    }

    private static <P> void register(RegisterClientPayloadHandlersEvent event, NetworkHandler.Client<P> handler, Consumer<P> receive) {
        event.register(PlatformUtil.payloadType(handler), (msg, ctx) -> receive.accept(msg.value()));
    }
}
