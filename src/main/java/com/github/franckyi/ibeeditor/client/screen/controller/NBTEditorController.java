package com.github.franckyi.ibeeditor.client.screen.controller;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.franckyi.ibeeditor.client.screen.model.NBTEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.NBTTagModel;
import com.github.franckyi.ibeeditor.client.screen.view.NBTEditorView;
import com.github.franckyi.ibeeditor.common.EditorType;
import net.minecraft.nbt.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NBTEditorController extends AbstractController<NBTEditorModel, NBTEditorView> implements EditorController<NBTEditorModel, NBTEditorView> {
    public NBTEditorController(NBTEditorModel model, NBTEditorView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        EditorController.super.bind();
        view.addOpenEditorButton(() -> model.changeEditor(EditorType.STANDARD));
        view.addOpenSNBTEditorButton(() -> model.changeEditor(EditorType.SNBT));
        view.getTagTree().rootItemProperty().bind(model.rootTagProperty());
        view.getTagTree().focusedElementProperty().addListener(this::updateEnabledButtons);
        view.setOnButtonClick(this::onButtonClick);
        view.getDoneButton().onAction(model::update);
        view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
    }

    private void onButtonClick(NBTEditorView.ButtonType target) {
        NBTTagModel tag = view.getTagTree().getFocusedElement();
        NBTTagModel parent = tag.getParent();
        switch (target) {
            case BYTE:
            case SHORT:
            case INT:
            case LONG:
            case FLOAT:
            case DOUBLE:
            case BYTE_ARRAY:
            case STRING:
            case LIST:
            case COMPOUND:
            case INT_ARRAY:
            case LONG_ARRAY:
                addChildTag(tag, createEmptyTag(target.getType()));
                break;
            case MOVE_UP:
                int index0 = parent.getChildren().indexOf(tag);
                Collections.swap(parent.getChildren(), index0, index0 - 1);
                updateEnabledButtons(tag);
                break;
            case MOVE_DOWN:
                int index1 = parent.getChildren().indexOf(tag);
                Collections.swap(parent.getChildren(), index1, index1 + 1);
                updateEnabledButtons(tag);
                break;
            case ADD:
                switch (tag.getTagType()) {
                    case (byte) 7:
                        addChildTag(tag, (byte) 1, "0");
                        break;
                    case (byte) 11:
                        addChildTag(tag, (byte) 3, "0");
                        break;
                    case (byte) 12:
                        addChildTag(tag, (byte) 4, "0");
                        break;
                    case (byte) 9:
                        if (!tag.getChildren().isEmpty()) {
                            addChildTag(tag, createEmptyTag(tag.getChildren().get(0).getTagType()));
                        }
                        break;
                }
                break;
            case CUT:
                model.setClipboardTag(tag);
            case DELETE:
                parent.getChildren().remove(tag);
                view.getTagTree().setFocusedElement(null);
                break;
            case COPY:
                model.setClipboardTag(tag.createClipboardTag());
                updateEnabledButtons(tag);
                break;
            case PASTE:
                NBTTagModel clipboardTag = model.getClipboardTag();
                if (clipboardTag.canBuild()) {
                    addChildTag(tag, clipboardTag.build(), clipboardTag.getName());
                } else {
                    addChildTag(tag, clipboardTag.getTagType(), clipboardTag.getValue());
                }
                break;
        }
    }

    private void updateEnabledButtons(NBTTagModel newVal) {
        view.getAddTagButton().setActive(false);
        List<NBTEditorView.ButtonType> buttons = new ArrayList<>();
        NBTTagModel clipboardTag = model.getClipboardTag();
        if (newVal != null) {
            switch (newVal.getTagType()) {
                case (byte) 10:
                    buttons.add(NBTEditorView.ButtonType.ADD);
                    if (clipboardTag != null && clipboardTag.canBuild()) {
                        buttons.add(NBTEditorView.ButtonType.PASTE);
                    }
                    break;
                case (byte) 7:
                    if (clipboardTag != null && !clipboardTag.canBuild() && clipboardTag.getTagType() == (byte) 1) {
                        buttons.add(NBTEditorView.ButtonType.PASTE);
                    }
                    buttons.add(NBTEditorView.ButtonType.ADD);
                    break;
                case (byte) 11:
                    if (clipboardTag != null && !clipboardTag.canBuild() && clipboardTag.getTagType() == (byte) 3) {
                        buttons.add(NBTEditorView.ButtonType.PASTE);
                    }
                    buttons.add(NBTEditorView.ButtonType.ADD);
                    break;
                case (byte) 12:
                    if (clipboardTag != null && !clipboardTag.canBuild() && clipboardTag.getTagType() == (byte) 4) {
                        buttons.add(NBTEditorView.ButtonType.PASTE);
                    }
                    buttons.add(NBTEditorView.ButtonType.ADD);
                    break;
                case (byte) 9:
                    if (newVal.getChildren().isEmpty()) {
                        buttons.add(NBTEditorView.ButtonType.ADD);
                        if (clipboardTag != null && clipboardTag.canBuild()) {
                            buttons.add(NBTEditorView.ButtonType.PASTE);
                        }
                    } else {
                        buttons.add(NBTEditorView.ButtonType.ADD);
                        if (clipboardTag != null && clipboardTag.canBuild() && clipboardTag.getTagType() == newVal.getChildren().get(0).getTagType()) {
                            buttons.add(NBTEditorView.ButtonType.PASTE);
                        }
                    }
            }
            if (newVal.getParent() != null) {
                NBTTagModel parent = newVal.getParent();
                if (parent.getChildren().indexOf(newVal) != 0) {
                    buttons.add(NBTEditorView.ButtonType.MOVE_UP);
                }
                if (parent.getChildren().indexOf(newVal) != parent.getChildren().size() - 1) {
                    buttons.add(NBTEditorView.ButtonType.MOVE_DOWN);
                }
                buttons.add(NBTEditorView.ButtonType.DELETE);
                buttons.add(NBTEditorView.ButtonType.CUT);
            }
            buttons.add(NBTEditorView.ButtonType.COPY);
        }
        view.getEnabledButtons().setAll(buttons);
    }

    private void addChildTag(NBTTagModel parent, NBTBase newTag) {
        addChildTag(parent, newTag, "");
    }

    private void addChildTag(NBTTagModel parent, NBTBase newTag, String name) {
        addChildTag(parent, new NBTTagModel(newTag, parent, parent.getTagType() != (byte) 9 ? name : null, null));
    }

    private void addChildTag(NBTTagModel parent, byte target, String value) {
        addChildTag(parent, new NBTTagModel(target, parent, value));
    }

    private void addChildTag(NBTTagModel parent, NBTTagModel tag) {
        parent.getChildren().add(tag);
        parent.setExpanded(true);
        view.getTagTree().setScrollTo(tag);
        view.getTagTree().setFocusedElement(tag);
    }

    private NBTBase createEmptyTag(byte type) {
        switch (type) {
            case (byte) 1: return new NBTTagByte((byte) 0);
            case (byte) 2: return new NBTTagShort((short) 0);
            case (byte) 3: return new NBTTagInt(0);
            case (byte) 4: return new NBTTagLong(0);
            case (byte) 5: return new NBTTagFloat(0);
            case (byte) 6: return new NBTTagDouble(0);
            case (byte) 7: return new NBTTagByteArray(new byte[0]);
            case (byte) 8: return new NBTTagString("");
            case (byte) 9: return new NBTTagList();
            case (byte) 10: return new NBTTagCompound();
            case (byte) 11: return new NBTTagIntArray(new int[0]);
            case (byte) 12: return new NBTTagLongArray(new long[0]);
            default: return null;
        }
    }
}
