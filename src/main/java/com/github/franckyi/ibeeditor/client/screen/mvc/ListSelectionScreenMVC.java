package com.github.franckyi.ibeeditor.client.screen.mvc;

import com.github.franckyi.guapi.api.mvc.SimpleMVC;
import com.github.franckyi.ibeeditor.client.screen.controller.selection.ListSelectionScreenController;
import com.github.franckyi.ibeeditor.client.screen.model.selection.ListSelectionScreenModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.ListSelectionScreenView;

public final class ListSelectionScreenMVC extends SimpleMVC<ListSelectionScreenModel, ListSelectionScreenView, ListSelectionScreenController> {
    public static final ListSelectionScreenMVC INSTANCE = new ListSelectionScreenMVC();

    private ListSelectionScreenMVC() {
        super(() -> new ListSelectionScreenView(false, false), ListSelectionScreenController::new);
    }

    @Override
    public ListSelectionScreenView setup(ListSelectionScreenModel model) {
        model.initalize();
        ListSelectionScreenView view = new ListSelectionScreenView(model.isDualColumn(), model.groupByNamespace());
        view.build();
        new ListSelectionScreenController(model, view).bind();
        return view;
    }
}
