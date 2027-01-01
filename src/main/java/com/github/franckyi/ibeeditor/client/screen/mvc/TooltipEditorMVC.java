package com.github.franckyi.ibeeditor.client.screen.mvc;

import com.github.franckyi.guapi.api.mvc.SimpleMVC;
import com.github.franckyi.ibeeditor.client.screen.controller.TooltipEditorController;
import com.github.franckyi.ibeeditor.client.screen.model.TooltipEditorModel;
import com.github.franckyi.ibeeditor.client.screen.view.TooltipEditorView;

public final class TooltipEditorMVC extends SimpleMVC<TooltipEditorModel, TooltipEditorView, TooltipEditorController> {
    public static final TooltipEditorMVC INSTANCE = new TooltipEditorMVC();

    private TooltipEditorMVC() {
        super(TooltipEditorView::new, TooltipEditorController::new);
    }
}
