package com.github.franckyi.ibeeditor.client.util.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.LiteralContents;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ItemTooltipNbt {
    private ItemTooltipNbt() {
    }

    public static void writeCustomName(CompoundTag display, MutableComponent value) {
        if (value == null || value.getString().isEmpty()) {
            display.remove(ItemStack.TAG_DISPLAY_NAME);
            return;
        }
        if (!value.getSiblings().isEmpty()
                && value.getContents() instanceof LiteralContents contents
                && contents.text().isEmpty()) {
            value.withStyle(style -> style.withItalic(false));
        }
        display.putString(ItemStack.TAG_DISPLAY_NAME, Component.Serializer.toJson(value));
    }

    public static String serializeLoreLine(MutableComponent value) {
        if (value == null) {
            return Component.Serializer.toJson(Component.empty());
        }
        if (!value.getString().isEmpty()
                && value.getContents() instanceof LiteralContents contents
                && contents.text().isEmpty()
                && !value.getSiblings().isEmpty()) {
            value.withStyle(style -> style.withItalic(false).withColor(ChatFormatting.WHITE));
        }
        return Component.Serializer.toJson(value);
    }

    public static ItemStack createPreviewStack(ItemStack source, MutableComponent name, List<MutableComponent> lore) {
        ItemStack preview = source.copy();
        CompoundTag tag = preview.getTag() == null ? new CompoundTag() : preview.getTag().copy();
        CompoundTag display = tag.contains(ItemStack.TAG_DISPLAY, Tag.TAG_COMPOUND)
                ? tag.getCompound(ItemStack.TAG_DISPLAY).copy()
                : new CompoundTag();
        writeCustomName(display, name == null ? null : name.copy());
        if (lore == null || lore.isEmpty()) {
            display.remove(ItemStack.TAG_LORE);
        } else {
            ListTag loreTag = new ListTag();
            for (MutableComponent line : lore) {
                loreTag.add(StringTag.valueOf(serializeLoreLine(line == null ? null : line.copy())));
            }
            display.put(ItemStack.TAG_LORE, loreTag);
        }
        if (display.isEmpty()) {
            tag.remove(ItemStack.TAG_DISPLAY);
        } else {
            tag.put(ItemStack.TAG_DISPLAY, display);
        }
        if (tag.isEmpty()) {
            preview.setTag(null);
        } else {
            preview.setTag(tag);
        }
        return preview;
    }
}
