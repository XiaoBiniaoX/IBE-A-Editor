package com.github.franckyi.ibeeditor.client;

import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public final class KeyBindings {
    private static boolean registered;
    private static final KeyBinding editorKey = new KeyBinding("ibeeditor.key.editor", Keyboard.KEY_I, "ibeeditor");
    private static final KeyBinding nbtEditorKey = new KeyBinding("ibeeditor.key.nbt_editor", Keyboard.KEY_N, "ibeeditor");
    private static final KeyBinding snbtEditorKey = new KeyBinding("ibeeditor.key.snbt_editor", Keyboard.KEY_R, "ibeeditor");
    private static final KeyBinding vaultKey = new KeyBinding("ibeeditor.key.vault", Keyboard.KEY_J, "ibeeditor");

    public static KeyBinding getEditorKey() {
        return editorKey;
    }

    public static KeyBinding getNBTEditorKey() {
        return nbtEditorKey;
    }

    public static KeyBinding getSNBTEditorKey() {
        return snbtEditorKey;
    }

    public static KeyBinding getVaultKey() {
        return vaultKey;
    }

    public static boolean isRegistered() {
        return registered;
    }

    public static void setRegistered(boolean registered) {
        KeyBindings.registered = registered;
    }
}
