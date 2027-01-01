package com.github.franckyi.ibeeditor.common;

import com.github.franckyi.guapi.api.Color;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;

public final class ColoredItemHelper {
    private ColoredItemHelper() {
    }

    public static ItemStack createColoredPotionItem(ResourceLocation potionId, int color) {
        NBTTagCompound data = new NBTTagCompound();
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("Potion", potionId == null ? "minecraft:empty" : potionId.toString());
        if (color != Color.NONE) {
            tag.setInteger("CustomPotionColor", color);
        }
        data.setString("id", "minecraft:potion");
        data.setInteger("Count", 1);
        data.setTag("tag", tag);
        return new ItemStack(data);
    }

    public static ItemStack createColoredArmorItem(ItemStack armorItem, int color) {
        NBTTagCompound data = armorItem.writeToNBT(new NBTTagCompound());
        if (color == Color.NONE) {
            data.getCompoundTag("tag").removeTag("display");
        } else {
            if (!data.hasKey("tag", (byte) 10)) {
                data.setTag("tag", new NBTTagCompound());
            }
            NBTTagCompound tag = data.getCompoundTag("tag");
            if (!tag.hasKey("display", (byte) 10)) {
                tag.setTag("display", new NBTTagCompound());
            }
            NBTTagCompound display = tag.getCompoundTag("display");
            display.setInteger("color", color);
        }
        return new ItemStack(data);
    }
}
