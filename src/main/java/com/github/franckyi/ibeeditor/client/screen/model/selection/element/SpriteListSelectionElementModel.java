package com.github.franckyi.ibeeditor.client.screen.model.selection.element;

import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

import java.util.function.Supplier;

public class SpriteListSelectionElementModel extends ListSelectionElementModel {
    private final Supplier<Potion> spriteFactory;

    public SpriteListSelectionElementModel(String name, ResourceLocation id, Supplier<Potion> spriteFactory) {
        super(name, id);
        this.spriteFactory = spriteFactory;
    }

    public Supplier<Potion> getSpriteFactory() {
        return spriteFactory;
    }

    @Override
    public Type getType() {
        return Type.SPRITE;
    }
}
