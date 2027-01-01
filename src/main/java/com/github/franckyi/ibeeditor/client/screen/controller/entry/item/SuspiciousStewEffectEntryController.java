package com.github.franckyi.ibeeditor.client.screen.controller.entry.item;

import com.github.franckyi.ibeeditor.client.screen.controller.entry.SelectionEntryController;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.SuspiciousStewEffectEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.item.SuspiciousStewEffectEntryView;

public class SuspiciousStewEffectEntryController extends SelectionEntryController<SuspiciousStewEffectEntryModel, SuspiciousStewEffectEntryView> {
    public SuspiciousStewEffectEntryController(SuspiciousStewEffectEntryModel model, SuspiciousStewEffectEntryView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        view.getDurationField().setText(Integer.toString(model.getDuration()));
        view.getDurationField().textProperty().addListener(value -> {
            if (view.getDurationField().isValid()) {
                model.setDuration(Integer.parseInt(value));
            }
            updateValidity();
        });
        model.durationProperty().addListener(value -> view.getDurationField().setText(Integer.toString(value)));
        view.getTextField().validProperty().addListener(value -> updateValidity());
        view.getDurationField().validProperty().addListener(value -> updateValidity());
        updateValidity();
    }

    private void updateValidity() {
        model.setValid(view.getTextField().isValid() && view.getDurationField().isValid());
    }
}
