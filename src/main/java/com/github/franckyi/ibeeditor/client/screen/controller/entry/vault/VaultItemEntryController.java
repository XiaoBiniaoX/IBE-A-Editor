package com.github.franckyi.ibeeditor.client.screen.controller.entry.vault;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.ibeeditor.client.ClientContext;
import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.logic.ClientVaultActionLogic;
import com.github.franckyi.ibeeditor.client.screen.controller.entry.EntryController;
import com.github.franckyi.ibeeditor.client.screen.model.entry.vault.VaultItemEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.vault.VaultItemEntryView;
import com.github.franckyi.ibeeditor.common.CommonUtil;
import com.github.franckyi.ibeeditor.common.EditorType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.item.ItemStack;

public class VaultItemEntryController extends EntryController<VaultItemEntryModel, VaultItemEntryView> {
    public VaultItemEntryController(VaultItemEntryModel model, VaultItemEntryView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        view.getItemView().itemProperty().bind(model.itemStackProperty());
        if (model.getUnreadable() != null) {
            view.getLabel().setLabel(net.minecraft.network.chat.Component.literal("⚠ " + model.getUnreadable().getStringOr("id", "?")));
            view.getOpenEditorButton().setDisable(true);
            view.getOpenNBTEditorButton().setDisable(true);
            view.getOpenSNBTEditorButton().setDisable(true);
        } else view.getLabel().labelProperty().bind(model.itemStackProperty().map(ItemStack::getHoverName));
        view.getButtonBox().getChildren().remove(view.getResetButton());
        view.getGiveItemButton().disableProperty().bind(model.itemStackProperty().mapToBoolean(stack -> stack.isEmpty()
                || !(Minecraft.getInstance().player.isCreative() || ClientContext.isModInstalledOnServer())));
        view.getGiveItemButton().onAction(() -> {
            var player = Minecraft.getInstance().player;
            if (ClientContext.isModInstalledOnServer()) {
                ClientVaultActionLogic.giveVaultItem(model.getItemStack());
            } else if (player.isCreative()) {
                int slot = player.getInventory().getFreeSlot();
                if (slot < 0) {
                    ClientUtil.showMessage(net.minecraft.network.chat.Component.translatable("ibeeditor.gui.inventory_full"));
                    return;
                }
                player.connection.send(new ServerboundSetCreativeModeSlotPacket(slot < 9 ? slot + 36 : slot, model.getItemStack()));
                CommonUtil.showVaultItemGiveSuccess(player);
            } else return;
            Guapi.getScreenHandler().hideScene();
        });
        view.getOpenEditorButton().onAction(() -> openEditor(EditorType.STANDARD));
        view.getOpenNBTEditorButton().onAction(() -> openEditor(EditorType.NBT));
        view.getOpenSNBTEditorButton().onAction(() -> openEditor(EditorType.SNBT));
    }

    private void openEditor(EditorType editorType) {
        ModScreenHandler.openEditor(editorType, new ItemEditorContext(model.getItemStack(),
                null, false, context -> model.setItemStack(context.getItemStack())));
    }
}
