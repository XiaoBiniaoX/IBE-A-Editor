package com.github.franckyi.ibeeditor.common;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public final class EffectNbt {
    public static final String ID = "id";
    public static final String AMPLIFIER = "amplifier";
    public static final String DURATION = "duration";
    public static final String AMBIENT = "ambient";
    public static final String SHOW_PARTICLES = "show_particles";
    public static final String SHOW_ICON = "show_icon";
    public static final String PROBABILITY = "probability";
    public static final String STEW_EFFECT_ID = "EffectId";
    public static final String STEW_FORGE_EFFECT_ID = "forge:effect_id";
    public static final String STEW_DURATION = "EffectDuration";

    private EffectNbt() {
    }

    public static boolean isValidDurationInput(String value) {
        try {
            int duration = Integer.parseInt(value);
            return duration == MobEffectInstance.INFINITE_DURATION || duration > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static String normalizeId(String id) {
        String trimmed = id == null ? "" : id.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return trimmed.indexOf(':') >= 0 ? trimmed : "minecraft:" + trimmed;
    }

    public static Holder<MobEffect> resolve(String id) {
        String normalized = normalizeId(id);
        if (normalized.isEmpty()) {
            return null;
        }
        ResourceLocation location = ResourceLocation.tryParse(normalized);
        return location == null ? null : BuiltInRegistries.MOB_EFFECT
                .getHolder(ResourceKey.create(Registries.MOB_EFFECT, location)).orElse(null);
    }

    public static String effectId(Holder<MobEffect> effect) {
        ResourceLocation location = BuiltInRegistries.MOB_EFFECT.getKey(effect.value());
        return location == null ? "" : location.toString();
    }

    public static String readStewEffectId(CompoundTag tag) {
        String id = tag.getString(STEW_FORGE_EFFECT_ID);
        if (!id.isEmpty()) {
            return normalizeId(id);
        }
        if (tag.contains(STEW_EFFECT_ID, Tag.TAG_INT)) {
            Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.getHolder(tag.getInt(STEW_EFFECT_ID)).orElse(null);
            return effect == null ? "" : effectId(effect);
        }
        return "";
    }

    public static void writeStewEffect(CompoundTag tag, String id, int duration) {
        String normalized = normalizeId(id);
        Holder<MobEffect> effect = resolve(normalized);
        if (effect != null) {
            tag.putInt(STEW_EFFECT_ID, BuiltInRegistries.MOB_EFFECT.getId(effect.value()));
            tag.putString(STEW_FORGE_EFFECT_ID, effectId(effect));
        } else if (!normalized.isEmpty()) {
            tag.putString(STEW_FORGE_EFFECT_ID, normalized);
        }
        tag.putInt(STEW_DURATION, duration);
    }

    public static MobEffectInstance readEffectInstance(CompoundTag tag) {
        Holder<MobEffect> effect = resolve(tag.getString(ID));
        if (effect == null) {
            return null;
        }
        int amplifier = tag.getInt(AMPLIFIER);
        int duration = tag.contains(DURATION, Tag.TAG_INT) ? tag.getInt(DURATION) : 1;
        boolean ambient = tag.getBoolean(AMBIENT);
        boolean showParticles = !tag.contains(SHOW_PARTICLES, Tag.TAG_BYTE) || tag.getBoolean(SHOW_PARTICLES);
        boolean showIcon = tag.getBoolean(SHOW_ICON);
        return new MobEffectInstance(effect, duration, amplifier, ambient, showParticles, showIcon);
    }

    public static void writeEffectInstance(CompoundTag tag, String id, int amplifier, int duration,
                                           boolean ambient, boolean showParticles, boolean showIcon, float probability) {
        tag.putString(ID, normalizeId(id));
        tag.putInt(AMPLIFIER, amplifier);
        tag.putInt(DURATION, duration);
        tag.putBoolean(AMBIENT, ambient);
        tag.putBoolean(SHOW_PARTICLES, showParticles);
        tag.putBoolean(SHOW_ICON, showIcon);
        tag.putFloat(PROBABILITY, probability);
    }
}
