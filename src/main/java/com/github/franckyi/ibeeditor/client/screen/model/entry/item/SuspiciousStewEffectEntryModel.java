package com.github.franckyi.ibeeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.ibeeditor.client.ClientCache;
import com.github.franckyi.ibeeditor.client.screen.model.category.CategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.SelectionEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

public class SuspiciousStewEffectEntryModel extends SelectionEntryModel {
    private final IntegerProperty durationProperty;
    private final EffectConsumer callback;

    public SuspiciousStewEffectEntryModel(CategoryModel category, String id, int duration, EffectConsumer callback) {
        super(category, null, id, s -> {
        });
        durationProperty = IntegerProperty.create(duration);
        this.callback = callback;
    }

    public int getDuration() {
        return durationProperty().getValue();
    }

    public IntegerProperty durationProperty() {
        return durationProperty;
    }

    public void setDuration(int value) {
        durationProperty().setValue(value);
    }

    @Override
    public void apply() {
        callback.consume(getValue(), getDuration());
    }

    @Override
    public Type getType() {
        return Type.SUSPICIOUS_STEW_EFFECT;
    }

    @Override
    public List<String> getSuggestions() {
        return ClientCache.getEffectSuggestions();
    }

    @Override
    public MutableComponent getSelectionScreenTitle() {
        return ModTexts.EFFECTS;
    }

    @Override
    public List<? extends ListSelectionElementModel> getSelectionItems() {
        return ClientCache.getEffectSelectionItems();
    }

    @Override
    public boolean separateSelectionByNamespace() {
        return true;
    }

    @FunctionalInterface
    public interface EffectConsumer {
        void consume(String id, int duration);
    }
}
