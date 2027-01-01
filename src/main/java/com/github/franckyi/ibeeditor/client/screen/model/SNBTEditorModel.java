package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.databindings.api.StringProperty;
import com.github.franckyi.ibeeditor.client.context.EditorContext;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.JsonToNBT;

public class SNBTEditorModel implements EditorModel {
    private final EditorContext<?> context;
    private final StringProperty valueProperty;
    private final ObservableBooleanValue validProperty;

    public SNBTEditorModel(EditorContext<?> context) {
        this.context = context;
        valueProperty = StringProperty.create(context.getTag().toString());
        validProperty = valueProperty.mapToBoolean(value -> {
            try {
                return JsonToNBT.getTagFromJson(value) != null;
            } catch (NBTException e) {
                return false;
            }
        });
    }

    public String getValue() {
        return valueProperty().getValue();
    }

    public StringProperty valueProperty() {
        return valueProperty;
    }

    public void setValue(String value) {
        valueProperty().setValue(value);
    }

    @Override
    public void apply() {
        try {
            context.setTag(JsonToNBT.getTagFromJson(getValue()));
        } catch (NBTException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EditorContext<?> getContext() {
        return context;
    }

    @Override
    public ObservableBooleanValue validProperty() {
        return validProperty;
    }
}
