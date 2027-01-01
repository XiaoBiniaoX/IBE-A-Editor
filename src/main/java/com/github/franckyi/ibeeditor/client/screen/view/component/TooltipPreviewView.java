package com.github.franckyi.ibeeditor.client.screen.view.component;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.RenderHelper;
import com.github.franckyi.guapi.api.event.MouseScrollEvent;
import com.github.franckyi.guapi.api.util.ScreenEventType;
import com.github.franckyi.guapi.base.node.VBoxImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;

public class TooltipPreviewView extends VBoxImpl {
    private static final int PADDING = 3;
    private static final int LINE_HEIGHT = 10;
    private static final int SCROLLBAR_WIDTH = 4;
    private static final int SCROLL_STEP = 12;

    private ItemStack itemStack = ItemStack.EMPTY;
    private List<FormattedCharSequence> lines = List.of();
    private int maxScroll;
    private int scrollOffset;
    private int cachedWidth = -1;
    private boolean cachedAdvanced;
    private boolean dirty = true;

    public TooltipPreviewView() {
        addListener(ScreenEventType.MOUSE_SCOLLED, this::onScroll);
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack == null ? ItemStack.EMPTY : itemStack;
        dirty = true;
        scrollOffset = 0;
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.render(guiGraphics, mouseX, mouseY, delta);
        if (itemStack.isEmpty() || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        updateLayout();
        if (lines.isEmpty()) {
            return;
        }
        int contentX = getLeft() + PADDING;
        int contentY = getTop() + PADDING - scrollOffset;
        ClientTooltipPositioner positioner = (screenWidth, screenHeight, tooltipX, tooltipY, tooltipWidth, tooltipHeight) ->
                new Vector2i(contentX, contentY);
        guiGraphics.enableScissor(getLeft(), getTop(), getRight(), getBottom());
        try {
            guiGraphics.tooltip(Minecraft.getInstance().font, lines.stream().map(net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent::create).toList(),
                    contentX, contentY, positioner, null, true, itemStack);
        } finally {
            guiGraphics.disableScissor();
        }
        renderScrollbar(guiGraphics);
    }

    private void updateLayout() {
        int maxTextWidth = Math.max(1, getWidth() - PADDING * 2 - SCROLLBAR_WIDTH);
        boolean advanced = Minecraft.getInstance().options.advancedItemTooltips;
        if (!dirty && cachedWidth == maxTextWidth && cachedAdvanced == advanced) {
            return;
        }
        dirty = false;
        cachedWidth = maxTextWidth;
        cachedAdvanced = advanced;
        lines = buildLines(maxTextWidth);
        int contentHeight = (lines.size() == 1 ? -2 : 0) + lines.size() * LINE_HEIGHT;
        int outerHeight = lines.isEmpty() ? 0 : contentHeight + PADDING * 2;
        maxScroll = Math.max(0, outerHeight - getHeight());
        scrollOffset = Math.min(scrollOffset, maxScroll);
    }

    private List<FormattedCharSequence> buildLines(int maxWidth) {
        Font font = Minecraft.getInstance().font;
        List<Component> tooltip = Screen.getTooltipFromItem(Minecraft.getInstance(), itemStack);
        List<FormattedCharSequence> result = new ArrayList<>();
        for (Component line : tooltip) {
            if (line.getString().isEmpty()) {
                result.add(line.getVisualOrderText());
            } else {
                result.addAll(font.split(line, maxWidth));
            }
        }
        return result;
    }

    private void onScroll(MouseScrollEvent event) {
        updateLayout();
        if (maxScroll <= 0 || event.getDeltaY() == 0) {
            return;
        }
        int next = (int) Math.round(scrollOffset - event.getDeltaY() * SCROLL_STEP);
        scrollOffset = Math.max(0, Math.min(maxScroll, next));
        event.consume();
    }

    private void renderScrollbar(GuiGraphicsExtractor guiGraphics) {
        if (maxScroll <= 0) {
            return;
        }
        int trackX = getRight() - SCROLLBAR_WIDTH + 1;
        int top = getTop();
        int bottom = getBottom();
        RenderHelper.fillRectangle(guiGraphics, trackX, top, trackX + 2, bottom, Color.fromRGBA(0, 0, 0, 0.45));
        int viewport = bottom - top;
        int thumbHeight = Math.max(8, viewport * viewport / (viewport + maxScroll));
        int travel = viewport - thumbHeight;
        int thumbTop = top + (int) Math.round((double) scrollOffset / maxScroll * travel);
        RenderHelper.fillRectangle(guiGraphics, trackX, thumbTop, trackX + 2, thumbTop + thumbHeight,
                Color.fromRGBA(255, 255, 255, 0.55));
    }
}
