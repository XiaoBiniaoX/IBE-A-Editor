package com.github.franckyi.ibeeditor.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public final class KeyBindings {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(net.minecraft.resources.Identifier.parse("ibeeditor:editor"));
    private static boolean registered;
    private static final KeyMapping editorKey = new KeyMapping("ibeeditor.key.editor", InputConstants.KEY_I, CATEGORY);
    private static final KeyMapping nbtEditorKey = new KeyMapping("ibeeditor.key.nbt_editor", InputConstants.KEY_N, CATEGORY);
    private static final KeyMapping snbtEditorKey = new KeyMapping("ibeeditor.key.snbt_editor", InputConstants.KEY_R, CATEGORY);
    private static final KeyMapping vaultKey = new KeyMapping("ibeeditor.key.vault", InputConstants.KEY_J, CATEGORY);

    public static KeyMapping getEditorKey() {
        return editorKey;
    }

    public static KeyMapping getNBTEditorKey() {
        return nbtEditorKey;
    }

    public static KeyMapping getSNBTEditorKey() {
        return snbtEditorKey;
    }

    public static KeyMapping getVaultKey() {
        return vaultKey;
    }

    public static boolean isRegistered() {
        return registered;
    }

    public static void setRegistered(boolean registered) {
        KeyBindings.registered = registered;
    }
}
