package com.github.franckyi.ibeeditor.client.screen.view.selection;

import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.ibeeditor.ClientPlatformUtil.ModInfo;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.mvc.ListSelectionElementMVC;
import com.github.franckyi.ibeeditor.client.screen.view.ScreenView;
import com.github.franckyi.ibeeditor.common.ModTexts;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class ListSelectionScreenView extends ScreenView {
    private final boolean dualColumn;
    private final ListView<ModInfo> modListView;
    private ListView<ListSelectionElementModel> listView;
    private ListView<ListSelectionElementModel> secondListView;
    private TextField searchField;

    public ListSelectionScreenView(boolean dualColumn, boolean groupByNamespace) {
        this.dualColumn = dualColumn;
        modListView = groupByNamespace ? new ModFilterList() : null;
    }

    @Override
    protected Node createEditor() {
        com.github.franckyi.guapi.api.node.VBox content = vBox(center -> {
            center.add(searchField = textField().placeholder(ModTexts.SEARCH));
            center.add(hBox(lists -> {
                int weight = modListView == null ? 1 : 3;
                lists.add(listView = createListView(), weight);
                if (dualColumn) lists.add(secondListView = createListView(), weight);
                if (modListView != null) lists.add(modListView, 2);
                lists.spacing(5).fillHeight();
            }), 1);
            center.spacing(5).fillWidth();
        });
        if (modListView != null) return content;
        return hBox(editor -> {
            editor.add(vBox(), 1);
            editor.add(content, 4);
            editor.add(vBox(), 1);
            editor.spacing(10).fillHeight();
        });
    }

    private ListView<ListSelectionElementModel> createListView() {
        return listView(ListSelectionElementModel.class, 25)
                .renderer(item -> mvc(ListSelectionElementMVC.INSTANCE, item))
                .padding(5).childrenFocusable();
    }

    public ListView<ListSelectionElementModel> getListView() {
        return listView;
    }

    public ListView<ListSelectionElementModel> getSecondListView() {
        return secondListView;
    }

    public ListView<ModInfo> getModListView() {
        return modListView;
    }

    public TextField getSearchField() {
        return searchField;
    }
}
