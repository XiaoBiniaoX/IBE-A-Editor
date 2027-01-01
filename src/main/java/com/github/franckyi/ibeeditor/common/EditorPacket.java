package com.github.franckyi.ibeeditor.common;

import com.github.franckyi.ibeeditor.client.ClientEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import net.minecraft.nbt.*;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import java.io.*;
import java.util.Arrays;
import java.util.List;

public final class EditorPacket implements IMessage {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("ibeeditor");
    private static final int MAX_BYTES = 30 * 1024;
    private static final List<String> ACTIONS = Arrays.asList("open", "save", "give", "cancel", "command", "edit", "result");
    private static final AttributeKey<Window> LIMIT = AttributeKey.valueOf("ibeeditor:requests");
    private static final class Window {
        final long start = System.nanoTime();
        int count;
    }
    private byte[] payload;
    public String action;
    public NBTTagCompound data;

    public EditorPacket() {}

    public EditorPacket(String action, NBTTagCompound data) {
        this.action = action;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            CompressedStreamTools.write(data, new DataOutputStream(bytes));
            if (bytes.size() <= MAX_BYTES) payload = bytes.toByteArray();
        } catch (IOException tooLong) {
            // The NBT writer also limits the encoded length of a single UTF string.
        }
    }

    public boolean fits() { return payload != null; }

    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(ACTIONS.indexOf(action));
        buffer.writeBytes(payload);
    }

    public void fromBytes(ByteBuf buffer) {
        if (buffer.readableBytes() < 5 || buffer.readableBytes() > MAX_BYTES + 1) return;
        int code = buffer.readUnsignedByte();
        if (code >= ACTIONS.size()) return;
        action = ACTIONS.get(code);
        payload = new byte[buffer.readableBytes()];
        buffer.readBytes(payload);
    }

    // Decode client NBT only on the server thread, after checking the sender's permissions.
    boolean decode() {
        DataInputStream input = new DataInputStream(new ByteArrayInputStream(payload));
        try {
            data = CompressedStreamTools.read(input, new NBTSizeTracker(512 * 1024));
            return input.available() == 0;
        } catch (IOException | RuntimeException invalid) {
            return false;
        }
    }

    public static void register() {
        CHANNEL.registerMessage((msg, ctx) -> {
            if (!msg.fits() || ACTIONS.indexOf(msg.action) >= 4) return null;
            NetHandlerPlayServer handler = ctx.getServerHandler();
            Attribute<Window> limit = handler.netManager.channel().attr(LIMIT);
            Window window = limit.get();
            if (window == null || System.nanoTime() - window.start >= 1_000_000_000L) limit.set(window = new Window());
            if (++window.count > 12) return null;
            EntityPlayerMP player = handler.player;
            player.server.addScheduledTask(() -> {
                if (handler.netManager.isChannelOpen() && handler.player == player &&
                        player.server.getPlayerList().getPlayerByUUID(player.getUniqueID()) == player) EditorServer.handle(player, msg);
            });
            return null;
        }, EditorPacket.class, 0, Side.SERVER);
        CHANNEL.registerMessage((msg, ctx) -> {
            if (msg.fits() && ACTIONS.indexOf(msg.action) >= 4 && msg.decode()) ClientEvents.receive(msg);
            return null;
        }, EditorPacket.class, 1, Side.CLIENT);
    }
}
