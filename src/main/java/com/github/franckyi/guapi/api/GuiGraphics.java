package com.github.franckyi.guapi.api;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.config.GuiUtils;
import org.lwjgl.opengl.GL11;
import java.awt.Rectangle;
import java.util.ArrayDeque;
import java.util.List;
import java.util.stream.Collectors;

public final class GuiGraphics extends Gui {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final ArrayDeque<Rectangle> scissors = new ArrayDeque<>();
    public int scale = 1;

    public void enableScissor(int left, int top, int right, int bottom) {
        // A scrolling button label must stay inside the enclosing list, as in GuiGraphics.ScissorStack.
        Rectangle clip = new Rectangle(left, top, right - left, bottom - top);
        if (!scissors.isEmpty()) clip = scissors.peek().intersection(clip);
        scissors.push(clip);
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(clip.x * scale, mc.displayHeight - (clip.y + clip.height) * scale,
                Math.max(0, clip.width) * scale, Math.max(0, clip.height) * scale);
    }
    public void disableScissor() {
        scissors.pop();
        GL11.glPopAttrib();
    }
    public void fill(int x, int y, int right, int bottom, int color) {
        if ((color >>> 24) != 0) drawRect(x, y, right, bottom, color);
    }
    public void hLine(int x, int right, int y, int color) { fill(x, y, right + 1, y + 1, color); }
    public int drawString(FontRenderer font, Component text, int x, int y, int color, boolean shadow) {
        return text.draw(font, x, y, color, shadow);
    }
    public int drawString(FontRenderer font, Component text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }
    public void blit(ResourceLocation image, int x, int y, int u, int v, int width, int height, int tw, int th) {
        mc.getTextureManager().bindTexture(image);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        drawModalRectWithCustomSizedTexture(x, y, u, v, width, height, tw, th);
    }
    public void renderComponentTooltip(FontRenderer font, List<Component> text, int x, int y) {
        GuiUtils.drawHoveringText(text.stream().map(Component::formatted).collect(Collectors.toList()), x, y,
                mc.displayWidth / scale, mc.displayHeight / scale, -1, font);
    }
    public void preview(List<String> lines, int x, int y) {
        GuiUtils.drawHoveringText(new java.util.ArrayList<>(lines), x - 12, y + 12, Integer.MAX_VALUE, Integer.MAX_VALUE, -1, mc.fontRenderer);
        net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
    }
}
