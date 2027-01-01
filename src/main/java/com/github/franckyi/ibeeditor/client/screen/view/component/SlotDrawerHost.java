package com.github.franckyi.ibeeditor.client.screen.view.component;

import com.github.franckyi.guapi.api.event.MouseEvent;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.util.ScreenEventType;
import com.github.franckyi.guapi.base.node.HBoxImpl;
import com.github.franckyi.guapi.api.Component;

import java.util.List;

public class SlotDrawerHost extends HBoxImpl {
    private final SlotSelectionDrawer drawer;
    private Object owner;

    public SlotDrawerHost(Node content) {
        super();
        drawer = new SlotSelectionDrawer(this::onOptionSelected);
        getChildren().add(content);
        getChildren().add(drawer);
    }

    public void toggle(Object owner, Component title, List<Option> options) {
        if (this.owner == owner) {
            close();
        } else {
            this.owner = owner;
            drawer.open(title, options);
        }
    }

    public void close() {
        owner = null;
        drawer.close();
    }

    private void onOptionSelected() {
        owner = null;
        drawer.close();
    }

    @Override
    protected void updateChildren() {
        if (getChildren().size() < 2) {
            return;
        }
        Node content = getChildren().get(0);
        int innerWidth = Math.max(0, getWidth() - getPadding().getHorizontal());
        int innerHeight = Math.max(0, getHeight() - getPadding().getVertical());
        int left = getX() + getPadding().getLeft();
        int top = getY() + getPadding().getTop();
        content.setX(left);
        content.setY(top);
        content.setParentPrefWidth(innerWidth);
        content.setParentPrefHeight(innerHeight);
        drawer.setMaxWidth(innerWidth);
        int drawerWidth = Math.max(0, Math.min(drawer.getPrefWidth(), innerWidth));
        drawer.setX(left + innerWidth - drawerWidth);
        drawer.setY(top);
        drawer.setParentPrefHeight(innerHeight);
    }

    @Override
    public <E extends MouseEvent> void handleMouseEvent(ScreenEventType<E> target, E event) {
        if (drawer.getWidth() > 0 && drawer.inBounds(event.getMouseX(), event.getMouseY())) {
            drawer.handleMouseEvent(target, event);
            return;
        }
        super.handleMouseEvent(target, event);
    }

    public static final class Option {
        private final Component label;
        private final boolean selected;
        private final Runnable action;
        public Option(Component label, boolean selected, Runnable action) {
            this.label = label;
            this.selected = selected;
            this.action = action;
        }
        public Component label() { return label; }
        public boolean selected() { return selected; }
        public Runnable action() { return action; }
    }
}
