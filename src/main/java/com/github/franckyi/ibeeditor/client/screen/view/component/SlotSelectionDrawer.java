package com.github.franckyi.ibeeditor.client.screen.view.component;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.RenderHelper;
import com.github.franckyi.guapi.api.node.Label;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.util.Align;
import com.github.franckyi.guapi.api.util.Insets;
import com.github.franckyi.guapi.base.node.VBoxImpl;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class SlotSelectionDrawer extends VBoxImpl {
    private static final int PADDING = 5;
    private static final int SPACING = 3;
    private static final int TITLE_HEIGHT = 12;
    private static final int ROW_HEIGHT = 22;
    private static final int MIN_CONTENT_WIDTH = 90;
    private static final long ANIMATION_NANOS = 140_000_000L;

    private final Label titleLabel;
    private final ListView<SlotDrawerHost.Option> optionList;
    private final Runnable onOptionSelected;
    private int targetWidth;
    private double animationStartWidth;
    private long animationStartNanos;

    public SlotSelectionDrawer(Runnable onOptionSelected) {
        super(SPACING);
        this.onOptionSelected = onOptionSelected;
        setPrefWidth(0);
        setPadding(new Insets(PADDING));
        setAlignment(Align.TOP_RIGHT);
        setBackgroundColor(Color.fromRGBA(0, 0, 0, 0.78));
        titleLabel = label(EMPTY_TEXT).prefHeight(TITLE_HEIGHT).textAlign(Align.CENTER).shadow(true).invisible();
        optionList = listView(SlotDrawerHost.Option.class, list -> list
                .itemHeight(ROW_HEIGHT)
                .padding(2)
                .renderer(this::renderOption));
        optionList.setVisible(false);
        getChildren().add(titleLabel);
        getChildren().add(optionList);
    }

    public void open(Component title, List<SlotDrawerHost.Option> options) {
        int maxTextWidth = RenderHelper.getFontWidth(title);
        for (SlotDrawerHost.Option option : options) {
            maxTextWidth = Math.max(maxTextWidth, RenderHelper.getFontWidth(option.label()) + 14);
        }
        int contentWidth = Math.max(MIN_CONTENT_WIDTH, maxTextWidth + 24);
        titleLabel.setLabel(title);
        titleLabel.setPrefWidth(contentWidth);
        optionList.setPrefWidth(contentWidth);
        optionList.getItems().setAll(options);
        hideContent();
        targetWidth = contentWidth + getPadding().getHorizontal();
        animationStartWidth = Math.max(0, getPrefWidth());
        animationStartNanos = System.nanoTime();
    }

    public void close() {
        if (targetWidth == 0 && getPrefWidth() == 0) {
            return;
        }
        hideContent();
        animationStartWidth = Math.max(0, getPrefWidth());
        animationStartNanos = System.nanoTime();
        targetWidth = 0;
    }

    @Override
    public boolean preRender(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        updateAnimation();
        int effectiveTargetWidth = Math.min(targetWidth, getMaxWidth());
        boolean contentVisible = targetWidth > 0
                && getWidth() > 0
                && getWidth() >= effectiveTargetWidth
                && getWidth() >= getPadding().getHorizontal() + 20;
        if (titleLabel.isVisible() != contentVisible) {
            titleLabel.setVisible(contentVisible);
            optionList.setVisible(contentVisible);
        }
        if (!contentVisible) {
            return super.preRender(guiGraphics, mouseX, mouseY, delta);
        }
        int availableHeight = getParentPrefHeight() != Node.NONE ? getParentPrefHeight() : getHeight();
        if (availableHeight > 0) {
            int maxListHeight = Math.max(ROW_HEIGHT,
                    availableHeight - getPadding().getVertical() - TITLE_HEIGHT - getSpacing());
            if (optionList.getMaxHeight() != maxListHeight) {
                optionList.setMaxHeight(maxListHeight);
            }
        }
        return super.preRender(guiGraphics, mouseX, mouseY, delta);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        guiGraphics.enableScissor(getLeft(), getTop(), getRight(), getBottom());
        try {
            super.render(guiGraphics, mouseX, mouseY, delta);
        } finally {
            guiGraphics.disableScissor();
        }
    }

    @Override
    public void postRender(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        if (getWidth() > 0 && getHeight() > 0) {
            super.postRender(guiGraphics, mouseX, mouseY, delta);
        }
    }

    private void updateAnimation() {
        int currentWidth = Math.max(0, getPrefWidth());
        if (currentWidth == targetWidth) {
            if (targetWidth == 0) {
                hideContent();
            }
            return;
        }
        double progress = (System.nanoTime() - animationStartNanos) / (double) ANIMATION_NANOS;
        progress = Math.max(0, Math.min(1, progress));
        double eased = 1 - Math.pow(1 - progress, 3);
        int nextWidth = (int) Math.round(animationStartWidth + (targetWidth - animationStartWidth) * eased);
        if (progress >= 1) {
            nextWidth = targetWidth;
        }
        if (nextWidth != currentWidth) {
            setPrefWidth(nextWidth);
        }
        if (progress >= 1 && targetWidth == 0) {
            hideContent();
        }
    }

    private void hideContent() {
        titleLabel.setVisible(false);
        optionList.setVisible(false);
    }

    private Node renderOption(SlotDrawerHost.Option option) {
        MutableComponent text = option.label().copy();
        if (option.selected()) {
            text = Component.literal("> ").withStyle(ChatFormatting.GREEN)
                    .append(text.withStyle(ChatFormatting.GREEN));
        }
        return button(text).action(() -> {
            option.action().run();
            onOptionSelected.run();
        });
    }
}
