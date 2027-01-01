package com.github.franckyi.ibeeditor.client.screen.view.selection.element;

import com.github.franckyi.guapi.api.mvc.View;
import com.github.franckyi.guapi.api.node.HBox;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.VBox;
import com.github.franckyi.guapi.base.node.HBoxImpl;
import com.github.franckyi.guapi.base.node.LabelImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class ListSelectionElementView implements View {
    private HBox root;
    private Label nameLabel;
    private Label idLabel;
    protected VBox labels;
    protected Component details;

    @Override
    public void build() {
        nameLabel = new RowLabel();
        idLabel = new RowLabel();
        labels = vBox(2, nameLabel, idLabel).fillWidth().align(CENTER);
        root = new HBoxImpl(5) {
            @Override
            public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
                super.render(graphics, mouseX, mouseY, delta);
                if (!inBounds(mouseX, mouseY) || !(getParent() instanceof ListView<?> list)
                        || !list.inBounds(mouseX, mouseY)) return;
                if (details != null) {
                    Minecraft.getInstance().screen.setTooltipForNextRenderPass(details);
                } else if (nameLabel.getComputedWidth() > nameLabel.getWidth() || idLabel.getComputedWidth() > idLabel.getWidth()) {
                    Minecraft.getInstance().screen.setTooltipForNextRenderPass(text().append(nameLabel.getLabel())
                            .append("\n").append(idLabel.getLabel()));
                }
            }
        }.add(labels, 1).padding(0, 5).fillHeight().align(CENTER);
    }

    protected static class RowLabel extends LabelImpl {
        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            if (getComputedWidth() <= getWidth()) {
                super.render(graphics, mouseX, mouseY, delta);
                return;
            }
            var font = Minecraft.getInstance().font;
            var ellipsis = text("…").setStyle(getLabel().getStyle());
            int available = getWidth() - font.width(ellipsis);
            if (available < 0) return;
            var shortened = text(font.substrByWidth(getLabel(), available).getString()).setStyle(getLabel().getStyle());
            graphics.drawString(font, shortened.append(ellipsis), getX(), getY(), 0xffffff);
        }
    }

    @Override
    public HBox getRoot() {
        return root;
    }

    public Label getNameLabel() {
        return nameLabel;
    }

    public Label getIdLabel() {
        return idLabel;
    }
}
