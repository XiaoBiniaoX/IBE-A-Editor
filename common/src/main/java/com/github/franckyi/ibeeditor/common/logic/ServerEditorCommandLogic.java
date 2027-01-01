package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import com.github.franckyi.ibeeditor.common.EditorType;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.ServerContext;
import com.github.franckyi.ibeeditor.common.network.EditorCommandPacket;
import com.github.franckyi.ibeeditor.common.network.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class ServerEditorCommandLogic {
    private static final MutableComponent MUST_INSTALL = Component.translatableWithFallback("ibeeditor.message.install_required",
            "You must install IBE Editor to use this command.").withStyle(ChatFormatting.RED);
    private static final MutableComponent DOWNLOAD = Component.translatableWithFallback("ibeeditor.message.download",
            "Click here to download the mod!").withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL,
            "https://www.curseforge.com/minecraft/mc-mods/ibe-editor"))).withStyle(ChatFormatting.AQUA, ChatFormatting.UNDERLINE);

    public static int commandOpenEditor(ServerPlayer player, EditorCommandPacket.Target target, EditorType type) {
        if (ServerContext.isClientModded(player)) {
            if (CommonConfiguration.INSTANCE.isCreativeOnly() && !player.isCreative()) {
                player.displayClientMessage(ModTexts.Messages.NO_PERMISSION, false);
                return 2;
            }
            NetworkManager.sendToClient(player, NetworkManager.EDITOR_COMMAND, new EditorCommandPacket(target, type));
            return 0;
        }
        player.displayClientMessage(MUST_INSTALL, false);
        player.displayClientMessage(DOWNLOAD, false);
        return 1;
    }
}
