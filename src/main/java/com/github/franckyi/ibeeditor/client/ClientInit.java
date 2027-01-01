package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.base.NodeFactoryImpl;
import com.github.franckyi.guapi.base.ScreenHandlerImpl;
import com.github.franckyi.guapi.base.theme.vanilla.VanillaTheme;
import com.github.franckyi.ibeeditor.client.logic.ClientEditorCommandLogic;
import com.github.franckyi.ibeeditor.client.logic.ClientEditorResponseLogic;
import com.github.franckyi.ibeeditor.common.network.NetworkManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ClientInit {
    private static final Logger LOGGER = LogManager.getLogger();

    public static void init() {
        LOGGER.info("Initializing IBE Editor - client");
        NetworkManager.SERVER_NOTIFICATION.bind(ClientContext::onServerNotification);
        NetworkManager.EDITOR_COMMAND.bind(ClientEditorCommandLogic::onEditorCommand);
        NetworkManager.MAIN_HAND_ITEM_EDITOR_RESPONSE.bind(ClientEditorResponseLogic::onMainHandItemEditorResponse);
        NetworkManager.PLAYER_INVENTORY_ITEM_EDITOR_RESPONSE.bind(ClientEditorResponseLogic::onPlayerInventoryItemEditorResponse);
        NetworkManager.BLOCK_INVENTORY_ITEM_EDITOR_RESPONSE.bind(ClientEditorResponseLogic::onBlockInventoryItemEditorResponse);
        NetworkManager.ENTITY_INVENTORY_ITEM_EDITOR_RESPONSE.bind(ClientEditorResponseLogic::onEntityInventoryItemEditorResponse);
        NetworkManager.BLOCK_EDITOR_RESPONSE.bind(ClientEditorResponseLogic::onBlockEditorResponse);
        NetworkManager.ENTITY_EDITOR_RESPONSE.bind(ClientEditorResponseLogic::onEntityEditorResponse);

        Guapi.registerTheme("vanilla", VanillaTheme.INSTANCE);
        Guapi.setNodeFactory(NodeFactoryImpl.INSTANCE);
        Guapi.setScreenHandler(ScreenHandlerImpl.INSTANCE);
        Guapi.setDefaultLogger(LogManager.getLogger("IBE Editor"));
        Guapi.setExceptionHandler(ModGuapiExceptionHandler.INSTANCE);
    }

    public static void setup() {
        LOGGER.info("Setting up IBE Editor - client");
        ClientConfiguration.load();
        syncGuapiConfig();
        Vault.load();
    }

    public static void syncGuapiConfig() {
        Guapi.setDebugMode(ClientConfiguration.INSTANCE.getGuapiDebugMode());
        Guapi.setTheme(ClientConfiguration.INSTANCE.getGuapiTheme());
    }
}
