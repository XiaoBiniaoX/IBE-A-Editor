package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionSelectionEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.EffectNbt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;

public class ItemPotionEffectsCategoryModel extends ItemEditorCategoryModel {
    private java.util.List<MobEffectInstance> potionEffectList;

    public ItemPotionEffectsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.POTION_EFFECTS, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().add(new PotionSelectionEntryModel(this, ModTexts.DEFAULT_POTION,
                getPotionId(), getCustomPotionColor(),
                this::setPotion, this::setCustomPotionColor));
        getPotionContents().customEffects().stream()
                .map(this::createPotionEffectEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 1;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createPotionEffectEntry(null);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private int getCustomPotionColor() {
        return getPotionContents().customColor().orElse(Color.NONE);
    }

    private void setCustomPotionColor(int color) {
        PotionContents contents = getPotionContents();
        getStack().set(DataComponents.POTION_CONTENTS, new PotionContents(contents.potion(),
                color == Color.NONE ? java.util.Optional.empty() : java.util.Optional.of(color), contents.customEffects()));
    }

    private String getPotionId() {
        return getPotionContents().potion().map(holder -> BuiltInRegistries.POTION.getKey(holder.value()).toString()).orElse("");
    }

    private void setPotion(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            return;
        }
        BuiltInRegistries.POTION.getHolder(ResourceKey.create(Registries.POTION, location))
                .ifPresent(holder -> getStack().set(DataComponents.POTION_CONTENTS, getPotionContents().withPotion(holder)));
    }

    private PotionContents getPotionContents() {
        return getStack().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }

    private EntryModel createPotionEffectEntry(MobEffectInstance effect) {
        if (effect == null) {
            return new PotionEffectEntryModel(this, EffectNbt.effectId(MobEffects.MOVEMENT_SPEED),
                    0, 1, false, true, true, this::addPotionEffect);
        }
        return new PotionEffectEntryModel(this, EffectNbt.effectId(effect.getEffect()), effect.getAmplifier(),
                effect.getDuration(), effect.isAmbient(), effect.isVisible(), effect.showIcon(), this::addPotionEffect);
    }

    @Override
    public void apply() {
        potionEffectList = new java.util.ArrayList<>();
        super.apply();
        PotionContents current = getPotionContents();
        getStack().set(DataComponents.POTION_CONTENTS,
                new PotionContents(current.potion(), current.customColor(), potionEffectList));
    }

    private void addPotionEffect(String id, int amplifier, int duration, boolean ambient, boolean showParticles, boolean showIcon) {
        Holder<MobEffect> effect = EffectNbt.resolve(id);
        if (effect != null) {
            potionEffectList.add(new MobEffectInstance(effect, duration, amplifier, ambient, showParticles, showIcon));
        }
    }

}
