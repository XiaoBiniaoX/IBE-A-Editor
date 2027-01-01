package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.guapi.api.RenderHelper;
import com.github.franckyi.guapi.api.event.MouseButtonEvent;
import com.github.franckyi.guapi.api.event.MouseDragEvent;
import com.github.franckyi.guapi.api.event.MouseEvent;
import com.github.franckyi.guapi.api.event.MouseScrollEvent;
import com.github.franckyi.guapi.api.node.ListNode;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.util.ScreenEventType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.ToIntFunction;

public abstract class AbstractVanillaListNodeSkinDelegate<N extends ListNode<E>, E, T extends AbstractVanillaListNodeSkinDelegate.NodeEntry<N, E, T>> extends AbstractSelectionList<T> implements VanillaWidgetSkinDelegate {
    protected final N node;
    protected boolean shouldRefreshSize = true;
    protected boolean shouldRefreshList = true;
    protected boolean shouldScrollTo = false;
    protected boolean shouldChangeFocus = false;

    public AbstractVanillaListNodeSkinDelegate(N node) {
        super(Minecraft.getInstance(), node.getWidth(), node.getHeight(), node.getY(), Math.max(1, node.getItemHeight()));
        this.node = node;
        Runnable rs = this::shouldRefreshSize;
        node.xProperty().addListener(rs);
        node.yProperty().addListener(rs);
        node.baseXProperty().addListener(rs);
        node.baseYProperty().addListener(rs);
        node.widthProperty().addListener(rs);
        node.heightProperty().addListener(rs);
        node.fullWidthProperty().addListener(rs);
        node.fullHeightProperty().addListener(rs);
        node.rootProperty().addListener(this::shouldRefreshList);
        node.scrollToProperty().addListener(this::shouldScrollTo);
        node.focusedElementProperty().addListener(this::shouldChangeFocus);
        node.itemHeightProviderProperty().addListener(this::shouldRefreshList);
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    }

    public N getNode() {
        return node;
    }

    @Override
    public int getRowWidth() {
        return node.getWidth() - node.getPadding().getHorizontal() - 6;
    }

    @Override
    protected int scrollBarX() {
        return node.getRight() - 6;
    }

    @Override
    public int getRowLeft() {
        return node.getLeft() + node.getPadding().getLeft();
    }

    public int getEntryIndexAtPosition(double mouseY) {
        int relativeY = Mth.floor(mouseY - node.getY()) + (int) scrollAmount() - 4;
        if (relativeY < 0) {
            return -1;
        }
        List<T> entries = children();
        int offset = 0;
        for (int i = 0; i < entries.size(); i++) {
            int height = getEntryHeight(entries.get(i));
            if (relativeY < offset + height) {
                return i;
            }
            offset += height;
        }
        return -1;
    }

    protected int getEntryHeight(T entry) {
        ToIntFunction<E> provider = node.getItemHeightProvider();
        int height = provider == null ? node.getItemHeight() : provider.applyAsInt(entry.getItem());
        return Math.max(1, height);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean twice) {
        if (getEntryAtPosition(event.x(), event.y()) == null && !isOverScrollbar(event.x(), event.y())) {
            setFocused(null);
        }
        return super.mouseClicked(event, twice);
    }

    @SuppressWarnings("unchecked")
    public void setFocused(@Nullable GuiEventListener listener) {
        super.setFocused(listener);
        if (listener == null) {
            node.setFocusedElement(null);
        } else {
            node.setFocusedElement(((NodeEntry<?, E, ?>) listener).item);
        }
    }

    @Override
    public boolean preRender(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        boolean res = false;
        if (shouldRefreshSize) {
            refreshSize();
            res = true;
        }
        if (shouldRefreshList) {
            refreshList();
            res = true;
        }
        if (shouldScrollTo) {
            scrollTo();
            res = true;
        }
        if (shouldChangeFocus) {
            changeFocus();
            res = true;
        }
        return res;
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
        for (T entry : children()) {
            entry.getNode().postRender(guiGraphics, mouseX, mouseY, delta);
        }
    }

    protected void shouldRefreshSize() {
        shouldRefreshSize = true;
    }

    protected void shouldRefreshList() {
        shouldRefreshList = true;
    }

    protected void shouldScrollTo() {
        shouldScrollTo = true;
    }

    protected void shouldChangeFocus() {
        shouldChangeFocus = true;
    }

    protected void refreshSize() {
        updateSizeAndPosition(node.getWidth(), node.getHeight(), node.getX(), node.getY());
        shouldRefreshSize = false;
    }

    public int getRight() {
        return node.getRight();
    }

    public int getBottom() {
        return node.getBottom();
    }

    protected void refreshList() {
        clearEntries();
        createList();
        setScrollAmount(scrollAmount());
        shouldRefreshList = false;
    }

    protected abstract void createList();

    protected void scrollTo() {
        for (T e : children()) {
            if (e.getItem() == node.getScrollTo()) {
                centerScrollOn(e);
                break;
            }
        }
        shouldScrollTo = false;
    }

    protected void changeFocus() {
        boolean found = false;
        if (node.getFocusedElement() != null) {
            for (T e : children()) {
                if (e.getItem() == node.getFocusedElement()) {
                    super.setFocused(e);
                    found = true;
                    break;
                }
            }
        }
        if (!found) {
            super.setFocused(null);
        }
        shouldChangeFocus = false;
    }

    @Override
    public void doTick() {
        for (T child : children()) {
            child.getNode().doTick();
        }
    }

    @Override
    public void mouseClicked(MouseButtonEvent event) {
        VanillaWidgetSkinDelegate.super.mouseClicked(event);
        handleMouseEvent(ScreenEventType.MOUSE_CLICKED, event);
    }

    @Override
    public void mouseReleased(MouseButtonEvent event) {
        VanillaWidgetSkinDelegate.super.mouseReleased(event);
        handleMouseEvent(ScreenEventType.MOUSE_RELEASED, event);
    }

    @Override
    public void mouseDragged(MouseDragEvent event) {
        VanillaWidgetSkinDelegate.super.mouseDragged(event);
        handleMouseEvent(ScreenEventType.MOUSE_DRAGGED, event);
    }

    @Override
    public void mouseScrolled(MouseScrollEvent event) {
        VanillaWidgetSkinDelegate.super.mouseScrolled(event);
        handleMouseEvent(ScreenEventType.MOUSE_SCOLLED, event);
    }

    @Override
    public void mouseMoved(MouseEvent event) {
        VanillaWidgetSkinDelegate.super.mouseMoved(event);
        handleMouseEvent(ScreenEventType.MOUSE_MOVED, event);
    }

    protected <EE extends MouseEvent> void handleMouseEvent(ScreenEventType<EE> target, EE event) {
        for (T child : children()) {
            child.getNode().handleEvent(target, event);
            if (event.getTarget() != null) return;
        }
    }

    protected abstract static class NodeEntry<N extends ListNode<E>, E, T extends NodeEntry<N, E, T>> extends Entry<T> {
        private final AbstractVanillaListNodeSkinDelegate<N, E, T> list;
        private final E item;
        private Node node;

        public NodeEntry(AbstractVanillaListNodeSkinDelegate<N, E, T> list, E item) {
            this(list, item, null);
        }

        public NodeEntry(AbstractVanillaListNodeSkinDelegate<N, E, T> list, E item, Node node) {
            this.list = list;
            this.item = item;
            this.node = node;
        }

        public AbstractVanillaListNodeSkinDelegate<N, E, T> getList() {
            return list;
        }

        public E getItem() {
            return item;
        }

        public Node getNode() {
            return node;
        }

        public void setNode(Node node) {
            this.node = node;
        }

        protected void renderBackground(GuiGraphicsExtractor guiGraphics, int x, int y, int entryWidth, int entryHeight) {
            if (getList().getFocused() == this) {
                RenderHelper.fillRectangle(guiGraphics, x - 2, y - 2,
                        x + entryWidth + 3, y + entryHeight + 2, Color.fromRGBA(255, 255, 255, 79));
            }
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean twice) {
            return list.node.isChildrenFocusable();
        }
    }
}
