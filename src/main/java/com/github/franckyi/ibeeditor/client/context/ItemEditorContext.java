package com.github.franckyi.ibeeditor.client.context;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;
import java.util.regex.Pattern;

public class ItemEditorContext extends EditorContext<ItemEditorContext> {
    private ItemStack itemStack;

    public ItemEditorContext(ItemStack itemStack, Component errorTooltip, boolean canSaveToVault, Consumer<ItemEditorContext> action) {
        super(EditorData.save(itemStack), errorTooltip, canSaveToVault, action);
        this.itemStack = itemStack.copy();
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    public boolean prepare() {
        var result = EditorData.parse(getTag());
        if (result.error().isPresent()) {
            // Minecraft 26.3 returns plain text for both outer and nested stack limits.
            String reason = result.error().get().message();
            var limit = Pattern.compile("Item stack with (?:stack size|count) of (\\d+) was larger than maximum: (\\d+)").matcher(reason);
            MutableComponent message;
            if (limit.matches()) {
                message = Component.translatable("ibeeditor.message.stack_limit", limit.group(1), limit.group(2));
            } else if (reason.equals("Item cannot be both damageable and stackable")) {
                message = Component.translatable("ibeeditor.message.damageable_stack");
            } else {
                message = Component.literal(reason);
            }
            ClientUtil.showMessage(message.withStyle(net.minecraft.ChatFormatting.RED));
            return false;
        }
        itemStack = result.getOrThrow();
        return true;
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
        var parts = new java.util.StringJoiner(",", "[", "]").setEmptyValue("");
        EditorData.save(itemStack).getCompoundOrEmpty("components").entrySet().forEach(entry -> {
            String key = entry.getKey();
            parts.add(key.startsWith("!") ? key : key + "=" + entry.getValue());
        });
        return "/give @p " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(itemStack.getItem()) + parts + " " + itemStack.getCount();
    }
}
