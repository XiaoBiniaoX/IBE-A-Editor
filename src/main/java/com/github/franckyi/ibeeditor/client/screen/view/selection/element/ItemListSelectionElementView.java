package com.github.franckyi.ibeeditor.client.screen.view.selection.element;

import com.github.franckyi.guapi.api.node.ItemView;
import net.minecraft.network.chat.Component;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class ItemListSelectionElementView extends ListSelectionElementView {
    private ItemView itemView;

    @Override
    public void build() {
        super.build();
        getRoot().getChildren().add(0, itemView = itemView());
    }

    public ItemView getItemView() {
        return itemView;
    }

    public void setEnchantmentDetails(Component level, Component appliesTo, Component tooltip) {
        labels.getChildren().remove(getNameLabel());
        labels.getChildren().add(0, hBox(4).add(getNameLabel(), 1).add(label(level)));
        var supportedLabel = new RowLabel();
        supportedLabel.setLabel(appliesTo);
        labels.getChildren().add(supportedLabel);
        details = tooltip;
    }
}
