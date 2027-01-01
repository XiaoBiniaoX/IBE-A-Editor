package com.github.franckyi.guapi.api.event;

import com.mojang.blaze3d.platform.InputConstants;

public interface MouseButtonEvent extends MouseEvent {
    int LEFT_BUTTON = InputConstants.MOUSE_BUTTON_LEFT;
    int RIGHT_BUTTON = InputConstants.MOUSE_BUTTON_RIGHT;
    int MIDDLE_BUTTON = InputConstants.MOUSE_BUTTON_MIDDLE;

    int getButton();
}
