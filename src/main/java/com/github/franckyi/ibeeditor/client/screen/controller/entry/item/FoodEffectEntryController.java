package com.github.franckyi.ibeeditor.client.screen.controller.entry.item;

import com.github.franckyi.ibeeditor.client.screen.controller.entry.SelectionEntryController;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.FoodEffectEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.item.FoodEffectEntryView;

public class FoodEffectEntryController extends SelectionEntryController<FoodEffectEntryModel, FoodEffectEntryView> {
    public FoodEffectEntryController(FoodEffectEntryModel model, FoodEffectEntryView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        view.getAmplifierField().setText(Integer.toString(model.getAmplifier()));
        view.getDurationField().setText(Integer.toString(model.getDuration()));
        view.getProbabilityField().setText(Float.toString(model.getProbability()));
        view.getAmbientBox().checkedProperty().bindBidirectional(model.ambientProperty());
        view.getShowParticlesBox().checkedProperty().bindBidirectional(model.showParticlesProperty());
        view.getShowIconBox().checkedProperty().bindBidirectional(model.showIconProperty());
        view.getAmplifierField().textProperty().addListener(value -> {
            if (view.getAmplifierField().isValid()) {
                model.setAmplifier(Integer.parseInt(value));
            }
            updateValidity();
        });
        model.amplifierProperty().addListener(value ->
                view.getAmplifierField().setText(Integer.toString(value)));
        view.getDurationField().textProperty().addListener(value -> {
            if (view.getDurationField().isValid()) {
                model.setDuration(Integer.parseInt(value));
            }
            updateValidity();
        });
        model.durationProperty().addListener(value ->
                view.getDurationField().setText(Integer.toString(value)));
        view.getProbabilityField().textProperty().addListener(value -> {
            if (view.getProbabilityField().isValid()) {
                model.setProbability(Float.parseFloat(value));
            }
            updateValidity();
        });
        model.probabilityProperty().addListener(value ->
                view.getProbabilityField().setText(Float.toString(value)));
        view.getTextField().validProperty().addListener(value -> updateValidity());
        view.getAmplifierField().validProperty().addListener(value -> updateValidity());
        view.getDurationField().validProperty().addListener(value -> updateValidity());
        view.getProbabilityField().validProperty().addListener(value -> updateValidity());
        updateValidity();
    }

    private void updateValidity() {
        model.setValid(view.getTextField().isValid()
                && view.getAmplifierField().isValid()
                && view.getDurationField().isValid()
                && view.getProbabilityField().isValid());
    }
}
