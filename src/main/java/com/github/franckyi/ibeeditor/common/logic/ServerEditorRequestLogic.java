package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonUtil;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.network.*;
import net.minecraft.server.level.ServerPlayer;

public final class ServerEditorRequestLogic {
    public static void onMainHandItemEditorRequest(ServerPlayer player, MainHandItemEditorPacket.Request request) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        NetworkManager.sendToClient(player, NetworkManager.MAIN_HAND_ITEM_EDITOR_RESPONSE, new MainHandItemEditorPacket.Response(request, true, player.getMainHandItem()));
    }

    public static void onPlayerInventoryItemEditorRequest(ServerPlayer player, PlayerInventoryItemEditorPacket.Request request) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        if (!PermissionLogic.validSlot(player.getInventory(), request.getSlot())) {
            CommonUtil.showTargetError(player, ModTexts.ITEM);
            return;
        }
        NetworkManager.sendToClient(player, NetworkManager.PLAYER_INVENTORY_ITEM_EDITOR_RESPONSE, new PlayerInventoryItemEditorPacket.Response(request, true, player.getInventory().getItem(request.getSlot())));
    }

    public static void onBlockInventoryItemEditorRequest(ServerPlayer player, BlockInventoryItemEditorPacket.Request request) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        var container = PermissionLogic.blockContainer(player, request.getBlockPos(), request.getSlot());
        if (container != null) {
            NetworkManager.sendToClient(player, NetworkManager.BLOCK_INVENTORY_ITEM_EDITOR_RESPONSE, new BlockInventoryItemEditorPacket.Response(request, true, container.getItem(request.getSlot())));
        } else {
            CommonUtil.showTargetError(player, ModTexts.ITEM);
        }
    }

    public static void onEntityInventoryItemEditorRequest(ServerPlayer player, EntityInventoryItemEditorPacket.Request request) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        var container = PermissionLogic.entityContainer(player, request.getEntityId(), request.getSlot());
        if (container != null) {
            NetworkManager.sendToClient(player, NetworkManager.ENTITY_INVENTORY_ITEM_EDITOR_RESPONSE, new EntityInventoryItemEditorPacket.Response(request, true, container.getItem(request.getSlot())));
        } else {
            CommonUtil.showTargetError(player, ModTexts.ITEM);
        }
    }

    public static void onBlockEditorRequest(ServerPlayer player, BlockEditorPacket.Request request) {
        if (!PermissionLogic.requirePermission(player, ModTexts.BLOCK)) return;
        if (!PermissionLogic.canAccessBlock(player, request.getBlockPos())) {
            CommonUtil.showTargetError(player, ModTexts.BLOCK);
            return;
        }
        var level = player.level();
        var blockState = level.getBlockState(request.getBlockPos());
        var blockEntity = level.getBlockEntity(request.getBlockPos());
        var tag = blockEntity == null ? null : blockEntity.saveWithFullMetadata(level.registryAccess());
        NetworkManager.sendToClient(player, NetworkManager.BLOCK_EDITOR_RESPONSE, new BlockEditorPacket.Response(request, true, blockState, tag));
    }

    public static void onEntityEditorRequest(ServerPlayer player, EntityEditorPacket.Request request) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ENTITY)) return;
        var entity = player.level().getEntity(request.getEntityId());
        if (!PermissionLogic.canAccessEntity(player, entity)) {
            CommonUtil.showTargetError(player, ModTexts.ENTITY);
            return;
        }
        var tag = CommonUtil.saveEntity(entity);
        NetworkManager.sendToClient(player, NetworkManager.ENTITY_EDITOR_RESPONSE, new EntityEditorPacket.Response(request, true, tag));
    }
}
