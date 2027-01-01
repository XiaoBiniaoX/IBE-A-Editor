package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntityEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

public class ItemSpawnEggCategoryModel extends ItemEditorCategoryModel {
    private final SpawnEggItem item;
    private CompoundTag spawnData;

    public ItemSpawnEggCategoryModel(ItemEditorModel editor, SpawnEggItem item) {
        super(ModTexts.SPAWN_EGG, editor);
        this.item = item;
        spawnData = getStack().getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY).copyTag();
    }

    @Override
    protected void setupEntries() {
        getEntries().add(
                new EntityEntryModel(this, EntityType.by(spawnData).orElse(item.getType(getStack())), spawnData, this::setEntity)
        );
    }

    private void setEntity(CompoundTag compoundTag) {
        this.spawnData = compoundTag;
    }

    @Override
    public void apply() {
        if (spawnData.isEmpty()) {
            getStack().remove(DataComponents.ENTITY_DATA);
        } else {
            getStack().set(DataComponents.ENTITY_DATA, CustomData.of(spawnData));
        }
        super.apply();
    }
}
