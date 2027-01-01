package com.github.franckyi.ibeeditor.client.screen.model.selection;

import com.github.franckyi.guapi.api.mvc.Model;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.franckyi.guapi.api.Component;

import java.util.List;
import java.util.function.Consumer;

public final class ListSelectionScreenModel implements Model {
    private final Component title;
    private final String initialValue;
    private final List<? extends ListSelectionElementModel> items;
    private final Consumer<String> action;
    private final boolean groupByNamespace;
    public ListSelectionScreenModel(Component title, String initialValue,
                                       List<? extends ListSelectionElementModel> items,
                                       Consumer<String> action, boolean groupByNamespace) {
        this.title = title;
        this.initialValue = initialValue;
        this.items = items;
        this.action = action;
        this.groupByNamespace = groupByNamespace;
    }
    public Component title() { return title; }
    public String initialValue() { return initialValue; }
    public List<? extends ListSelectionElementModel> items() { return items; }
    public Consumer<String> action() { return action; }
    public boolean groupByNamespace() { return groupByNamespace; }

    public Component getTitle() {
        return title;
    }

    public String getInitialValue() {
        return initialValue;
    }

    public List<? extends ListSelectionElementModel> getElements() {
        return items;
    }

    public Consumer<String> getAction() {
        return action;
    }

    public boolean isDualColumn() {
        return true;
    }
}
