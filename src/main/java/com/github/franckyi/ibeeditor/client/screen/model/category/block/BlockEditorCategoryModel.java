package com.github.franckyi.ibeeditor.client.screen.model.category.block;

import com.github.franckyi.ibeeditor.client.context.BlockEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.BlockEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.EditorCategoryModel;
import net.minecraft.nbt.NBTTagCompound;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.properties.IProperty;

public abstract class BlockEditorCategoryModel extends EditorCategoryModel {
    public BlockEditorCategoryModel(Component name, BlockEditorModel editor) {
        super(name, editor);
    }

    @Override
    public BlockEditorContext getContext() {
        return (BlockEditorContext) super.getContext();
    }

    protected <T extends Comparable<T>> void updateState(IProperty<T> property, T value) {
        getContext().updateBlockState(property, value);
    }

    protected IBlockState getBlockState() {
        return getContext().getBlockState();
    }

    protected NBTTagCompound getData() {
        return getContext().getTag();
    }
}
