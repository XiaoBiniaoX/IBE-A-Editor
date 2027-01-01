package com.github.franckyi.ibeeditor.common;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.entity.Entity;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

public class CommonUtil {
    public static CompoundTag saveEntity(Entity entity) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        if (!entity.save(output)) entity.saveWithoutId(output);
        return output.buildResult();
    }

    public static void showMessage(Player player, Component component) {
        player.sendSystemMessage(component);
    }

    public static void showUpdateSuccess(Player player, MutableComponent component) {
        showMessage(player, ModTexts.Messages.successUpdate(component));
    }

    public static void showTargetError(Player player, MutableComponent component) {
        showMessage(player, ModTexts.Messages.errorNoTargetFound(component));
    }

    public static void showPermissionError(Player player, MutableComponent component) {
        showMessage(player, ModTexts.Messages.errorPermissionDenied(component));
    }

    public static void showVaultItemGiveSuccess(Player player) {
        showMessage(player, ModTexts.Messages.VAULT_ITEM_GIVE_SUCCESS);
    }
}
