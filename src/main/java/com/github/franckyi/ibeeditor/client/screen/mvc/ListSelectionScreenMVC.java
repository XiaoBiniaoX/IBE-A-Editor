package com.github.franckyi.ibeeditor.client.screen.mvc;

import com.github.franckyi.guapi.api.mvc.MVC;
import com.github.franckyi.ibeeditor.client.screen.controller.selection.ListSelectionScreenController;
import com.github.franckyi.ibeeditor.client.screen.model.selection.ListSelectionScreenModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.ListSelectionScreenView;

public final class ListSelectionScreenMVC implements MVC<ListSelectionScreenModel, ListSelectionScreenView, ListSelectionScreenController> {
    public static final ListSelectionScreenMVC INSTANCE = new ListSelectionScreenMVC();

    private ListSelectionScreenMVC() {
    }

    @Override
    public ListSelectionScreenView setup(ListSelectionScreenModel model) {
        return MVC.createViewAndBind(model, () -> new ListSelectionScreenView(model.separateByNamespace()),
                ListSelectionScreenController::new);
    }
}
