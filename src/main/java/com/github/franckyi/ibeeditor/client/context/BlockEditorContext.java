package com.github.franckyi.ibeeditor.client.context;

import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.NBTTagCompound;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.properties.IProperty;

import java.util.function.Consumer;

public class BlockEditorContext extends EditorContext<BlockEditorContext> {
    private IBlockState blockState;
    private final TileEntity blockEntity;

    public BlockEditorContext(IBlockState blockState, NBTTagCompound tag, Component errorTooltip, Consumer<BlockEditorContext> action) {
        super(tag, errorTooltip, false, action);
        this.blockState = blockState;
        this.blockEntity = tag == null ? null : TileEntity.create(net.minecraft.client.Minecraft.getMinecraft().world, tag.copy());
    }

    public IBlockState getBlockState() {
        return blockState;
    }

    public <T extends Comparable<T>> void updateBlockState(IProperty<T> property, T value) {
        blockState = blockState.withProperty(property, value);
    }

    public TileEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public Component getTargetName() {
        return ModTexts.BLOCK;
    }

    @Override
    public String getCommandName() {
        return "/setblock";
    }

    @Override
    protected String getCommand() {
        return "/setblock ~ ~ ~ " + blockState.getBlock().getRegistryName() + " " + blockState.getBlock().getMetaFromState(blockState) + " replace " + (getTag() == null ? "" : getTag());
    }
}
