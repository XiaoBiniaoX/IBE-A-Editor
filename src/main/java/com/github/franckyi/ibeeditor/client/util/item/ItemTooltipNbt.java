package com.github.franckyi.ibeeditor.client.util.item;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.item.ItemStack;

import java.util.List;

public final class ItemTooltipNbt {
    private ItemTooltipNbt() {
    }

    public static void writeCustomName(NBTTagCompound display, Component value) {
        if (value == null || value.getString().isEmpty()) {
            display.removeTag("Name");
            return;
        }
        display.setString("Name", value.formatted());
    }

    public static String serializeLoreLine(Component value) {
        if (value == null) {
            return "";
        }
        return value.formatted();
    }

    public static ItemStack createPreviewStack(ItemStack source, Component name, List<Component> lore) {
        ItemStack preview = source.copy();
        NBTTagCompound tag = preview.getTagCompound() == null ? new NBTTagCompound() : preview.getTagCompound().copy();
        NBTTagCompound display = tag.hasKey("display", (byte) 10)
                ? tag.getCompoundTag("display").copy()
                : new NBTTagCompound();
        writeCustomName(display, name == null ? null : name.copy());
        if (lore == null || lore.isEmpty()) {
            display.removeTag("Lore");
        } else {
            NBTTagList loreTag = new NBTTagList();
            for (Component line : lore) {
                loreTag.appendTag(new NBTTagString(serializeLoreLine(line == null ? null : line.copy())));
            }
            display.setTag("Lore", loreTag);
        }
        if (display.isEmpty()) {
            tag.removeTag("display");
        } else {
            tag.setTag("display", display);
        }
        if (tag.isEmpty()) {
            preview.setTagCompound(null);
        } else {
            preview.setTagCompound(tag);
        }
        return preview;
    }
}
