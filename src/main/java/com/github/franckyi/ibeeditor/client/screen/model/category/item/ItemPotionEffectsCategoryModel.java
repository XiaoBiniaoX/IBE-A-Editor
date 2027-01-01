package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionSelectionEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.potion.Potion;

public class ItemPotionEffectsCategoryModel extends ItemEditorCategoryModel {
    private NBTTagList potionEffectList;

    public ItemPotionEffectsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.POTION_EFFECTS, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().add(new PotionSelectionEntryModel(this, ModTexts.DEFAULT_POTION,
                getTag().getString("Potion"), getCustomPotionColor(),
                p -> {
                    if (p.isEmpty()) getTag().removeTag("Potion");
                    else getOrCreateTag().setString("Potion", p);
                }, this::setCustomPotionColor));
        java.util.stream.StreamSupport.stream(getTag().getTagList("CustomPotionEffects", (byte) 10).spliterator(), false)
                .map(NBTTagCompound.class::cast)
                .map(this::createPotionEffectEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 1;
    }

    @Override
    public EntryModel createNewListEntry() {
        return new PotionEffectEntryModel(this, "minecraft:speed", 0, 1, false, true, true,
                (id, amp, ticks, ambient, particles, icon) -> addPotionEffect(new NBTTagCompound(), id, amp, ticks, ambient, particles, icon));
    }

    @Override
    protected Component getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private int getCustomPotionColor() {
        return getTag().hasKey("CustomPotionColor", (byte) 3) ? getTag().getInteger("CustomPotionColor") : Color.NONE;
    }

    private void setCustomPotionColor(int color) {
        if (color != Color.NONE) {
            getOrCreateTag().setInteger("CustomPotionColor", color);
        } else {
            getTag().removeTag("CustomPotionColor");
        }
    }

    private EntryModel createPotionEffectEntry(NBTTagCompound tag) {
        Potion effect = Potion.getPotionById(tag.getByte("Id") & 255);
        String name = effect == null ? Integer.toString(tag.getByte("Id") & 255) : effect.getRegistryName().toString();
        int duration = tag.hasKey("Duration", 3) ? tag.getInteger("Duration") : 1;
        boolean showParticles = !tag.hasKey("ShowParticles", 1) || tag.getBoolean("ShowParticles");
        return new PotionEffectEntryModel(this, name, tag.getInteger("Amplifier"), duration == Integer.MAX_VALUE ? -1 : duration,
                tag.getBoolean("Ambient"), showParticles, tag.getBoolean("ShowIcon"),
                (id, amp, ticks, ambient, particles, icon) -> addPotionEffect(tag.copy(), id, amp, ticks, ambient, particles, icon));
    }

    @Override
    public void apply() {
        potionEffectList = new NBTTagList();
        super.apply();
        if (!potionEffectList.isEmpty()) {
            getOrCreateTag().setTag("CustomPotionEffects", potionEffectList);
        } else {
            getTag().removeTag("CustomPotionEffects");
        }
    }

    private void addPotionEffect(NBTTagCompound tag, String id, int amplifier, int duration, boolean ambient, boolean showParticles, boolean showIcon) {
        Potion effect = Potion.getPotionFromResourceLocation(id);
        // Existing effects often omit default fields. Keep their representation when browsing the category.
        boolean added = tag.isEmpty();
        byte numericId = (byte) (effect == null ? Integer.parseInt(id) : Potion.getIdFromPotion(effect));
        int ticks = duration == -1 ? Integer.MAX_VALUE : duration;
        if (added || numericId != tag.getByte("Id")) tag.setByte("Id", numericId);
        if (added || amplifier != tag.getInteger("Amplifier")) tag.setByte("Amplifier", (byte) amplifier);
        if (added || ticks != (tag.hasKey("Duration", 3) ? tag.getInteger("Duration") : 1)) tag.setInteger("Duration", ticks);
        if (added || ambient != tag.getBoolean("Ambient")) tag.setBoolean("Ambient", ambient);
        if (added || showParticles != (!tag.hasKey("ShowParticles", 1) || tag.getBoolean("ShowParticles"))) tag.setBoolean("ShowParticles", showParticles);
        if (added || showIcon != tag.getBoolean("ShowIcon")) tag.setBoolean("ShowIcon", showIcon);
        potionEffectList.appendTag(tag);
    }
}
