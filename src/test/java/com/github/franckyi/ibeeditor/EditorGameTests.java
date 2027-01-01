package com.github.franckyi.ibeeditor;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import java.util.Optional;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.network.CommonListenerCookie;
import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import com.github.franckyi.ibeeditor.common.CommonUtil;
import com.github.franckyi.ibeeditor.common.EditorType;
import com.github.franckyi.ibeeditor.common.logic.PermissionLogic;
import com.github.franckyi.ibeeditor.common.logic.ServerEditorUpdateLogic;
import com.github.franckyi.ibeeditor.common.logic.ServerVaultActionLogic;
import com.github.franckyi.ibeeditor.common.network.BlockEditorPacket;
import com.github.franckyi.ibeeditor.common.network.BlockInventoryItemEditorPacket;
import com.github.franckyi.ibeeditor.common.network.EntityEditorPacket;
import com.github.franckyi.ibeeditor.common.network.GiveVaultItemPacket;
import com.github.franckyi.ibeeditor.common.network.MainHandItemEditorPacket;
import com.github.franckyi.ibeeditor.common.network.PlayerInventoryItemEditorPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Map;
import java.util.function.Consumer;

@Mod("ibeeditor")
public final class EditorGameTests {
    public EditorGameTests(IEventBus bus) {
        var tests = DeferredRegister.create(BuiltInRegistries.TEST_FUNCTION, "ibeeditor");
        Map<String, Consumer<GameTestHelper>> cases = Map.of(
                "permissions", EditorGameTests::permissions,
                "inventory_limits", EditorGameTests::inventoryLimits,
                "block_access", EditorGameTests::blockAccess,
                "chest_slot", EditorGameTests::chestSlot,
                "entity_data", EditorGameTests::entityData);
        cases.forEach((name, test) -> tests.register(name, () -> test));
        tests.register(bus);
        bus.addListener((RegisterGameTestsEvent event) -> {
            var environment = event.registerEnvironment(Identifier.parse("ibeeditor:verification"));
            for (var test : tests.getEntries()) {
                var data = new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 100, 0, true);
                event.registerTest(test.getId(), new FunctionGameTestInstance(test.getKey(), data));
            }
        });
    }

    // GameTestHelper's connected mock hardcodes CREATIVE; the mode must be switchable here.
    private static ServerPlayer connectedPlayer(GameTestHelper helper) {
        var level = helper.getLevel();
        var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "ibe-test"), false);
        var player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        var pos = helper.absolutePos(new BlockPos(1, 1, 2));
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        return player;
    }

    private static void grantOwner(ServerPlayer player) {
        player.level().getServer().getPlayerList().op(player.nameAndId(), Optional.of(LevelBasedPermissionSet.OWNER), Optional.empty());
    }

    private static void disconnect(ServerPlayer player) {
        var players = player.level().getServer().getPlayerList();
        players.deop(player.nameAndId());
        players.remove(player);
    }

    private static void permissions(GameTestHelper helper) {
        var config = CommonConfiguration.INSTANCE;
        boolean original = config.isCreativeOnly();
        int level = config.getPermissionLevel();
        var player = connectedPlayer(helper);
        try {
            helper.assertTrue(level == 4, "unexpected default permission");
            player.setGameMode(GameType.CREATIVE);
            var grant = new GiveVaultItemPacket(new ItemStack(Items.APPLE));
            var request = new MainHandItemEditorPacket.Request(EditorType.STANDARD);
            var response = new MainHandItemEditorPacket.Response(request, true, ItemStack.EMPTY);
            var change = new MainHandItemEditorPacket.Update(response, new ItemStack(Items.APPLE, 5));
            for (int configured : new int[]{4, 0, 1, -1, 5}) {
                config.setPermissionLevel(configured);
                helper.assertTrue(!PermissionLogic.hasPermission(player), "unprivileged creative player accepted: " + configured);
                ServerEditorUpdateLogic.onMainHandItemEditorUpdate(player, change);
                ServerVaultActionLogic.onGiveVaultItem(player, grant);
                helper.assertTrue(player.getInventory().isEmpty(), "unprivileged player received an item");
            }
            config.setPermissionLevel(4);
            grantOwner(player);
            config.setCreativeOnly(true);
            player.setGameMode(GameType.SURVIVAL);
            helper.assertTrue(!PermissionLogic.hasPermission(player), "survival accepted in creative-only mode");
            ServerVaultActionLogic.onGiveVaultItem(player, grant);
            helper.assertTrue(player.getInventory().isEmpty(), "survival player received a vault item in creative-only mode");
            ServerEditorUpdateLogic.onMainHandItemEditorUpdate(player, change);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "survival edit was accepted");
            player.setGameMode(GameType.CREATIVE);
            helper.assertTrue(PermissionLogic.hasPermission(player), "creative rejected");
            ServerEditorUpdateLogic.onMainHandItemEditorUpdate(player, change);
            helper.assertTrue(player.getMainHandItem().getCount() == 5, "permitted edit failed");
            player.level().getServer().getPlayerList().deop(player.nameAndId());
            ServerEditorUpdateLogic.onMainHandItemEditorUpdate(player, new MainHandItemEditorPacket.Update(response, new ItemStack(Items.STONE)));
            helper.assertTrue(player.getMainHandItem().is(Items.APPLE), "saved after permission was revoked");
        } finally {
            config.setCreativeOnly(original);
            config.setPermissionLevel(level);
            disconnect(player);
        }
        helper.succeed();
    }

    private static void inventoryLimits(GameTestHelper helper) {
        var player = connectedPlayer(helper);
        try {
            grantOwner(player);
            var stack = new ItemStack(Items.APPLE, 80);
            var hand = new MainHandItemEditorPacket.Response(new MainHandItemEditorPacket.Request(EditorType.STANDARD), true, ItemStack.EMPTY);
            ServerEditorUpdateLogic.onMainHandItemEditorUpdate(player, new MainHandItemEditorPacket.Update(hand, stack));
            ServerVaultActionLogic.onGiveVaultItem(player, new GiveVaultItemPacket(stack));
            for (int slot : new int[]{-1, 1, player.getInventory().getContainerSize()}) {
                var request = new PlayerInventoryItemEditorPacket.Request(EditorType.STANDARD, slot, false);
                var response = new PlayerInventoryItemEditorPacket.Response(request, true, ItemStack.EMPTY);
                ServerEditorUpdateLogic.onPlayerInventoryItemEditorUpdate(player,
                        new PlayerInventoryItemEditorPacket.Update(response, slot == 1 ? stack : new ItemStack(Items.STONE)));
            }
            helper.assertTrue(player.getInventory().isEmpty(), "invalid item or inventory slot accepted");
        } finally {
            disconnect(player);
        }
        helper.succeed();
    }

    private static void blockAccess(GameTestHelper helper) {
        var local = new BlockPos(1, 1, 1);
        helper.setBlock(local, Blocks.CHEST);
        var chest = helper.getBlockEntity(local, ChestBlockEntity.class);
        var player = connectedPlayer(helper);
        try {
            var pos = chest.getBlockPos();
            var request = new BlockEditorPacket.Request(EditorType.STANDARD, pos);
            var state = chest.getBlockState();
            var tag = chest.saveWithFullMetadata(player.registryAccess());
            var response = new BlockEditorPacket.Response(request, true, state, tag);
            var changed = new BlockEditorPacket.Update(response, state.rotate(net.minecraft.world.level.block.Rotation.CLOCKWISE_90), tag);
            ServerEditorUpdateLogic.onBlockEditorUpdate(player, changed);
            helper.assertTrue(chest.getBlockState() == state, "unauthorized block edit");
            grantOwner(player);
            ServerEditorUpdateLogic.onBlockEditorUpdate(player, new BlockEditorPacket.Update(response, Blocks.STONE.defaultBlockState(), null));
            helper.assertTrue(player.level().getBlockEntity(pos) == chest, "block type replaced");
            player.setPos(pos.getX() + 20, pos.getY(), pos.getZ());
            ServerEditorUpdateLogic.onBlockEditorUpdate(player, changed);
            helper.assertTrue(chest.getBlockState() == state, "distant block edit");
            player.setPos(pos.getX(), pos.getY(), pos.getZ() + 1);
            ServerEditorUpdateLogic.onBlockEditorUpdate(player, changed);
            helper.assertTrue(chest.getBlockState() == changed.getBlockState(), "local block edit failed");
        } finally {
            disconnect(player);
        }
        helper.succeed();
    }

    private static void chestSlot(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.CHEST);
        var chest = helper.getBlockEntity(pos, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.GOLD_INGOT, 7));
        var player = connectedPlayer(helper);
        try {
            var request = new BlockInventoryItemEditorPacket.Request(EditorType.STANDARD, 1, helper.absolutePos(pos));
            var response = new BlockInventoryItemEditorPacket.Response(request, true, ItemStack.EMPTY);
            ServerEditorUpdateLogic.onBlockInventoryItemEditorUpdate(player,
                    new BlockInventoryItemEditorPacket.Update(response, new ItemStack(Items.APPLE, 17)));
            helper.assertTrue(chest.getItem(1).isEmpty(), "unauthorized chest edit");
            grantOwner(player);
            var invalid = new BlockInventoryItemEditorPacket.Request(EditorType.STANDARD, chest.getContainerSize(), chest.getBlockPos());
            ServerEditorUpdateLogic.onBlockInventoryItemEditorUpdate(player, new BlockInventoryItemEditorPacket.Update(
                    new BlockInventoryItemEditorPacket.Response(invalid, true, ItemStack.EMPTY), new ItemStack(Items.APPLE)));
            ServerEditorUpdateLogic.onBlockInventoryItemEditorUpdate(player,
                    new BlockInventoryItemEditorPacket.Update(response, new ItemStack(Items.APPLE, 17)));
            var data = chest.saveWithFullMetadata(player.registryAccess());
            var copy = (ChestBlockEntity) BlockEntity.loadStatic(chest.getBlockPos(), chest.getBlockState(), data, player.registryAccess());
            helper.assertTrue(copy.getItem(1).getCount() == 17 && copy.getItem(0).getCount() == 7, "wrong container slot after reload");
            var inventory = player.getInventory();
            for (int i = 0; i < 36; i++) inventory.setItem(i, new ItemStack(Items.STONE));
            ServerVaultActionLogic.onGiveVaultItem(player, new GiveVaultItemPacket(new ItemStack(Items.APPLE)));
            for (int i = 0; i < 36; i++) helper.assertTrue(inventory.getItem(i).is(Items.STONE), "full inventory overwritten");
        } finally {
            disconnect(player);
        }
        helper.succeed();
    }

    private static void entityData(GameTestHelper helper) {
        var pig = helper.spawn(EntityTypes.PIG, 1, 1, 1);
        var id = pig.getUUID();
        var original = CommonUtil.saveEntity(pig);
        var changed = original.copy();
        changed.putFloat("Health", 6.0F);
        changed.remove("UUID");
        var player = connectedPlayer(helper);
        try {
            var request = new EntityEditorPacket.Request(EditorType.STANDARD, pig.getId());
            var response = new EntityEditorPacket.Response(request, true, original);
            float health = pig.getHealth();
            ServerEditorUpdateLogic.onEntityEditorUpdate(player, new EntityEditorPacket.Update(response, changed));
            helper.assertTrue(pig.getHealth() == health, "unauthorized entity edit");
            grantOwner(player);
            player.setPos(pig.getX() + 20, pig.getY(), pig.getZ());
            ServerEditorUpdateLogic.onEntityEditorUpdate(player, new EntityEditorPacket.Update(response, changed));
            helper.assertTrue(pig.getHealth() == health, "distant entity edit");
            player.setPos(pig.getX() + 1, pig.getY(), pig.getZ());
            changed.store("UUID", net.minecraft.core.UUIDUtil.CODEC, UUID.randomUUID());
            ServerEditorUpdateLogic.onEntityEditorUpdate(player, new EntityEditorPacket.Update(response, changed));
            helper.assertTrue(pig.getHealth() == 6 && pig.getUUID().equals(id), "entity health or identity changed incorrectly");
        } finally {
            pig.discard();
            disconnect(player);
        }
        helper.succeed();
    }
}
