package com.github.franckyi.ibeeditor.client.screen.mvc;

import com.github.franckyi.guapi.api.mvc.MVC;
import com.github.franckyi.guapi.api.util.Predicates;
import com.github.franckyi.ibeeditor.client.ModTextures;
import com.github.franckyi.ibeeditor.client.screen.controller.NBTTagController;
import com.github.franckyi.ibeeditor.client.screen.model.NBTTagModel;
import com.github.franckyi.ibeeditor.client.screen.view.NBTTagView;
import com.github.franckyi.ibeeditor.common.ModTexts.Nbt;

public final class NBTTagMVC implements MVC<NBTTagModel, NBTTagView, NBTTagController> {
    public static final NBTTagMVC INSTANCE = new NBTTagMVC();

    private NBTTagMVC() {
    }

    @Override
    public NBTTagView setup(NBTTagModel model) {
        return MVC.createViewAndBind(model, () -> createView(model.getTagType()), NBTTagController::new);
    }

    private NBTTagView createView(byte tagType) {
        switch (tagType) {
            case (byte) 1: return new NBTTagView(ModTextures.BYTE_TAG, Nbt.BYTE, Predicates.IS_BYTE);
            case (byte) 2: return new NBTTagView(ModTextures.SHORT_TAG, Nbt.SHORT, Predicates.IS_SHORT);
            case (byte) 3: return new NBTTagView(ModTextures.INT_TAG, Nbt.INT, Predicates.IS_INT);
            case (byte) 4: return new NBTTagView(ModTextures.LONG_TAG, Nbt.LONG, Predicates.IS_LONG);
            case (byte) 5: return new NBTTagView(ModTextures.FLOAT_TAG, Nbt.FLOAT, Predicates.IS_FLOAT);
            case (byte) 6: return new NBTTagView(ModTextures.DOUBLE_TAG, Nbt.DOUBLE, Predicates.IS_DOUBLE);
            case (byte) 7: return new NBTTagView(ModTextures.BYTE_ARRAY_TAG, Nbt.BYTE_ARRAY);
            case (byte) 8: return new NBTTagView(ModTextures.STRING_TAG, Nbt.STRING);
            case (byte) 9: return new NBTTagView(ModTextures.LIST_TAG, Nbt.LIST);
            case (byte) 10: return new NBTTagView(ModTextures.COMPOUND_TAG, Nbt.COMPOUND);
            case (byte) 11: return new NBTTagView(ModTextures.INT_ARRAY_TAG, Nbt.INT_ARRAY);
            case (byte) 12: return new NBTTagView(ModTextures.LONG_ARRAY_TAG, Nbt.LONG_ARRAY);
            default: return null;
        }
    }
}
