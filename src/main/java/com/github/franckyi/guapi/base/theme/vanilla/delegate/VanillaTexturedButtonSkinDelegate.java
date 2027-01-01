package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.GuiGraphics;
import com.github.franckyi.guapi.api.node.TexturedButton;

public class VanillaTexturedButtonSkinDelegate<N extends TexturedButton> extends VanillaButtonSkinDelegate<N> {
    public VanillaTexturedButtonSkinDelegate(N node) { super(node); }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (node.isDrawButton()) super.render(graphics, mouseX, mouseY, delta);
    }
}
