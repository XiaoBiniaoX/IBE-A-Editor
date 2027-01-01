package com.github.franckyi.guapi.api.event;

import com.mojang.blaze3d.platform.InputConstants;

public interface KeyboardEvent extends ScreenEvent {
    int getModifiers();

    default boolean isShiftKeyDown() {
        return (getModifiers() & InputConstants.MOD_SHIFT) != 0;
    }

    default boolean isControlKeyDown() {
        return (getModifiers() & InputConstants.MOD_CONTROL) != 0;
    }

    default boolean isAltKeyDown() {
        return (getModifiers() & InputConstants.MOD_ALT) != 0;
    }

    default boolean isSuperKeyDown() {
        return (getModifiers() & InputConstants.MOD_SUPER) != 0;
    }

    default boolean isCapsLockEnabled() {
        return (getModifiers() & InputConstants.MOD_CAPS_LOCK) != 0;
    }

    default boolean isNumLockEnabled() {
        return (getModifiers() & InputConstants.MOD_NUM_LOCK) != 0;
    }
}
