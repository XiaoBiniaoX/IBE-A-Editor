package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.Model;
import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.context.EditorContext;
import com.github.franckyi.ibeeditor.common.EditorType;

public interface EditorModel extends Model {
    EditorContext<?> getContext();

    default boolean isValid() {
        return validProperty().getValue();
    }

    ObservableBooleanValue validProperty();

    default void changeEditor(EditorType type) {
        if (!isValid()) return;
        apply();
        ModScreenHandler.openEditor(type, getContext(), true);
    }

    void apply();

    default void update() {
        apply();
        if (com.github.franckyi.ibeeditor.client.ClientEvents.submit(getContext())) Guapi.getScreenHandler().hideScene();
    }
}
