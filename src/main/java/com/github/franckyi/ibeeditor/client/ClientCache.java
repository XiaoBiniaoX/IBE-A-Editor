package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.*;
import com.github.franckyi.ibeeditor.common.ColoredItemHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.alchemy.Potion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ClientCache {
    private static List<String> itemSuggestions;
    private static List<ItemListSelectionElementModel> itemSelectionItems;
    private static List<String> blockSuggestions;
    private static List<ItemListSelectionElementModel> blockSelectionItems;
    private static List<String> attributeSuggestions;
    private static List<ListSelectionElementModel> attributeSelectionItems;
    private static List<String> potionSuggestions;
    private static List<ItemListSelectionElementModel> potionSelectionItems;
    private static List<String> effectSuggestions;
    private static List<SpriteListSelectionElementModel> effectSelectionItems;

    public static List<String> getItemSuggestions() {
        return itemSuggestions == null ? itemSuggestions = buildSuggestions(BuiltInRegistries.ITEM) : itemSuggestions;
    }

    public static List<ItemListSelectionElementModel> getItemSelectionItems() {
        return itemSelectionItems == null ? itemSelectionItems = buildItemSelectionItems() : itemSelectionItems;
    }

    public static List<String> getBlockSuggestions() {
        return blockSuggestions == null ? blockSuggestions = buildSuggestions(BuiltInRegistries.BLOCK) : blockSuggestions;
    }

    public static List<ItemListSelectionElementModel> getBlockSelectionItems() {
        return blockSelectionItems == null ? blockSelectionItems = buildBlockSelectionItems() : blockSelectionItems;
    }

    public static List<String> getEnchantmentSuggestions() {
        return enchantmentLookup().listElementIds()
                .map(key -> key.location().toString())
                .flatMap(id -> id.startsWith("minecraft:") ? java.util.stream.Stream.of(id, id.substring(10)) : java.util.stream.Stream.of(id))
                .toList();
    }

    public static List<SortedEnchantmentListSelectionElementModel> getSortedEnchantmentSelectionItems(ItemStack target) {
        // Enchantment definitions and item tags belong to the current world's registry.
        return enchantmentLookup().listElements()
                .map(holder -> {
                    Enchantment enchantment = holder.value();
                    var supported = enchantment.definition().supportedItems();
                    var icon = supported.size() == 0 ? Items.ENCHANTED_BOOK : supported.get(0).value();
                    return new SortedEnchantmentListSelectionElementModel(enchantment, holder.key().location(),
                            new ItemStack(icon), holder.is(EnchantmentTags.CURSE), target.supportsEnchantment(holder));
                })
                .sorted(Comparator.comparingInt((SortedEnchantmentListSelectionElementModel item) ->
                        item.isCurse() ? 2 : item.canApply() ? 0 : 1).thenComparing(ListSelectionElementModel::getName))
                .toList();
    }

    public static List<String> getAttributeSuggestions() {
        return attributeSuggestions == null ? attributeSuggestions = buildSuggestions(BuiltInRegistries.ATTRIBUTE) : attributeSuggestions;
    }

    public static List<ListSelectionElementModel> getAttributeSelectionItems() {
        return attributeSelectionItems == null ? attributeSelectionItems = buildAttributeSelectionItems() : attributeSelectionItems;
    }

    public static List<String> getPotionSuggestions() {
        return potionSuggestions == null ? potionSuggestions = buildSuggestions(BuiltInRegistries.POTION) : potionSuggestions;
    }

    public static List<ItemListSelectionElementModel> getPotionSelectionItems() {
        return potionSelectionItems == null ? potionSelectionItems = buildPotionSelectionItems() : potionSelectionItems;
    }

    public static List<String> getEffectSuggestions() {
        return effectSuggestions == null ? effectSuggestions = buildSuggestions(BuiltInRegistries.MOB_EFFECT) : effectSuggestions;
    }

    public static List<SpriteListSelectionElementModel> getEffectSelectionItems() {
        return effectSelectionItems == null ? effectSelectionItems = buildEffectSelectionItems() : effectSelectionItems;
    }

    private static List<String> buildSuggestions(Registry<?> registry) {
        List<String> suggestions = new ArrayList<>();
        registry.entrySet().stream()
                .map(e -> e.getKey().location().toString())
                .forEach(id -> {
                    suggestions.add(id);
                    if (id.startsWith("minecraft:")) {
                        suggestions.add(id.substring(10));
                    }
                })
        ;
        return suggestions;
    }

    private static List<ItemListSelectionElementModel> buildItemSelectionItems() {
        return BuiltInRegistries.ITEM.entrySet().stream()
                .map(e -> new ItemListSelectionElementModel(e.getValue().getDescriptionId(), e.getKey().location(), new ItemStack(e.getValue())))
                .sorted().toList();
    }

    private static List<ItemListSelectionElementModel> buildBlockSelectionItems() {
        return BuiltInRegistries.BLOCK.entrySet().stream()
                .map(e -> new ItemListSelectionElementModel(e.getValue().getDescriptionId(), e.getKey().location(), new ItemStack(e.getValue())))
                .sorted().toList();
    }

    private static HolderLookup.RegistryLookup<Enchantment> enchantmentLookup() {
        return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
    }

    private static List<ListSelectionElementModel> buildAttributeSelectionItems() {
        return BuiltInRegistries.ATTRIBUTE.entrySet().stream()
                .map(e -> new ListSelectionElementModel(e.getValue().getDescriptionId(), e.getKey().location()))
                .sorted().toList();
    }

    private static List<ItemListSelectionElementModel> buildPotionSelectionItems() {
        return BuiltInRegistries.POTION.entrySet().stream()
                .map(e -> new ItemListSelectionElementModel(e.getValue().getName(java.util.Optional.<Holder<Potion>>empty(), Items.POTION.getDescriptionId() + ".effect."), e.getKey().location(), ColoredItemHelper.createColoredPotionItem(e.getKey().location(), Color.NONE)))
                .sorted().toList();
    }

    private static List<SpriteListSelectionElementModel> buildEffectSelectionItems() {
        return BuiltInRegistries.MOB_EFFECT.entrySet().stream()
                .map(e -> new SpriteListSelectionElementModel(e.getValue().getDescriptionId(), e.getKey().location(), () -> Minecraft.getInstance().getMobEffectTextures().get(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(e.getValue()))))
                .sorted().toList();
    }

}
