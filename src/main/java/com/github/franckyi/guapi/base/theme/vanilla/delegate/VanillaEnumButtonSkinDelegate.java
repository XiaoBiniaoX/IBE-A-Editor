package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.node.EnumButton;
import com.mojang.blaze3d.platform.InputConstants;

public class VanillaEnumButtonSkinDelegate extends VanillaButtonSkinDelegate<EnumButton<?>> {
    public VanillaEnumButtonSkinDelegate(EnumButton<?> node) {
        super(node);
    }

    @Override
    protected boolean isValidClickButton(net.minecraft.client.input.MouseButtonInfo button) {
        return super.isValidClickButton(button) || button.button() == InputConstants.MOUSE_BUTTON_RIGHT;
    }
}
