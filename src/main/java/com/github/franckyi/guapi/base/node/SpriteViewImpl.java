package com.github.franckyi.guapi.base.node;

import com.github.franckyi.guapi.api.node.SpriteView;
import com.github.franckyi.guapi.api.node.builder.SpriteViewBuilder;
import net.minecraft.potion.Potion;

import java.util.function.Supplier;

public class SpriteViewImpl extends AbstractSpriteView implements SpriteViewBuilder {
    public SpriteViewImpl() {
    }

    public SpriteViewImpl(Supplier<Potion> spriteFactory) {
        super(spriteFactory);
    }

    public SpriteViewImpl(Supplier<Potion> spriteFactory, int imageWidth, int imageHeight) {
        super(spriteFactory, imageWidth, imageHeight);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected Class<?> getType() {
        return SpriteView.class;
    }
}
