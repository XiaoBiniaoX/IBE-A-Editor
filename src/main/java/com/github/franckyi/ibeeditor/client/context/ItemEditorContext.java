package com.github.franckyi.ibeeditor.client.context;

import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.Consumer;

public class ItemEditorContext extends EditorContext<ItemEditorContext> {
    private ItemStack itemStack;

    public ItemEditorContext(ItemStack itemStack, Component errorTooltip, boolean canSaveToVault, Consumer<ItemEditorContext> action) {
        super(serialize(itemStack), errorTooltip, canSaveToVault, action);
        this.itemStack = itemStack;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
        setTag(serialize(itemStack));
    }

    public static HolderLookup.Provider registryAccess() {
        return Minecraft.getInstance().level.registryAccess();
    }

    private static CompoundTag serialize(ItemStack itemStack) {
        return (CompoundTag) itemStack.save(registryAccess());
    }

    @Override
    public void update() {
        itemStack = ItemStack.parse(registryAccess(), getTag()).orElse(ItemStack.EMPTY);
        super.update();
    }

    @Override
    public void saveToVault() {
        Vault.getInstance().saveItem(getTag());
        ClientUtil.showMessage(ModTexts.Messages.successSavedVault(ModTexts.ITEM));
    }

    @Override
    public MutableComponent getTargetName() {
        return ModTexts.ITEM;
    }

    @Override
    public String getCommandName() {
        return "/give";
    }

    @Override
    protected String getCommand() {
        CompoundTag serialized = serialize(getItemStack());
        CompoundTag components = serialized.getCompound("components");
        String arguments = getItemStack().getComponentsPatch().entrySet().stream().map(entry -> {
            String id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(entry.getKey()).toString();
            if (entry.getValue().isEmpty()) {
                return "!" + id;
            }
            return id + "=" + components.get(id);
        }).collect(java.util.stream.Collectors.joining(","));
        String item = BuiltInRegistries.ITEM.getKey(getItemStack().getItem()).toString();
        return "/give @p " + item + (arguments.isEmpty() ? "" : "[" + arguments + "]") + " " + getItemStack().getCount();
    }
}
