package com.github.franckyi.ibeeditor;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.network.CommonListenerCookie;
import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import com.github.franckyi.ibeeditor.common.CommonUtil;
import com.github.franckyi.ibeeditor.common.EditorType;
import com.github.franckyi.ibeeditor.common.item.ModifierEditor;
import com.github.franckyi.ibeeditor.common.logic.PermissionLogic;
import com.github.franckyi.ibeeditor.common.logic.ServerEditorUpdateLogic;
import com.github.franckyi.ibeeditor.common.logic.ServerVaultActionLogic;
import com.github.franckyi.ibeeditor.common.network.BlockInventoryItemEditorPacket;
import com.github.franckyi.ibeeditor.common.network.EntityEditorPacket;
import com.github.franckyi.ibeeditor.common.network.GiveVaultItemPacket;
import com.github.franckyi.ibeeditor.common.network.MainHandItemEditorPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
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
                "default_modifiers", EditorGameTests::defaultModifiers,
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
        return player;
    }

    private static void permissions(GameTestHelper helper) {
        var config = CommonConfiguration.INSTANCE;
        boolean original = config.isCreativeOnly();
        int level = config.getPermissionLevel();
        var player = connectedPlayer(helper);
        try {
            config.setCreativeOnly(true);
            player.setGameMode(GameType.SURVIVAL);
            helper.assertTrue(!PermissionLogic.hasPermission(player), "survival accepted in creative-only mode");
            var grant = new GiveVaultItemPacket(new ItemStack(Items.APPLE));
            ServerVaultActionLogic.onGiveVaultItem(player, grant);
            helper.assertTrue(player.getInventory().isEmpty(), "survival player received a vault item in creative-only mode");
            var request = new MainHandItemEditorPacket.Request(EditorType.STANDARD);
            var response = new MainHandItemEditorPacket.Response(request, true, ItemStack.EMPTY);
            var change = new MainHandItemEditorPacket.Update(response, new ItemStack(Items.APPLE, 5));
            ServerEditorUpdateLogic.onMainHandItemEditorUpdate(player, change);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "survival edit was accepted");
            player.setGameMode(GameType.CREATIVE);
            helper.assertTrue(PermissionLogic.hasPermission(player), "creative rejected");
            config.setPermissionLevel(4);
            ServerEditorUpdateLogic.onMainHandItemEditorUpdate(player, change);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "insufficient command level accepted");
            config.setPermissionLevel(0);
            ServerEditorUpdateLogic.onMainHandItemEditorUpdate(player, change);
            helper.assertTrue(player.getMainHandItem().getCount() == 5, "permitted edit failed");
        } finally {
            config.setCreativeOnly(original);
            config.setPermissionLevel(level);
            player.level().getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    private static void defaultModifiers(GameTestHelper helper) {
        var sword = new ItemStack(Items.DIAMOND_SWORD);
        var data = new CompoundTag();
        var editor = ModifierEditor.from(sword, data, helper.getLevel().registryAccess());
        helper.assertTrue(editor.getSnapshots().stream().anyMatch(modifier ->
                modifier.getAttributeName().equals("minecraft:attack_damage") && modifier.getAmount() > 0),
                "default sword damage modifier missing on the server");
        helper.assertTrue(data.isEmpty(), "reading default modifiers changed the saved item");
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
            var data = chest.saveWithFullMetadata(player.registryAccess());
            var copy = (ChestBlockEntity) BlockEntity.loadStatic(chest.getBlockPos(), chest.getBlockState(), data, player.registryAccess());
            helper.assertTrue(copy.getItem(1).getCount() == 17 && copy.getItem(0).getCount() == 7, "wrong container slot after reload");
            var inventory = player.getInventory();
            for (int i = 0; i < 36; i++) inventory.setItem(i, new ItemStack(Items.STONE));
            ServerVaultActionLogic.onGiveVaultItem(player, new GiveVaultItemPacket(new ItemStack(Items.APPLE)));
            for (int i = 0; i < 36; i++) helper.assertTrue(inventory.getItem(i).is(Items.STONE), "full inventory overwritten");
        } finally {
            player.level().getServer().getPlayerList().remove(player);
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
            ServerEditorUpdateLogic.onEntityEditorUpdate(player, new EntityEditorPacket.Update(response, changed));
            helper.assertTrue(pig.getHealth() == 6 && pig.getUUID().equals(id), "entity health or identity changed incorrectly");
        } finally {
            pig.discard();
            player.level().getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }
}
