package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import com.github.franckyi.ibeeditor.common.EditorType;
import com.github.franckyi.ibeeditor.common.ServerContext;
import com.github.franckyi.ibeeditor.common.network.EditorCommandPacket;
import com.github.franckyi.ibeeditor.common.network.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class ServerEditorCommandLogic {
    // Clients without the mod also lack its language files.
    private static final MutableComponent MUST_INSTALL = Component.translatableWithFallback(
            "ibeeditor.message.client_mod_required", "You must install IBE Editor to use this command.").withStyle(ChatFormatting.RED);
    private static final MutableComponent DOWNLOAD = Component.translatableWithFallback(
            "ibeeditor.message.download_mod", "Click here to download the mod!")
            .withStyle(style -> style.withClickEvent(new ClickEvent.OpenUrl(java.net.URI.create("https://www.curseforge.com/minecraft/mc-mods/ibe-editor"))))
            .withStyle(ChatFormatting.AQUA, ChatFormatting.UNDERLINE);
    private static final MutableComponent NO_PERMISSION = Component.translatable("ibeeditor.message.creative_only_required").withStyle(ChatFormatting.RED);

    public static int commandOpenEditor(ServerPlayer player, EditorCommandPacket.Target target, EditorType type) {
        if (ServerContext.isClientModded(player)) {
            if (CommonConfiguration.INSTANCE.isCreativeOnly() && !player.isCreative()) {
                player.sendSystemMessage(NO_PERMISSION);
                return 2;
            }
            NetworkManager.sendToClient(player, NetworkManager.EDITOR_COMMAND, new EditorCommandPacket(target, type));
            return 0;
        }
        player.sendSystemMessage(MUST_INSTALL);
        player.sendSystemMessage(DOWNLOAD);
        return 1;
    }
}
