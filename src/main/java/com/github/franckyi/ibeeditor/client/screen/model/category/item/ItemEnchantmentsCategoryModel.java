package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.EnchantmentEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

public class ItemEnchantmentsCategoryModel extends ItemEditorCategoryModel {
    private final List<EnchantmentLevel> editedEnchantments = new ArrayList<>();

    public ItemEnchantmentsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ENCHANTMENTS, editor);
    }

    @Override
    protected void setupEntries() {
        ItemEnchantments enchantments = getStack().getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Holder<Enchantment> holder : enchantments.keySet()) {
            holder.unwrapKey().ifPresent(key -> getEntries().add(createEnchantment(key.location().toString(), enchantments.getLevel(holder))));
        }
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.ENCHANTMENTS;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createEnchantment("", 0);
    }

    private EnchantmentEntryModel createEnchantment(String id, int level) {
        return new EnchantmentEntryModel(this, id, level, this::addEnchantment);
    }

    private void addEnchantment(String id, int level) {
        editedEnchantments.add(new EnchantmentLevel(id, level));
    }

    @Override
    public void apply() {
        editedEnchantments.clear();
        super.apply();
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(
                getStack().getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        enchantments.removeIf(holder -> true);
        var registry = ItemEditorContext.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (EnchantmentLevel edited : editedEnchantments) {
            ResourceLocation location = ResourceLocation.tryParse(edited.id());
            if (location != null && edited.level() > 0) {
                registry.get(ResourceKey.create(Registries.ENCHANTMENT, location))
                        .ifPresent(holder -> enchantments.set(holder, edited.level()));
            }
        }
        if (enchantments.toImmutable().isEmpty()) {
            getStack().remove(DataComponents.ENCHANTMENTS);
        } else {
            getStack().set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        }
    }

    private record EnchantmentLevel(String id, int level) {
    }
}
