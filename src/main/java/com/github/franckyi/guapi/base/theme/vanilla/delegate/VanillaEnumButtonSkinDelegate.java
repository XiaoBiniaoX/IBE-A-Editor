package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.node.EnumButton;

public class VanillaEnumButtonSkinDelegate extends VanillaButtonSkinDelegate<EnumButton<?>> {
    public VanillaEnumButtonSkinDelegate(EnumButton<?> node) {
        super(node);
    }

    @Override
    protected boolean isValidClickButton(int button) {
        return super.isValidClickButton(button) || button == 1;
    }
}
