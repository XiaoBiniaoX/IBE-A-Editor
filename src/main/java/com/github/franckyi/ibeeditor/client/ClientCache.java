package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.*;
import com.github.franckyi.ibeeditor.common.ColoredItemHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.List;

public final class ClientCache {
    private static List<String> itemSuggestions;
    private static List<ItemListSelectionElementModel> itemSelectionItems;
    private static List<String> blockSuggestions;
    private static List<ItemListSelectionElementModel> blockSelectionItems;
    private static List<String> enchantmentSuggestions;
    private static List<EnchantmentListSelectionElementModel> enchantmentSelectionItems;
    private static List<String> attributeSuggestions;
    private static List<ListSelectionElementModel> attributeSelectionItems;
    private static List<String> potionSuggestions;
    private static List<ItemListSelectionElementModel> potionSelectionItems;
    private static List<String> effectSuggestions;
    private static List<SpriteListSelectionElementModel> effectSelectionItems;

    public static List<String> getItemSuggestions() {
        return itemSuggestions == null ? itemSuggestions = buildSuggestions(Item.REGISTRY.getKeys()) : itemSuggestions;
    }

    public static List<ItemListSelectionElementModel> getItemSelectionItems() {
        return itemSelectionItems == null ? itemSelectionItems = buildItemSelectionItems() : itemSelectionItems;
    }

    public static List<String> getBlockSuggestions() {
        return blockSuggestions == null ? blockSuggestions = buildSuggestions(net.minecraft.block.Block.REGISTRY.getKeys()) : blockSuggestions;
    }

    public static List<ItemListSelectionElementModel> getBlockSelectionItems() {
        return blockSelectionItems == null ? blockSelectionItems = buildBlockSelectionItems() : blockSelectionItems;
    }

    public static List<String> getEnchantmentSuggestions() {
        return enchantmentSuggestions == null ? enchantmentSuggestions = buildSuggestions(Enchantment.REGISTRY.getKeys()) : enchantmentSuggestions;
    }

    public static List<SortedEnchantmentListSelectionElementModel> getSortedEnchantmentSelectionItems(ItemStack target) {
        if (enchantmentSelectionItems == null) enchantmentSelectionItems = buildEnchantmentSelectionItems();
        return enchantmentSelectionItems
                .stream()
                .map(item -> new SortedEnchantmentListSelectionElementModel(item, item.getEnchantment().isCurse(), item.getEnchantment().canApply(target)))
                .sorted((o1, o2) -> {
                    if (o1.isCurse()) {
                        if (o2.isCurse()) {
                            return o1.getName().compareTo(o2.getName());
                        } else {
                            return 1;
                        }
                    } else {
                        if (o2.isCurse()) {
                            return -1;
                        } else {
                            if (o1.canApply()) {
                                if (o2.canApply()) {
                                    return o1.getName().compareTo(o2.getName());
                                } else {
                                    return -1;
                                }
                            } else {
                                if (o2.canApply()) {
                                    return 1;
                                } else {
                                    return o1.getName().compareTo(o2.getName());
                                }
                            }
                        }
                    }
                })
                .collect(java.util.stream.Collectors.toList());
    }

    public static List<String> getAttributeSuggestions() {
        return attributeSuggestions == null ? attributeSuggestions = java.util.Arrays.asList(ATTRIBUTES) : attributeSuggestions;
    }

    public static List<ListSelectionElementModel> getAttributeSelectionItems() {
        return attributeSelectionItems == null ? attributeSelectionItems = buildAttributeSelectionItems() : attributeSelectionItems;
    }

    public static List<String> getPotionSuggestions() {
        return potionSuggestions == null ? potionSuggestions = buildSuggestions(net.minecraft.potion.PotionType.REGISTRY.getKeys()) : potionSuggestions;
    }

    public static List<ItemListSelectionElementModel> getPotionSelectionItems() {
        return potionSelectionItems == null ? potionSelectionItems = buildPotionSelectionItems() : potionSelectionItems;
    }

    public static List<String> getEffectSuggestions() {
        return effectSuggestions == null ? effectSuggestions = buildSuggestions(net.minecraft.potion.Potion.REGISTRY.getKeys()) : effectSuggestions;
    }

    public static List<SpriteListSelectionElementModel> getEffectSelectionItems() {
        return effectSelectionItems == null ? effectSelectionItems = buildEffectSelectionItems() : effectSelectionItems;
    }

    private static final String[] ATTRIBUTES = {"generic.maxHealth", "generic.followRange", "generic.knockbackResistance",
            "generic.movementSpeed", "generic.flyingSpeed", "generic.attackDamage", "generic.attackSpeed", "generic.armor",
            "generic.armorToughness", "generic.luck", "horse.jumpStrength", "zombie.spawnReinforcements", "generic.reachDistance"};

    private static List<String> buildSuggestions(java.util.Set<net.minecraft.util.ResourceLocation> registry) {
        List<String> values = new ArrayList<>();
        registry.forEach(id -> {
            values.add(id.toString());
            if (id.getNamespace().equals("minecraft")) values.add(id.getPath());
        });
        return values;
    }

    private static List<ItemListSelectionElementModel> buildItemSelectionItems() {
        List<ItemListSelectionElementModel> result = new ArrayList<>();
        for (Item item : Item.REGISTRY) result.add(new ItemListSelectionElementModel(item.getTranslationKey() + ".name", item.getRegistryName(), new ItemStack(item)));
        java.util.Collections.sort(result);
        return result;
    }

    private static List<ItemListSelectionElementModel> buildBlockSelectionItems() {
        List<ItemListSelectionElementModel> result = new ArrayList<>();
        for (net.minecraft.block.Block block : net.minecraft.block.Block.REGISTRY) result.add(new ItemListSelectionElementModel(block.getTranslationKey() + ".name", block.getRegistryName(), new ItemStack(block)));
        java.util.Collections.sort(result);
        return result;
    }

    private static List<EnchantmentListSelectionElementModel> buildEnchantmentSelectionItems() {
        List<EnchantmentListSelectionElementModel> result = new ArrayList<>();
        for (Enchantment enchantment : Enchantment.REGISTRY) {
            List<ItemStack> examples = new ArrayList<>();
            if ("minecraft".equals(enchantment.getRegistryName().getNamespace())) {
                examples.add(new ItemStack(getEnchantmentTypeItem(enchantment)));
            } else {
                for (Item item : Item.REGISTRY) {
                    ItemStack example = new ItemStack(item);
                    if (enchantment.canApply(example)) examples.add(example);
                    if (examples.size() == 5) break;
                }
            }
            result.add(new EnchantmentListSelectionElementModel(enchantment.getName(), enchantment.getRegistryName(), enchantment, examples));
        }
        java.util.Collections.sort(result);
        return result;
    }

    private static Item getEnchantmentTypeItem(Enchantment e) {
        switch (e.type) {
            case ARMOR: case WEARABLE: return Items.IRON_CHESTPLATE;
            case ARMOR_FEET: return Items.DIAMOND_BOOTS;
            case ARMOR_LEGS: return Items.DIAMOND_LEGGINGS;
            case ARMOR_CHEST: return Items.DIAMOND_CHESTPLATE;
            case ARMOR_HEAD: return Items.DIAMOND_HELMET;
            case WEAPON: return Items.DIAMOND_SWORD;
            case DIGGER: return Items.DIAMOND_PICKAXE;
            case FISHING_ROD: return Items.FISHING_ROD;
            case BOW: return Items.BOW;
            case BREAKABLE: return Items.IRON_SHOVEL;
            default: return Items.AIR;
        }
    }

    private static List<ListSelectionElementModel> buildAttributeSelectionItems() {
        List<ListSelectionElementModel> result = new ArrayList<>();
        for (String name : ATTRIBUTES) {
            String key = "ibeeditor.attribute." + name;
            if (!net.minecraft.client.resources.I18n.hasKey(key)) key = "attribute.name." + name;
            result.add(new ListSelectionElementModel(key, new net.minecraft.util.ResourceLocation(name)));
        }
        java.util.Collections.sort(result);
        return result;
    }

    private static List<ItemListSelectionElementModel> buildPotionSelectionItems() {
        List<ItemListSelectionElementModel> result = new ArrayList<>();
        for (net.minecraft.potion.PotionType type : net.minecraft.potion.PotionType.REGISTRY) {
            result.add(new ItemListSelectionElementModel(type.getNamePrefixed("potion.effect."), type.getRegistryName(), ColoredItemHelper.createColoredPotionItem(type.getRegistryName(), Color.NONE)));
        }
        java.util.Collections.sort(result);
        return result;
    }

    private static List<SpriteListSelectionElementModel> buildEffectSelectionItems() {
        List<SpriteListSelectionElementModel> result = new ArrayList<>();
        for (net.minecraft.potion.Potion effect : net.minecraft.potion.Potion.REGISTRY) result.add(new SpriteListSelectionElementModel(effect.getName(), effect.getRegistryName(), () -> effect));
        java.util.Collections.sort(result);
        return result;
    }
}
