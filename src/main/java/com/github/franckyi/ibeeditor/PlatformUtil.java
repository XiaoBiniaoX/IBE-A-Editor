package com.github.franckyi.ibeeditor;

import com.github.franckyi.ibeeditor.common.network.NetworkHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.nio.file.Path;

public final class PlatformUtil {
    public static Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    record Message<P>(CustomPacketPayload.Type<Message<P>> type, P value) implements CustomPacketPayload {
        Message(NetworkHandler<P> handler, P value) {
            this(payloadType(handler), value);
        }
    }

    static <P> CustomPacketPayload.Type<Message<P>> payloadType(NetworkHandler<P> handler) {
        return new CustomPacketPayload.Type<>(handler.getLocation());
    }

    private static <P> StreamCodec<RegistryFriendlyByteBuf, Message<P>> codec(NetworkHandler<P> handler) {
        var serializer = handler.getSerializer();
        return StreamCodec.of((buf, msg) -> serializer.write(msg.value(), buf),
                buf -> new Message<>(handler, serializer.read(buf)));
    }

    public static <P> void sendToClient(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
        if (NetworkRegistry.hasChannel(player.connection, handler.getLocation())) {
            PacketDistributor.sendToPlayer(player, new Message<>(handler, packet));
        }
    }

    public static <P> void registerServerHandler(PayloadRegistrar registrar, NetworkHandler.Server<P> handler) {
        registrar.playToServer(payloadType(handler), codec(handler),
                (msg, ctx) -> handler.getPacketHandler().handle((ServerPlayer) ctx.player(), msg.value()));
    }

    public static <P> void registerClientboundPayload(PayloadRegistrar registrar, NetworkHandler.Client<P> handler) {
        registrar.playToClient(payloadType(handler), codec(handler));
    }
}
