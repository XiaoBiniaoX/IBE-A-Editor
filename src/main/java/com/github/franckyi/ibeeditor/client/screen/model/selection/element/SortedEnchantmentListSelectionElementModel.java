package com.github.franckyi.ibeeditor.client.screen.model.selection.element;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class SortedEnchantmentListSelectionElementModel extends EnchantmentListSelectionElementModel {
    private final boolean curse;
    private final boolean canApply;

    public SortedEnchantmentListSelectionElementModel(Enchantment enchantment, ResourceLocation id, ItemStack icon, boolean curse, boolean canApply) {
        super(enchantment.description().getString(), id, enchantment, icon);
        this.curse = curse;
        this.canApply = canApply;
    }

    public boolean isCurse() {
        return curse;
    }

    public boolean canApply() {
        return canApply;
    }

    public int getMaxLevel() {
        return getEnchantment().getMaxLevel();
    }

    @Override
    public Type getType() {
        return Type.ENCHANTMENT;
    }
}
