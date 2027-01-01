package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.ibeeditor.client.context.EditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.category.CategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.EditorCategoryModel;

import java.util.HashSet;
import java.util.Set;

public abstract class StandardEditorModel extends CategoryEntryScreenModel<EditorCategoryModel> implements EditorModel {
    private final EditorContext<?> context;
    private final Set<CategoryModel> visited = new HashSet<>();

    public StandardEditorModel(EditorContext<?> context) {
        this.context = context;
        selectedCategoryProperty().addListener(category -> visited.add(category));
    }

    @Override
    public void apply() {
        // List categories rebuild their NBT. Leave unopened categories byte-for-byte intact.
        getCategories().stream().filter(visited::contains).forEach(EditorCategoryModel::apply);
    }

    @Override
    public void update() {
        EditorModel.super.update();
    }

    @Override
    public EditorContext<?> getContext() {
        return context;
    }
}
