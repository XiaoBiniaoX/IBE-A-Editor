package com.github.franckyi.ibeeditor.client.screen.controller.entry.item;

import com.github.franckyi.ibeeditor.client.ClientCache;
import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.screen.controller.entry.EntryController;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.AttributeModifierEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.item.AttributeModifierEntryView;
import com.github.franckyi.ibeeditor.client.screen.view.component.SlotDrawerHost;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.item.ModifierValidator;
import com.github.franckyi.guapi.api.node.Node;

import java.util.List;

public class AttributeModifierEntryController extends EntryController<AttributeModifierEntryModel, AttributeModifierEntryView> {

    public AttributeModifierEntryController(AttributeModifierEntryModel model, AttributeModifierEntryView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        view.getAmountField().textProperty().addListener(value -> {
            if (view.getAmountField().isValid()) {
                model.setAmount(Double.parseDouble(value));
            }
            updateValidity();
        });
        model.amountProperty().addListener(value -> {
            if (!view.getAmountField().isValid() || Double.parseDouble(view.getAmountField().getText()) != value) {
                view.getAmountField().setText(Double.toString(value));
            }
        });
        view.getAttributeNameField().textProperty().bindBidirectional(model.attributeNameProperty());
        model.attributeNameProperty().addListener(value -> updateValidity());
        view.getSlotButton().setLabel(model.getSlot().getText());
        model.slotProperty().addListener(value -> {
            if (value != null) {
                view.getSlotButton().setLabel(value.getText());
            }
            updateValidity();
        });
        view.getSlotButton().onAction(e -> openSlotDrawer());
        view.getOperationButton().valueProperty().bindBidirectional(model.operationProperty());
        view.getAmountField().setText(Double.toString(model.getAmount()));
        view.getAmountField().validProperty().addListener(value -> updateValidity());
        view.getAttributeNameField().getSuggestions().setAll(ClientCache.getAttributeSuggestions());
        view.getAttributeListButton().onAction(this::openAttributeList);
        if (!model.isEditable()) {
            view.getAttributeNameField().setDisable(true);
            view.getAttributeListButton().setDisable(true);
            view.getSlotButton().setDisable(true);
            view.getOperationButton().setDisable(true);
            view.getAmountField().setDisable(true);
            view.getDeleteButton().setDisable(true);
            view.getResetButton().setDisable(true);
        }
        updateValidity();
    }

    private void updateValidity() {
        if (!model.isEditable()) {
            model.setValid(true);
            return;
        }
        boolean amountValid = view.getAmountField().isValid()
                && ModifierValidator.isValidAmount(model.getAmount());
        boolean attributeValid = ModifierValidator.isValidAttributeName(model.getAttributeName());
        boolean slotValid = model.getSlot() != null
                && ModifierValidator.isValidSlot(model.getModifierSource(), model.getSlot().getValue());
        model.setValid(amountValid && attributeValid && slotValid);
    }

    private void openSlotDrawer() {
        SlotDrawerHost host = findSlotDrawerHost();
        if (host == null) {
            return;
        }
        List<SlotDrawerHost.Option> options = model.getAvailableSlots().stream()
                .map(slot -> new SlotDrawerHost.Option(slot.getText(), slot.equals(model.getSlot()),
                        () -> model.setSlot(slot)))
                .collect(java.util.stream.Collectors.toList());
        if (options.isEmpty()) {
            return;
        }
        host.toggle(this, ModTexts.SLOT, options);
    }

    private SlotDrawerHost findSlotDrawerHost() {
        Node node = getView().getRoot();
        while (node != null) {
            if (node instanceof SlotDrawerHost) {
                return (SlotDrawerHost) node;
            }
            node = node.getParent() instanceof Node ? (Node) node.getParent() : null;
        }
        return null;
    }

    private void openAttributeList() {
        ModScreenHandler.openListSelectionScreen(ModTexts.ATTRIBUTE,
                new net.minecraft.util.ResourceLocation(model.getAttributeName()).toString(),
                ClientCache.getAttributeSelectionItems(), id -> {
                    for (String name : ClientCache.getAttributeSuggestions()) {
                        if (("minecraft:" + name).equalsIgnoreCase(id)) {
                            model.setAttributeName(name);
                            return;
                        }
                    }
                    model.setAttributeName(id);
                }, true);
    }

}
