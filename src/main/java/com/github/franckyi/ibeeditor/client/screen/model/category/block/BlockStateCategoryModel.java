package com.github.franckyi.ibeeditor.client.screen.model.category.block;

import com.github.franckyi.ibeeditor.client.screen.model.BlockEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EnumEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.properties.IProperty;
import org.apache.commons.lang3.StringUtils;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class BlockStateCategoryModel extends BlockEditorCategoryModel {
    public BlockStateCategoryModel(BlockEditorModel editor) {
        super(ModTexts.BLOCK_STATE, editor);
    }

    @Override
    protected void setupEntries() {
        for (IProperty<?> property : getBlockState().getPropertyKeys()) {
            Component name = text(StringUtils.capitalize(property.getName().toLowerCase()));
            if (property instanceof PropertyBool) {
                PropertyBool booleanProperty = (PropertyBool) property;
                getEntries().add(new BooleanEntryModel(this, name,
                        getBlockState().getValue(booleanProperty), value -> updateState(booleanProperty, value)));
            } else if (property instanceof PropertyInteger) {
                PropertyInteger integerProperty = (PropertyInteger) property;
                getEntries().add(new IntegerEntryModel(this, name,
                        getBlockState().getValue(integerProperty), value -> updateState(integerProperty, value),
                        integerProperty.getAllowedValues()::contains));
            } else {
                addEnumProperty(name, property);
            }
        }
    }

    private <E extends Comparable<E>> void addEnumProperty(Component text, IProperty<E> property) {
        getEntries().add(new EnumEntryModel<>(this, text, property.getAllowedValues(),
                getBlockState().getValue(property), value -> updateState(property, value)));
    }
}
