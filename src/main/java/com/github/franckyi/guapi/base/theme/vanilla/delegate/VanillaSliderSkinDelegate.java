package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.GuiGraphics;
import com.github.franckyi.guapi.api.event.*;
import com.github.franckyi.guapi.api.node.Slider;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

public class VanillaSliderSkinDelegate extends VanillaButtonSkinDelegate<Slider> {
    public VanillaSliderSkinDelegate(Slider node) { super(node); }

    @Override public void render(GuiGraphics graphics, int mx, int my, float delta) {
        displayString = node.getLabelFactory().apply(node.getValue()).formatted();
        super.render(graphics, mx, my, delta);
    }
    @Override protected int getHoverState(boolean hovered) { return 0; }
    @Override protected void mouseDragged(Minecraft mc, int mx, int my) {
        double value = (node.getValue() - node.getMinValue()) / (node.getMaxValue() - node.getMinValue());
        int left = x + (int)(value * (width - 8));
        int v = node.inBounds(mx, my) ? 86 : 66;
        drawTexturedModalRect(left, y, 0, v, 4, height);
        drawTexturedModalRect(left + 4, y, 196, v, 4, height);
    }
    private void update(double mx) {
        double range = node.getMaxValue() - node.getMinValue();
        double value = MathHelper.clamp((mx - node.getX() - 4) / (node.getWidth() - 8), 0, 1) * range + node.getMinValue();
        node.setValue(value - value % node.getStep());
    }
    @Override public void mouseClicked(MouseButtonEvent e) { if (e.getButton() == 0) update(e.getMouseX()); }
    @Override public void mouseDragged(MouseDragEvent e) { if (e.getButton() == 0) update(e.getMouseX()); }
    @Override public void mouseScrolled(MouseScrollEvent e) { if (e.getDeltaY() > 0) node.increment(); else node.decrement(); }
    @Override public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == Keyboard.KEY_RIGHT) node.increment();
        if (e.getKeyCode() == Keyboard.KEY_LEFT) node.decrement();
    }
}
