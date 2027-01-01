package com.github.franckyi.ibeeditor.common.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public abstract class NetworkHandler<P> {
    private final Class<P> type;
    private final ResourceLocation location;
    private final PacketSerializer<P> serializer;
    private final CustomPacketPayload.Type<Payload<P>> payloadType;
    private final StreamCodec<RegistryFriendlyByteBuf, Payload<P>> codec;

    protected NetworkHandler(Class<P> type, String location, PacketSerializer<P> serializer) {
        this.type = type;
        this.location = ResourceLocation.parse(location);
        this.serializer = serializer;
        this.payloadType = new CustomPacketPayload.Type<>(this.location);
        this.codec = StreamCodec.of(
                (buf, payload) -> serializer.write(payload.packet(), buf),
                buf -> new Payload<>(payloadType, serializer.read(buf)));
    }

    public Class<P> getType() {
        return type;
    }

    public ResourceLocation getLocation() {
        return location;
    }

    public CustomPacketPayload.Type<Payload<P>> getPayloadType() {
        return payloadType;
    }

    public PacketSerializer<P> getSerializer() {
        return serializer;
    }

    public StreamCodec<RegistryFriendlyByteBuf, Payload<P>> getCodec() {
        return codec;
    }

    public Payload<P> createPayload(P packet) {
        return new Payload<>(payloadType, packet);
    }

    public record Payload<P>(CustomPacketPayload.Type<Payload<P>> type, P packet) implements CustomPacketPayload {
    }

    public static class Client<P> extends NetworkHandler<P> {
        // Both sides register the codec. Only the physical client binds the receiver.
        private ClientPacketHandler<P> packetHandler;

        public Client(Class<P> type, String location, PacketSerializer<P> serializer) {
            super(type, location, serializer);
        }

        public void bind(ClientPacketHandler<P> packetHandler) {
            this.packetHandler = packetHandler;
        }

        public ClientPacketHandler<P> getPacketHandler() {
            return packetHandler;
        }

        @FunctionalInterface
        public interface ClientPacketHandler<P> {
            void handle(P packet);
        }
    }

    public static class Server<P> extends NetworkHandler<P> {
        private final ServerPacketHandler<P> packetHandler;

        public Server(Class<P> type, String location, PacketSerializer<P> serializer, ServerPacketHandler<P> packetHandler) {
            super(type, location, serializer);
            this.packetHandler = packetHandler;
        }

        public ServerPacketHandler<P> getPacketHandler() {
            return packetHandler;
        }

        @FunctionalInterface
        public interface ServerPacketHandler<P> {
            void handle(ServerPlayer sender, P packet);
        }
    }
}
