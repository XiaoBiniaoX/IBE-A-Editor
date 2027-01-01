package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import com.github.franckyi.ibeeditor.common.CommonUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public final class PermissionLogic {
    public static Permission.HasCommandLevel requiredPermission(MinecraftServer server) {
        int level = CommonConfiguration.INSTANCE.getPermissionLevel();
        // Legacy configs defaulted to 0. Never carry that access into a shared world.
        if (level < 2 && (!server.isSingleplayer() || server.isPublished())) level = 4;
        return new Permission.HasCommandLevel(PermissionLevel.byId(level));
    }

    public static boolean hasPermission(ServerPlayer player) {
        return player.permissions().hasPermission(requiredPermission(player.level().getServer()))
                && (!CommonConfiguration.INSTANCE.isCreativeOnly() || player.isCreative());
    }

    static boolean requirePermission(ServerPlayer player, MutableComponent target) {
        if (hasPermission(player)) return true;
        if (CommonConfiguration.INSTANCE.isCreativeOnly() && !player.isCreative()) {
            player.sendSystemMessage(Component.translatable("ibeeditor.message.creative_only_required").withStyle(ChatFormatting.RED));
        } else {
            CommonUtil.showPermissionError(player, target);
        }
        return false;
    }

    static boolean canAccessBlock(ServerPlayer player, BlockPos pos) {
        var level = player.level();
        return player.isWithinBlockInteractionRange(pos, 0) && level.isLoaded(pos) && player.mayInteract(level, pos);
    }

    static boolean canAccessEntity(ServerPlayer player, Entity entity) {
        return entity == player || (entity != null && player.isWithinEntityInteractionRange(entity, 0)
                && (!(entity instanceof ServerPlayer) || player.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.OWNERS))));
    }

    static boolean validSlot(Container container, int slot) {
        return slot >= 0 && slot < container.getContainerSize();
    }

    static boolean validStack(ItemStack stack) {
        return !stack.isEmpty() && ItemStack.validateStrict(stack).isSuccess();
    }

    static Container blockContainer(ServerPlayer player, BlockPos pos, int slot) {
        if (canAccessBlock(player, pos) && player.level().getBlockEntity(pos) instanceof Container container
                && validSlot(container, slot) && container.stillValid(player)) return container;
        return null;
    }

    static Container entityContainer(ServerPlayer player, int id, int slot) {
        var entity = player.level().getEntity(id);
        if (entity instanceof Container container && canAccessEntity(player, entity)
                && validSlot(container, slot) && container.stillValid(player)) return container;
        return null;
    }
}
