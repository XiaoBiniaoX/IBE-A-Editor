package com.github.franckyi.ibeeditor.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public record GiveVaultItemPacket(ItemStack itemStack) {
    public static final PacketSerializer<GiveVaultItemPacket> SERIALIZER = new PacketSerializer<>() {
        @Override
        public void write(GiveVaultItemPacket obj, RegistryFriendlyByteBuf buf) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, obj.itemStack);
        }

        @Override
        public GiveVaultItemPacket read(RegistryFriendlyByteBuf buf) {
            return new GiveVaultItemPacket(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
        }
    };
}
