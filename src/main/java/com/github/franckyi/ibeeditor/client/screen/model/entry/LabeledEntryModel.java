package com.github.franckyi.ibeeditor.client.screen.model.entry;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.ibeeditor.client.screen.model.category.CategoryModel;
import com.github.franckyi.guapi.api.Component;

public abstract class LabeledEntryModel extends EntryModel {
    private final ObjectProperty<Component> labelProperty;
    private final IntegerProperty labeledContentWeightProperty;

    protected LabeledEntryModel(CategoryModel category, Component label) {
        super(category);
        labelProperty = ObjectProperty.create(label);
        labeledContentWeightProperty = IntegerProperty.create(1);
    }

    public Component getLabel() {
        return labelProperty().getValue();
    }

    public ObjectProperty<Component> labelProperty() {
        return labelProperty;
    }

    public void setLabel(Component value) {
        labelProperty().setValue(value);
    }

    public int getLabelWeight() {
        return labeledContentWeightProperty().getValue();
    }

    public IntegerProperty labeledContentWeightProperty() {
        return labeledContentWeightProperty;
    }

    @SuppressWarnings("unchecked")
    public <T extends LabeledEntryModel> T withWeight(int value) {
        labeledContentWeightProperty().setValue(value);
        return (T) this;
    }
}
