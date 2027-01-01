package com.github.franckyi.ibeeditor.client.screen.controller;

import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.franckyi.ibeeditor.client.screen.model.category.CategoryModel;
import com.github.franckyi.ibeeditor.client.screen.view.CategoryView;
import net.minecraft.util.text.TextFormatting;
import com.github.franckyi.guapi.api.Component;

public class CategoryController extends AbstractController<CategoryModel, CategoryView> {
    public CategoryController(CategoryModel model, CategoryView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        model.selectedProperty().addListener(this::updateLabel);
        model.validProperty().addListener(this::updateLabel);
        view.getLabel().hoveredProperty().addListener(this::updateLabel);
        view.getLabel().onAction(() -> model.getParent().setSelectedCategory(model));
        view.getLabel().setLabel(model.getName());
        updateLabel();
    }

    private void updateLabel() {
        Component text = model.getName().plainCopy();
        if (view.getLabel().isHovered()) {
            text.withStyle(TextFormatting.UNDERLINE);
        }
        if (model.isSelected()) {
            text.withStyle(TextFormatting.BOLD);
            if (model.isValid()) {
                text.withStyle(TextFormatting.YELLOW);
            } else {
                text.withStyle(TextFormatting.RED);
            }
        } else if (!model.isValid()) {
            text.withStyle(TextFormatting.RED);
        }
        view.getLabel().setLabel(text);
    }
}
