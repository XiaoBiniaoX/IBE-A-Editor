package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.GuiGraphics;
import com.github.franckyi.guapi.api.event.MouseButtonEvent;
import com.github.franckyi.guapi.api.node.CheckBox;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

public class VanillaCheckBoxSkinDelegate extends VanillaButtonSkinDelegate<CheckBox> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("ibeeditor", "textures/gui/checkbox.png");
    public VanillaCheckBoxSkinDelegate(CheckBox node) { super(node); }

    @Override public void mouseClicked(MouseButtonEvent event) {
        super.mouseClicked(event);
        if (!node.isDisabled() && event.getButton() == 0) node.setChecked(!node.isChecked());
    }
    @Override public void render(GuiGraphics graphics, int mx, int my, float delta) {
        graphics.blit(TEXTURE, node.getX(), node.getY(), node.inBounds(mx, my) ? 16 : 0, node.isChecked() ? 16 : 0, 16, 16, 32, 32);
        graphics.drawString(Minecraft.getMinecraft().fontRenderer, node.getLabel(), node.getX() + 20, node.getY() + (node.getHeight() - 10) / 2, 14737632);
    }
}
