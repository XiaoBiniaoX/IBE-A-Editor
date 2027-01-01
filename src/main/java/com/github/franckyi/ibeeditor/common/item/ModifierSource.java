package com.github.franckyi.ibeeditor.common.item;

public enum ModifierSource {
    ATTRIBUTE_MODIFIERS("minecraft:attribute_modifiers", false),
    CURIO_ATTRIBUTE_MODIFIERS("curios:attribute_modifiers", true);

    private final String tagKey;
    private final boolean curio;

    ModifierSource(String tagKey, boolean curio) {
        this.tagKey = tagKey;
        this.curio = curio;
    }

    public String getTagKey() {
        return tagKey;
    }

    public boolean isCurio() {
        return curio;
    }
}
