package com.github.franckyi.ibeeditor.client.screen.model.category.block;

import com.github.franckyi.ibeeditor.client.screen.model.BlockEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.StringEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.guapi.api.Component;

public class BlockContainerCategoryModel extends BlockEditorCategoryModel {
    public BlockContainerCategoryModel(BlockEditorModel editor) {
        super(ModTexts.CONTAINER, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new TextEntryModel(this, ModTexts.CUSTOM_NAME, getCustomName(), this::setCustomName),
                new StringEntryModel(this, ModTexts.LOCK_CODE, getData().getString("Lock"), this::setLockCode)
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

    private void setLockCode(String value) {
        if (value != null && !value.isEmpty()) {
            getData().setString("Lock", value);
        } else {
            getData().removeTag("Lock");
        }
    }
}
