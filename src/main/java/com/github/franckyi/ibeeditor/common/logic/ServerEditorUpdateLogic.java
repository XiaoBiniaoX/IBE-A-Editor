package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonUtil;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.network.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class ServerEditorUpdateLogic {
    public static void onMainHandItemEditorUpdate(ServerPlayer player, MainHandItemEditorPacket.Update response) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        if (!PermissionLogic.validStack(response.getItemStack())) {
            CommonUtil.showTargetError(player, ModTexts.ITEM);
            return;
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, response.getItemStack());
        CommonUtil.showUpdateSuccess(player, ModTexts.ITEM);
    }

    public static void onPlayerInventoryItemEditorUpdate(ServerPlayer player, PlayerInventoryItemEditorPacket.Update response) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        var inventory = player.getInventory();
        updateSlot(player, PermissionLogic.validSlot(inventory, response.getSlot()) ? inventory : null, response.getSlot(), response.getItemStack());
    }

    public static void onBlockInventoryItemEditorUpdate(ServerPlayer player, BlockInventoryItemEditorPacket.Update response) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        var container = PermissionLogic.blockContainer(player, response.getBlockPos(), response.getSlot());
        updateSlot(player, container, response.getSlot(), response.getItemStack());
    }

    public static void onEntityInventoryItemEditorUpdate(ServerPlayer player, EntityInventoryItemEditorPacket.Update response) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ITEM)) return;
        var container = PermissionLogic.entityContainer(player, response.getEntityId(), response.getSlot());
        updateSlot(player, container, response.getSlot(), response.getItemStack());
    }

    private static void updateSlot(ServerPlayer player, Container container, int slot, ItemStack stack) {
        if (container == null || !PermissionLogic.validStack(stack) || stack.getCount() > container.getMaxStackSize(stack)
                || !container.canPlaceItem(slot, stack)) {
            CommonUtil.showTargetError(player, ModTexts.ITEM);
            return;
        }
        container.setItem(slot, stack);
        container.setChanged();
        CommonUtil.showUpdateSuccess(player, ModTexts.ITEM);
    }

    public static void onBlockEditorUpdate(ServerPlayer player, BlockEditorPacket.Update update) {
        if (!PermissionLogic.requirePermission(player, ModTexts.BLOCK)) return;
        var level = player.level();
        var pos = update.getBlockPos();
        var state = update.getBlockState();
        if (!PermissionLogic.canAccessBlock(player, pos) || !level.getBlockState(pos).is(state.getBlock()) || state.isAir()) {
            CommonUtil.showTargetError(player, ModTexts.BLOCK);
            return;
        }
        var blockEntity = level.getBlockEntity(pos);
        var tag = update.getTag();
        if (tag != null && (blockEntity == null || !blockEntity.getType().isValid(state)
                || !BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()).toString().equals(tag.getStringOr("id", "")))) {
            CommonUtil.showTargetError(player, ModTexts.BLOCK);
            return;
        }
        if (level.getBlockState(pos) != state && !level.setBlockAndUpdate(pos, state)) {
            CommonUtil.showTargetError(player, ModTexts.BLOCK);
            return;
        }
        if (tag != null) {
            blockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
            blockEntity.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
        CommonUtil.showUpdateSuccess(player, ModTexts.BLOCK);
    }

    public static void onEntityEditorUpdate(ServerPlayer player, EntityEditorPacket.Update update) {
        if (!PermissionLogic.requirePermission(player, ModTexts.ENTITY)) return;
        var entity = player.level().getEntity(update.getEntityId());
        var tag = update.getTag();
        if (!PermissionLogic.canAccessEntity(player, entity) || tag == null) {
            CommonUtil.showTargetError(player, ModTexts.ENTITY);
            return;
        }
        var pos = tag.read("Pos", Vec3.CODEC).orElse(null);
        var rotation = tag.read("Rotation", Vec2.CODEC).orElse(null);
        var motion = tag.read("Motion", Vec3.CODEC).orElse(Vec3.ZERO);
        if (pos == null || !Double.isFinite(pos.lengthSqr()) || !Double.isFinite(motion.lengthSqr())
                || rotation == null || !Float.isFinite(rotation.x) || !Float.isFinite(rotation.y)) {
            CommonUtil.showTargetError(player, ModTexts.ENTITY);
            return;
        }
        tag.remove("UUID"); // Keep the server identity throughout load, including mod callbacks.
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), tag));
        CommonUtil.showUpdateSuccess(player, ModTexts.ENTITY);
    }

}
