package com.github.franckyi.ibeeditor.client.context;

import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.NBTTagCompound;
import com.github.franckyi.guapi.api.Component;

import java.util.function.Consumer;

public abstract class EditorContext<T extends EditorContext<T>> {
    private NBTTagCompound tag;
    protected Component errorTooltip;
    protected boolean canSaveToVault;
    private boolean isSaveToVault = false;

    private boolean isCopyCommand = false;
    private final Consumer<T> action;

    public EditorContext(NBTTagCompound tag, Component errorTooltip, boolean canSaveToVault, Consumer<T> action) {
        this.tag = tag;
        this.errorTooltip = errorTooltip;
        this.canSaveToVault = canSaveToVault;
        this.action = action;
    }

    public NBTTagCompound getTag() {
        return tag;
    }

    public void setTag(NBTTagCompound tag) {
        this.tag = tag;
    }

    public Component getErrorTooltip() {
        return errorTooltip;
    }

    public boolean hasPermission() {
        return errorTooltip == null;
    }

    @SuppressWarnings("unchecked")
    public void update() {
        if (hasPermission()) action.accept((T) this);
    }

    public void finish() {
        if (isSaveToVault()) {
            saveToVault();
        }
        if (isCopyCommand()) {
            net.minecraft.client.gui.GuiScreen.setClipboardString(getCommand());
            ClientUtil.showMessage(ModTexts.Messages.successCopyClipboard(getCommandName()));
        }
    }

    public boolean canSaveToVault() {
        return canSaveToVault;
    }

    public boolean isSaveToVault() {
        return isSaveToVault;
    }

    public void setSaveToVault(boolean isSaveToVault) {
        this.isSaveToVault = isSaveToVault;
    }

    public boolean isCopyCommand() {
        return isCopyCommand;
    }

    public void setCopyCommand(boolean copyCommand) {
        isCopyCommand = copyCommand;
    }

    public void saveToVault() {
    }

    public abstract Component getTargetName();

    public Component getCommandTooltip() {
        return ModTexts.copyCommand(getCommandName());
    }

    public abstract String getCommandName();

    protected abstract String getCommand();
}
