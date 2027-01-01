package com.github.franckyi.ibeeditor.client.screen.model.selection.element;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

public class EnchantmentListSelectionElementModel extends ItemListSelectionElementModel {
    private final Enchantment enchantment;
    private final List<ItemStack> examples;

    public EnchantmentListSelectionElementModel(String name, ResourceLocation id, Enchantment enchantment, List<ItemStack> examples) {
        super(name, id, examples.isEmpty() ? new ItemStack(Items.ENCHANTED_BOOK) : examples.get(0));
        this.enchantment = enchantment;
        this.examples = examples;
    }

    public List<ItemStack> getExamples() {
        return examples;
    }

    public Enchantment getEnchantment() {
        return enchantment;
    }
}
