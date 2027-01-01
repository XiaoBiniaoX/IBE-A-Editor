package com.github.franckyi.ibeeditor.client.screen.model.category.entity;

import com.github.franckyi.ibeeditor.client.screen.model.EntityEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.FloatEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.guapi.api.Component;

public class EntityGeneralCategoryModel extends EntityCategoryModel {
    public EntityGeneralCategoryModel(EntityEditorModel model) {
        super(ModTexts.GENERAL, model);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new FloatEntryModel(this, ModTexts.HEALTH, getData().getFloat("Health"), f -> getData().setFloat("Health", f)),
                new TextEntryModel(this, ModTexts.CUSTOM_NAME, getCustomName(), this::setCustomName),
                new BooleanEntryModel(this, ModTexts.ALWAYS_SHOW_NAME, getData().getBoolean("CustomNameVisible"), b -> putBooleanOrRemove("CustomNameVisible", b)),
                new BooleanEntryModel(this, ModTexts.INVULNERABLE, getData().getBoolean("Invulnerable"), b -> getData().setBoolean("Invulnerable", b)),
                new BooleanEntryModel(this, ModTexts.SILENT, getData().getBoolean("Silent"), b -> putBooleanOrRemove("Silent", b)),
                new BooleanEntryModel(this, ModTexts.NO_GRAVITY, getData().getBoolean("NoGravity"), b -> putBooleanOrRemove("NoGravity", b)),
                new BooleanEntryModel(this, ModTexts.GLOWING, getData().getBoolean("Glowing"), b -> putBooleanOrRemove("Glowing", b)),
                new IntegerEntryModel(this, ModTexts.FIRE, getData().getShort("Fire"), s -> getData().setShort("Fire", s.shortValue()))
        );
    }

    private Component getCustomName() {
        String s = getData().getString("CustomName");
        return s.isEmpty() ? null : Component.parse(s);
    }

    private void setCustomName(Component value) {
        if (!value.getString().isEmpty()) {
            getData().setString("CustomName", value.formatted());
        } else if (getData().getString("CustomName").isEmpty()) {
            getData().removeTag("CustomName");
        } else {
            getData().setString("CustomName", "");
        }
    }

    private void putBooleanOrRemove(String tagName, boolean value) {
        if (value) {
            getData().setBoolean(tagName, true);
        } else {
            getData().removeTag(tagName);
        }
    }
}
