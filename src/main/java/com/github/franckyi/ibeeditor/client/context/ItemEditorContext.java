package com.github.franckyi.ibeeditor.client.context;

import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.NBTTagCompound;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.item.ItemStack;

import java.util.function.Consumer;

public class ItemEditorContext extends EditorContext<ItemEditorContext> {
    private ItemStack itemStack;

    public ItemEditorContext(ItemStack itemStack, Component errorTooltip, boolean canSaveToVault, Consumer<ItemEditorContext> action) {
        super(itemStack.writeToNBT(new NBTTagCompound()), errorTooltip, canSaveToVault, action);
        this.itemStack = itemStack;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    public void setTag(NBTTagCompound tag) {
        super.setTag(tag);
        itemStack = new ItemStack(tag);
    }

    @Override
    public void update() {
        itemStack = new ItemStack(getTag());
        super.update();
    }

    @Override
    public void saveToVault() {
        Vault.add(getTag(), ModTexts.ITEM);
    }

    @Override
    public Component getTargetName() {
        return ModTexts.ITEM;
    }

    @Override
    public String getCommandName() {
        return "/give";
    }

    @Override
    protected String getCommand() {
        return String.format("/give @p %s %d %d %s", getTag().getString("id"), getTag().getByte("Count"), getTag().getShort("Damage"), getTag().getCompoundTag("tag"));
    }
}
