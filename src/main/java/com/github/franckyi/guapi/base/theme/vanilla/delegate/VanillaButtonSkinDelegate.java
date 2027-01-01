package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.GuiGraphics;
import com.github.franckyi.guapi.api.event.MouseButtonEvent;
import com.github.franckyi.guapi.api.node.Labeled;
import com.github.franckyi.guapi.api.node.Node;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.client.config.GuiUtils;

public class VanillaButtonSkinDelegate<N extends Node> extends GuiButton implements VanillaWidgetSkinDelegate {
    protected final N node;

    public VanillaButtonSkinDelegate(N node) {
        super(0, 0, 0, "");
        this.node = node;
    }

    protected boolean isValidClickButton(int button) { return button == 0; }
    public void mouseClicked(MouseButtonEvent event) {
        if (!node.isDisabled() && isValidClickButton(event.getButton())) playPressSound(Minecraft.getMinecraft().getSoundHandler());
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        x = node.getX(); y = node.getY(); width = node.getWidth(); height = node.getHeight();
        enabled = !node.isDisabled();
        if (node instanceof Labeled) displayString = ((Labeled)node).getLabel().formatted();
        Minecraft mc = Minecraft.getMinecraft();
        hovered = node.inBounds(mouseX, mouseY);
        // Match AbstractButton's 200x20 nine-slice. GuiButton's two halves read past the atlas on wide rows.
        int horizontal = Math.min(20, width / 2), vertical = Math.min(4, height / 2);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GuiUtils.drawContinuousTexturedBox(BUTTON_TEXTURES, x, y, 0, 46 + 20 * getHoverState(hovered),
                width, height, 200, 20, vertical, vertical, horizontal, horizontal, 0);
        mouseDragged(mc, mouseX, mouseY);
        if (displayString.isEmpty()) return;
        int color = enabled ? 0xffffff : 0xa0a0a0;
        int textY = (2 * y + height - 9) / 2 + 1;
        int overflow = mc.fontRenderer.getStringWidth(displayString) - (width - 4);
        if (overflow <= 0) {
            drawCenteredString(mc.fontRenderer, displayString, x + width / 2, textY, color);
        } else {
            double phase = Math.PI * 2 * Minecraft.getSystemTime() / 1000 / Math.max(3, overflow * 0.5);
            int offset = (int) (overflow * (0.5 + 0.5 * Math.sin(Math.PI / 2 * Math.cos(phase))));
            graphics.enableScissor(x + 2, y, x + width - 2, y + height);
            mc.fontRenderer.drawStringWithShadow(displayString, x + 2 - offset, textY, color);
            graphics.disableScissor();
        }
    }
}
