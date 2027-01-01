package com.github.franckyi.ibeeditor.client.screen.controller;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.franckyi.ibeeditor.client.screen.model.SNBTEditorModel;
import com.github.franckyi.ibeeditor.client.screen.view.SNBTEditorView;
import com.github.franckyi.ibeeditor.common.EditorType;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.JsonToNBT;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class SNBTEditorController extends AbstractController<SNBTEditorModel, SNBTEditorView> implements EditorController<SNBTEditorModel, SNBTEditorView> {

    private static final Logger LOGGER = LogManager.getLogger();

    public SNBTEditorController(SNBTEditorModel model, SNBTEditorView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        EditorController.super.bind();
        view.addOpenEditorButton(() -> model.changeEditor(EditorType.STANDARD));
        view.addOpenNBTEditorButton(() -> model.changeEditor(EditorType.NBT));
        view.getTextArea().textProperty().bindBidirectional(model.valueProperty());
        view.getTextArea().setValidator(s -> {
            try {
                return JsonToNBT.getTagFromJson(s) != null;
            } catch (NBTException e) {
                return false;
            }
        });
        view.getFormatButton().disableProperty().bind(view.getTextArea().validProperty().not());
        view.getFormatButton().onAction(this::format);
        view.getDoneButton().onAction(model::update);
        view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
    }

    private void format() {
        try {
            model.setValue(formatTag(JsonToNBT.getTagFromJson(view.getTextArea().getText()), ""));
        } catch (NBTException e) {
            LOGGER.error("Could not parse NBT tag", e);
        }
    }
    private String formatTag(net.minecraft.nbt.NBTBase tag, String indent) {
        if (!(tag instanceof net.minecraft.nbt.NBTTagCompound || tag instanceof net.minecraft.nbt.NBTTagList) || tag.isEmpty()) return tag.toString();
        String next = indent + "  ";
        boolean list = tag instanceof net.minecraft.nbt.NBTTagList;
        java.util.StringJoiner lines = new java.util.StringJoiner(",\n" + next, (list ? "[" : "{") + "\n" + next, "\n" + indent + (list ? "]" : "}"));
        if (list) {
            for (net.minecraft.nbt.NBTBase child : (net.minecraft.nbt.NBTTagList) tag) lines.add(formatTag(child, next));
        } else {
            net.minecraft.nbt.NBTTagCompound compound = (net.minecraft.nbt.NBTTagCompound) tag;
            for (String key : compound.getKeySet()) lines.add(new net.minecraft.nbt.NBTTagString(key) + ": " + formatTag(compound.getTag(key), next));
        }
        return lines.toString();
    }
}
