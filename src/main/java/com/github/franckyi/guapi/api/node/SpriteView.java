package com.github.franckyi.guapi.api.node;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import net.minecraft.potion.Potion;

import java.util.function.Supplier;

public interface SpriteView extends Control {
    default Supplier<Potion> getSpriteFactory() {
        return spriteFactoryProperty().getValue();
    }

    ObjectProperty<Supplier<Potion>> spriteFactoryProperty();

    default void setSpriteFactory(Supplier<Potion> value) {
        spriteFactoryProperty().setValue(value);
    }

    Potion getSprite();

    default int getImageWidth() {
        return imageWidthProperty().getValue();
    }

    IntegerProperty imageWidthProperty();

    default void setImageWidth(int value) {
        imageWidthProperty().setValue(value);
    }

    default int getImageHeight() {
        return imageHeightProperty().getValue();
    }

    IntegerProperty imageHeightProperty();

    default void setImageHeight(int value) {
        imageHeightProperty().setValue(value);
    }
}
