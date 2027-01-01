package com.github.franckyi.ibeeditor.client.screen.controller.entry.item;

import com.github.franckyi.ibeeditor.client.screen.controller.entry.SelectionEntryController;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.item.PotionEffectEntryView;
import com.github.franckyi.guapi.api.util.Predicates;
import net.minecraft.potion.Potion;

public class PotionEffectEntryController extends SelectionEntryController<PotionEffectEntryModel, PotionEffectEntryView> {
    public PotionEffectEntryController(PotionEffectEntryModel model, PotionEffectEntryView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        updateAmplifierView();
        updateDurationView();
        view.getAmbientBox().checkedProperty().bindBidirectional(model.ambientProperty());
        view.getShowParticlesBox().checkedProperty().bindBidirectional(model.showParticlesProperty());
        view.getShowIconBox().checkedProperty().bindBidirectional(model.showIconProperty());
        view.getAmplifierField().textProperty().addListener(value -> {
            if (view.getAmplifierField().isValid()) {
                model.setAmplifier(Integer.parseInt(value));
            }
        });
        model.amplifierProperty().addListener(this::updateAmplifierView);
        view.getDurationField().textProperty().addListener(value -> {
            if (view.getDurationField().isValid()) {
                model.setDuration(Integer.parseInt(value));
            }
        });
        model.durationProperty().addListener(this::updateDurationView);
        // 1.12.2 stores effect IDs as unsigned bytes and amplifiers as signed bytes.
        view.getAmplifierField().setValidator(Predicates.range(0, 128));
        view.getTextField().setValidator(Predicates.range(0, 256).or(id -> Potion.getPotionFromResourceLocation(id) != null));
        model.validProperty().bind(view.getAmplifierField().validProperty().and(view.getDurationField().validProperty())
                .and(view.getTextField().validProperty()));
    }

    private void updateAmplifierView() {
        view.getAmplifierField().setText(Integer.toString(model.getAmplifier()));
    }

    private void updateDurationView() {
        view.getDurationField().setText(Integer.toString(model.getDuration()));
    }
}
