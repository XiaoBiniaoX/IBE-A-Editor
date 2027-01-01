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
import com.github.franckyi.guapi.api.GuiGraphics;
import net.minecraft.util.math.MathHelper;

import java.util.List;
import java.util.function.ToIntFunction;

public abstract class AbstractVanillaListNodeSkinDelegate<N extends ListNode<E>, E, T extends AbstractVanillaListNodeSkinDelegate.NodeEntry<N, E, T>> implements VanillaWidgetSkinDelegate {
    protected final N node;
    protected boolean shouldRefreshSize = true;
    protected boolean shouldRefreshList = true;
    protected boolean shouldScrollTo = false;
    protected boolean shouldChangeFocus = false;

    public AbstractVanillaListNodeSkinDelegate(N node) {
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

    private final List<T> entries = new java.util.ArrayList<>();
    private int x0, y0, x1, y1;
    private static final int headerHeight = 0;
    private double scroll;
    private boolean dragging;
    private T focused;

    protected List<T> children() { return entries; }
    private int getItemCount() { return entries.size(); }
    protected T getFocused() { return focused; }
    protected void setFocused(T entry) {
        focused = entry;
        node.setFocusedElement(entry == null ? null : entry.getItem());
    }

    private T getEntryAtPosition(double x, double y) {
        if (x < x0 || x >= x1 || y < y0 || y >= y1 || getMaxScroll() > 0 && x >= getScrollbarPosition()) return null;
        int index = getEntryIndexAtPosition(y);
        return index < 0 ? null : entries.get(index);
    }

    public int getMaxScroll() { return Math.max(0, getMaxPosition() - (y1 - y0 - 4)); }
    private double getScrollAmount() { return scroll; }
    private void setScrollAmount(double value) { scroll = MathHelper.clamp(value, 0, getMaxScroll()); }
    private int thumb() {
        int h = y1 - y0;
        return Math.min(h - 8, Math.max(32, h * h / Math.max(1, getMaxPosition())));
    }

    private void drawScrollbar(GuiGraphics graphics) {
        if (getMaxScroll() == 0) return;
        int left = getScrollbarPosition();
        int top = y0 + (int)(scroll * (y1 - y0 - thumb()) / getMaxScroll());
        graphics.fill(left, y0, x1, y1, 0xff000000);
        graphics.fill(left, top, x1, top + thumb(), 0xff808080);
        graphics.fill(left, top, x1 - 1, top + thumb() - 1, 0xffc0c0c0);
    }


    public N getNode() {
        return node;
    }

    public int getRowWidth() {
        return node.getWidth() - node.getPadding().getHorizontal() - 6;
    }

    protected int getScrollbarPosition() {
        return node.getRight() - 6;
    }

    public int getRowLeft() {
        return node.getLeft() + node.getPadding().getLeft();
    }

    public int getEntryIndexAtPosition(double mouseY) {
        int relativeY = MathHelper.floor(mouseY - node.getY()) - headerHeight + (int) getScrollAmount() - 4;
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

    protected int getEntryHeight(int index) {
        List<T> entries = children();
        if (index >= 0 && index < entries.size()) {
            return getEntryHeight(entries.get(index));
        }
        return Math.max(1, node.getItemHeight());
    }

    private int getEntryOffset(int index) {
        List<T> entries = children();
        int limit = Math.min(index, entries.size());
        if (node.getItemHeightProvider() == null) return limit * Math.max(1, node.getItemHeight());
        int offset = 0;
        for (int i = 0; i < limit; i++) {
            offset += getEntryHeight(entries.get(i));
        }
        return offset;
    }

    protected int getRowTop(int index) {
        return y0 + 4 - (int) getScrollAmount() + getEntryOffset(index) + headerHeight;
    }

    protected int getRowBottom(int index) {
        return getRowTop(index) + getEntryHeight(index);
    }

    protected int getMaxPosition() {
        return getEntryOffset(children().size()) + headerHeight;
    }

    protected void centerScrollOn(T entry) {
        int index = children().indexOf(entry);
        if (index < 0) {
            return;
        }
        int top = getEntryOffset(index) + headerHeight + 4;
        int height = getEntryHeight(index);
        setScrollAmount(top + height / 2.0D - (y1 - y0) / 2.0D);
    }

    protected void ensureVisible(T entry) {
        int index = children().indexOf(entry);
        if (index < 0) {
            return;
        }
        int top = getRowTop(index);
        int height = getEntryHeight(index);
        int above = top - y0 - 4 - height;
        if (above < 0) {
            setScrollAmount(getScrollAmount() + above);
        }
        int below = y1 - top - height - height;
        if (below < 0) {
            setScrollAmount(getScrollAmount() - below);
        }
    }

    protected void renderBackground(GuiGraphics graphics) {
        graphics.fill(x0, y0, x1, y1, 0x78000000);
        graphics.hLine(x0, x1 - 1, y0, 0xB0000000);
        graphics.hLine(x0, x1 - 1, y1 - 1, 0xB0000000);
    }

    protected void renderList(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        int rowLeft = getRowLeft();
        int rowWidth = getRowWidth();
        int count = getItemCount();
        for (int i = 0; i < count; i++) {
            int top = getRowTop(i);
            int height = getEntryHeight(i);
            if (top + height >= y0 && top <= y1) {
                children().get(i).render(guiGraphics, i, top, rowLeft, rowWidth, height - 4, mouseX, mouseY, children().get(i) == getEntryAtPosition(mouseX, mouseY), delta);
            }
        }
    }

    public boolean preRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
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

    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        // Layout can run several times per frame. Blend the panel only once, after layout.
        renderBackground(guiGraphics);
        guiGraphics.enableScissor(x0, y0, x1, y1);
        try { renderList(guiGraphics, mouseX, mouseY, delta); } finally { guiGraphics.disableScissor(); }
        drawScrollbar(guiGraphics);
    }

    public void postRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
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
        x0 = node.getX(); x1 = node.getRight();
        y0 = node.getY(); y1 = node.getBottom();
        shouldRefreshSize = false;
    }

    public int getRight() {
        return node.getRight();
    }

    public int getBottom() {
        return node.getBottom();
    }

    protected void refreshList() {
        entries.clear(); focused = null;
        createList();
        setScrollAmount(getScrollAmount());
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
                    focused = e;
                    found = true;
                    break;
                }
            }
        }
        if (!found) {
            focused = null;
        }
        shouldChangeFocus = false;
    }

    public void doTick() {
        for (T child : children()) {
            child.getNode().doTick();
        }
    }

    public void mouseClicked(MouseButtonEvent event) {
        dragging = event.getButton() == 0 && getMaxScroll() > 0 && event.getMouseX() >= getScrollbarPosition();
        if (dragging) return;
        if (node.isChildrenFocusable()) setFocused(getEntryAtPosition(event.getMouseX(), event.getMouseY()));
        handleMouseEvent(ScreenEventType.MOUSE_CLICKED, event);
    }

    public void mouseReleased(MouseButtonEvent event) {
        dragging = false;
        handleMouseEvent(ScreenEventType.MOUSE_RELEASED, event);
    }

    public void mouseDragged(MouseDragEvent event) {
        if (dragging) {
            setScrollAmount(scroll + event.getDeltaY() * Math.max(1.0, (double)getMaxScroll() / (y1 - y0 - thumb())));
            return;
        }
        handleMouseEvent(ScreenEventType.MOUSE_DRAGGED, event);
    }

    public void mouseScrolled(MouseScrollEvent event) {
        setScrollAmount(scroll - event.getDeltaY() * node.getItemHeight() / 2.0);
        handleMouseEvent(ScreenEventType.MOUSE_SCOLLED, event);
    }

    public void mouseMoved(MouseEvent event) {
        // Off-screen rows retain their old coordinates after scrolling.
        T entry = getEntryAtPosition(event.getMouseX(), event.getMouseY());
        if (entry != null) entry.getNode().handleEvent(ScreenEventType.MOUSE_MOVED, event);
    }

    protected <EE extends MouseEvent> void handleMouseEvent(ScreenEventType<EE> target, EE event) {
        T row = getEntryAtPosition(event.getMouseX(), event.getMouseY());
        if (row != null) row.getNode().handleEvent(target, event);
    }

    protected abstract static class NodeEntry<N extends ListNode<E>, E, T extends NodeEntry<N, E, T>> {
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

        protected void renderBackground(GuiGraphics guiGraphics, int x, int y, int entryWidth, int entryHeight) {
            if (getList().getFocused() == this) {
                RenderHelper.fillRectangle(guiGraphics, x - 2, y - 2,
                        x + entryWidth + 3, y + entryHeight + 2, Color.fromRGBA(255, 255, 255, 79));
            }
        }

        public abstract void render(GuiGraphics graphics, int index, int y, int x, int width, int height, int mouseX, int mouseY, boolean hovered, float delta);
    }
}
