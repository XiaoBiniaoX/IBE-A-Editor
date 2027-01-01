package com.github.franckyi.ibeeditor.client.screen.model.entry.vault;

import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableObjectValue;
import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.client.screen.model.category.vault.VaultEntityCategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;

public class VaultEntityEntryModel extends EntryModel {
    private final ObjectProperty<NBTTagCompound> tagProperty;
    private final ObservableObjectValue<Entity> entityProperty;

    public VaultEntityEntryModel(VaultEntityCategoryModel parent, NBTTagCompound tag) {
        super(parent);
        tagProperty = ObjectProperty.create(tag);
        entityProperty = tagProperty.map(tag1 -> tag1.hasKey("id") ? EntityList.createEntityFromNBT(tag1.copy(), Minecraft.getMinecraft().world) : null);
    }

    public NBTTagCompound getData() {
        return tagProperty().getValue();
    }

    public ObjectProperty<NBTTagCompound> tagProperty() {
        return tagProperty;
    }

    public void setData(NBTTagCompound value) {
        tagProperty().setValue(value);
    }

    public Entity getEntity() {
        return entityProperty().getValue();
    }

    public ObservableObjectValue<Entity> entityProperty() {
        return entityProperty;
    }

    @Override
    public void apply() {
        Vault.entities.add(getData());
    }

    @Override
    public Type getType() {
        return Type.VAULT_ENTITY;
    }
}
