package com.github.franckyi.guapi.api;

import com.github.franckyi.guapi.api.node.Scene;
import net.minecraft.client.gui.GuiScreen;

public interface ScreenHandler {
    void showScene(Scene scene);

    void replaceScene(Scene scene);

    void hideScene();

    GuiScreen getGuapiScreen();
}
