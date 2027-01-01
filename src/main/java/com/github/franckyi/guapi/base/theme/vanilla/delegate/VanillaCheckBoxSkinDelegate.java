package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.github.franckyi.guapi.api.node.CheckBox;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class VanillaCheckBoxSkinDelegate extends net.minecraft.client.gui.components.AbstractButton implements VanillaWidgetSkinDelegate {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("ibeeditor", "textures/gui/checkbox.png");
    protected final CheckBox node;

    public VanillaCheckBoxSkinDelegate(CheckBox node) {
        super(node.getX(), node.getY(), 16, 16, node.getLabel());
        this.node = node;
        initLabeledWidget(node);
    }

    @Override
    public void onPress(net.minecraft.client.input.InputWithModifiers input) {
        node.setChecked(!node.isChecked());
    }

    @Override
    public void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        guiGraphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, TEXTURE, getX(), getY(), isHoveredOrFocused() ? 16 : 0, node.isChecked() ? 16 : 0, 16, 16, 32, 32);
        guiGraphics.text(mc.font, getMessage(), getX() + 20, getY() + (height - mc.font.lineHeight - 1) / 2, 14737632 | Mth.ceil(alpha * 255.0F) << 24);
    }
}
