package com.github.franckyi.ibeeditor.client.screen.controller.entry;

import com.github.franckyi.guapi.api.util.DebugMode;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EnumEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.EnumEntryView;
import com.github.franckyi.ibeeditor.common.ModTexts;

import java.util.Locale;

public class EnumEntryController<E> extends ValueEntryController<EnumEntryModel<E>, EnumEntryView<E>> {
    public EnumEntryController(EnumEntryModel<E> model, EnumEntryView<E> view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        view.getButton().getValues().setAll(model.getValues());
        if (model.getValue() instanceof DebugMode) {
            view.getButton().setTextFactory(value -> ModTexts.gui("debug_mode." + value.toString().toLowerCase(Locale.ROOT)));
        }
        view.getButton().valueProperty().addListener(model::setValue);
        model.valueProperty().addListener(view.getButton()::setValue);
        view.getButton().setValue(model.getValue());
    }
}
