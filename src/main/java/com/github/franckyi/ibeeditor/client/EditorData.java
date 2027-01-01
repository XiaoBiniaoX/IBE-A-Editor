package com.github.franckyi.ibeeditor.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public final class EditorData {
    public static <T> Tag encode(Codec<T> codec, T value) {
        var ops = Minecraft.getInstance().level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        return codec.encodeStart(ops, value).getOrThrow();
    }

    public static CompoundTag effect(CompoundTag base, String id, int amp, int duration, boolean ambient, boolean particles, boolean icon) {
        var tag = base.copy();
        tag.putString("id", id);
        if (amp == 0) tag.remove("amplifier"); else tag.putInt("amplifier", amp);
        if (duration == 0) tag.remove("duration"); else tag.putInt("duration", duration);
        if (!ambient) tag.remove("ambient"); else tag.putBoolean("ambient", true);
        if (particles) tag.remove("show_particles"); else tag.putBoolean("show_particles", false);
        tag.putBoolean("show_icon", icon);
        return tag;
    }

    public static CompoundTag save(ItemStack stack) {
        return (CompoundTag) encode(ItemStack.OPTIONAL_CODEC, stack);
    }

    public static DataResult<ItemStack> parse(CompoundTag tag) {
        if (tag.contains("Count") || tag.contains("tag")) {
            return DataResult.error(() -> Component.translatable("ibeeditor.message.legacy_item").getString());
        }
        var ops = Minecraft.getInstance().level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        return ItemStack.CODEC.parse(ops, tag).flatMap(ItemStack::validateStrict);
    }

    public static MutableComponent text(Tag tag) {
        if (tag == null) return null;
        var ops = Minecraft.getInstance().level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        return ComponentSerialization.CODEC.parse(ops, tag).result().map(Component::copy).orElse(null);
    }

    public static void writeText(CompoundTag tag, String key, Component value) {
        if (value == null || value.getString().isEmpty()) tag.remove(key);
        else tag.put(key, encode(ComponentSerialization.CODEC, value));
    }
}
