package com.github.franckyi.ibeeditor.client.context;

import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;

import java.util.function.Consumer;

public class EntityEditorContext extends EditorContext<EntityEditorContext> {
    private final Entity entity;

    public EntityEditorContext(NBTTagCompound tag, Component errorTooltip, boolean canSaveToVault, Consumer<EntityEditorContext> action) {
        super(tag, errorTooltip, canSaveToVault, action);
        entity = tag.hasKey("id") ? EntityList.createEntityFromNBT(tag.copy(), Minecraft.getMinecraft().world) : null;
        if (entity == null) {
            this.canSaveToVault = false;
        }
    }

    public Entity getEntity() {
        return entity;
    }

    @Override
    public void saveToVault() {
        Vault.add(getTag(), ModTexts.ENTITY);
    }

    @Override
    public Component getTargetName() {
        return ModTexts.ENTITY;
    }

    @Override
    public String getCommandName() {
        return "/summon";
    }

    @Override
    protected String getCommand() {
        return String.format("/summon %s ~ ~ ~ %s", getTag().getString("id"), getSimpleTag());
    }

    private NBTTagCompound getSimpleTag() {
        NBTTagCompound tag = getTag().copy();
        tag.removeTag("UUIDMost");
        tag.removeTag("UUIDLeast");
        tag.removeTag("id");
        tag.removeTag("Pos");
        tag.removeTag("Rotation");
        return tag;
    }
}
