package com.github.franckyi.ibeeditor;

import com.github.franckyi.ibeeditor.common.network.NetworkHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.nio.file.Path;

public final class PlatformUtil {
    public static Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static <P> void sendToServer(NetworkHandler.Server<P> handler, P packet) {
        PacketDistributor.sendToServer(handler.createPayload(packet));
    }

    public static <P> void sendToClient(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
        PacketDistributor.sendToPlayer(player, handler.createPayload(packet));
    }

    public static <P> void registerServerHandler(PayloadRegistrar registrar, NetworkHandler.Server<P> handler) {
        registrar.playToServer(handler.getPayloadType(), handler.getCodec(), (payload, context) ->
                handler.getPacketHandler().handle((ServerPlayer) context.player(), payload.packet()));
    }

    public static <P> void registerClientHandler(PayloadRegistrar registrar, NetworkHandler.Client<P> handler) {
        registrar.playToClient(handler.getPayloadType(), handler.getCodec(), (payload, context) ->
                handler.getPacketHandler().handle(payload.packet()));
    }
}
