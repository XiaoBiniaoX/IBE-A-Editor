package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonUtil;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.network.GiveVaultItemPacket;
import net.minecraft.server.level.ServerPlayer;

public class ServerVaultActionLogic {
    public static void onGiveVaultItem(ServerPlayer player, GiveVaultItemPacket response) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        var stack = response.itemStack();
        if (!PermissionLogic.validStack(stack)) return;
        var inventory = player.getInventory();
        int slot = inventory.getFreeSlot();
        if (slot < 0) {
            CommonUtil.showMessage(player, net.minecraft.network.chat.Component.translatable("ibeeditor.gui.inventory_full"));
            return;
        }
        inventory.setItem(slot, stack.copy());
        inventory.setChanged();
        CommonUtil.showVaultItemGiveSuccess(player);
    }
}
