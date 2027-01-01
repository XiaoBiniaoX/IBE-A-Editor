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
        view.getTextField().setValidator(id -> net.minecraft.potion.Potion.getPotionFromResourceLocation(id) != null);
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
        });
        model.amplifierProperty().addListener(value ->
                view.getAmplifierField().setText(Integer.toString(value)));
        view.getDurationField().textProperty().addListener(value -> {
            if (view.getDurationField().isValid()) {
                model.setDuration(Integer.parseInt(value));
            }
        });
        model.durationProperty().addListener(value ->
                view.getDurationField().setText(Integer.toString(value)));
        view.getProbabilityField().textProperty().addListener(value -> {
            if (view.getProbabilityField().isValid()) {
                model.setProbability(Float.parseFloat(value));
            }
        });
        model.probabilityProperty().addListener(value -> {
            if (!view.getProbabilityField().isValid() || Float.parseFloat(view.getProbabilityField().getText()) != value) {
                view.getProbabilityField().setText(Float.toString(value));
            }
        });
        model.validProperty().bind(view.getTextField().validProperty().and(view.getAmplifierField().validProperty())
                .and(view.getDurationField().validProperty()).and(view.getProbabilityField().validProperty()));
    }
}
