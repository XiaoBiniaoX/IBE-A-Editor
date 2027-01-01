package com.github.franckyi.ibeeditor.client.screen.view.entry.item;

import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.ibeeditor.client.screen.view.entry.SelectionEntryView;
import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.common.ModTexts;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class SuspiciousStewEffectEntryView extends SelectionEntryView {
    private TextField durationField;

    @Override
    protected Node createLabeledContent() {
        return hBox(box -> {
            box.add(super.createLabeledContent(), 1);
            box.add(durationField = textField().prefSize(55, 16)
                    .validator(ClientUtil::isValidDurationInput)
                    .tooltip(ModTexts.DURATION));
            box.align(CENTER).spacing(2);
        });
    }

    public TextField getDurationField() {
        return durationField;
    }
}
