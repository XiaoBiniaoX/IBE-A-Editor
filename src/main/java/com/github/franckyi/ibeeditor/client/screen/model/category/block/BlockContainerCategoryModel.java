package com.github.franckyi.ibeeditor.client.screen.model.category.block;

import com.github.franckyi.ibeeditor.client.EditorData;

import com.github.franckyi.ibeeditor.client.screen.model.BlockEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.StringEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class BlockContainerCategoryModel extends BlockEditorCategoryModel {
    public BlockContainerCategoryModel(BlockEditorModel editor) {
        super(ModTexts.CONTAINER, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new TextEntryModel(this, ModTexts.CUSTOM_NAME, getCustomName(), this::setCustomName),
                new StringEntryModel(this, ModTexts.LOCK_CODE, lockName(), this::setLockCode)
        );
    }

    private MutableComponent getCustomName() {
        return EditorData.text(getData().get("CustomName"));
    }

    private void setCustomName(MutableComponent value) {
        EditorData.writeText(getData(), "CustomName", value);
    }

    private String lockName() {
        var text = EditorData.text(getData().getCompoundOrEmpty("lock").getCompoundOrEmpty("components").get("minecraft:custom_name"));
        return text == null ? "" : text.getString();
    }

    private void setLockCode(String value) {
        if (value.equals(lockName())) return;
        var lock = getData().getCompoundOrEmpty("lock");
        var components = lock.getCompoundOrEmpty("components");
        EditorData.writeText(components, "minecraft:custom_name", net.minecraft.network.chat.Component.literal(value));
        if (components.isEmpty()) lock.remove("components"); else lock.put("components", components);
        if (lock.isEmpty()) getData().remove("lock"); else getData().put("lock", lock);
    }
}
