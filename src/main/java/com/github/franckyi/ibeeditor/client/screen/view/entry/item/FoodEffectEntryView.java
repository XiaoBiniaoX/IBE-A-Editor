package com.github.franckyi.ibeeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.node.CheckBox;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.api.util.Predicates;
import com.github.franckyi.ibeeditor.client.screen.view.entry.SelectionEntryView;
import com.github.franckyi.ibeeditor.common.EffectNbt;
import com.github.franckyi.ibeeditor.common.FoodNbt;
import com.github.franckyi.ibeeditor.common.ModTexts;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class FoodEffectEntryView extends SelectionEntryView {
    private TextField amplifierField;
    private TextField durationField;
    private TextField probabilityField;
    private CheckBox ambientBox;
    private CheckBox showParticlesBox;
    private CheckBox showIconBox;

    @Override
    public void build() {
        super.build();
        getTextField().setPlaceholder(ModTexts.EFFECT);
    }

    @Override
    protected Node createLabeledContent() {
        return vBox(root -> {
            root.add(super.createLabeledContent());
            root.add(hBox(bottom -> {
                bottom.add(amplifierField = textField().prefHeight(16)
                        .validator(Predicates.range(0, Integer.MAX_VALUE))
                        .tooltip(ModTexts.AMPLIFIER), 1);
                bottom.add(durationField = textField().prefHeight(16)
                        .validator(EffectNbt::isValidDurationInput)
                        .tooltip(ModTexts.DURATION), 1);
                bottom.add(probabilityField = textField().prefHeight(16)
                        .validator(FoodNbt::isValidProbabilityInput)
                        .tooltip(ModTexts.PROBABILITY), 1);
                bottom.add(hBox(boxes -> {
                    boxes.add(ambientBox = checkBox().tooltip(ModTexts.AMBIENT));
                    boxes.add(showParticlesBox = checkBox().tooltip(ModTexts.SHOW_PARTICLES));
                    boxes.add(showIconBox = checkBox().tooltip(ModTexts.SHOW_ICON));
                    boxes.spacing(5);
                }));
                bottom.spacing(5);
            }));
            root.spacing(5).fillWidth();
        });
    }

    public TextField getAmplifierField() {
        return amplifierField;
    }

    public TextField getDurationField() {
        return durationField;
    }

    public TextField getProbabilityField() {
        return probabilityField;
    }

    public CheckBox getAmbientBox() {
        return ambientBox;
    }

    public CheckBox getShowParticlesBox() {
        return showParticlesBox;
    }

    public CheckBox getShowIconBox() {
        return showIconBox;
    }
}
