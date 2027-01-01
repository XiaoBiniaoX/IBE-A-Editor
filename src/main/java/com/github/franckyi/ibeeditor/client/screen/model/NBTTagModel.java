package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableList;
import com.github.franckyi.databindings.api.StringProperty;
import com.github.franckyi.guapi.api.mvc.Model;
import com.github.franckyi.guapi.api.node.TreeView;
import net.minecraft.nbt.*;


public class NBTTagModel implements TreeView.TreeItem<NBTTagModel>, Model {
    private final ObservableList<NBTTagModel> children = ObservableList.create();
    private final BooleanProperty expandedProperty = BooleanProperty.create();
    private final ObjectProperty<NBTTagModel> parentProperty;
    private final BooleanProperty childrenChangedProperty = BooleanProperty.create();
    private final StringProperty nameProperty;
    private final StringProperty valueProperty;
    private final BooleanProperty validProperty = BooleanProperty.create();
    protected final NBTBase tag;
    protected byte forcedTagType;

    public NBTTagModel(NBTBase tag) {
        this(tag, null, null, null);
        setExpanded(true);
    }

    public NBTTagModel(byte forcedTagType, NBTTagModel parent, String value) {
        this(null, parent, null, value);
        this.forcedTagType = forcedTagType;
    }

    public NBTTagModel(NBTBase tag, NBTTagModel parent, String name, String value) {
        this.tag = tag;
        parentProperty = ObjectProperty.create(parent);
        nameProperty = StringProperty.create(name);
        valueProperty = StringProperty.create(value);
        if (tag != null) {
            switch (tag.getId()) {
                case 10:
                    NBTTagCompound compound = (NBTTagCompound) tag;
                    for (String key : compound.getKeySet()) children.add(new NBTTagModel(compound.getTag(key), this, key, null));
                    break;
                case 9:
                    for (NBTBase child : (NBTTagList) tag) children.add(new NBTTagModel(child, this, null, null));
                    break;
                case 7:
                    for (byte b : ((NBTTagByteArray) tag).getByteArray()) children.add(new NBTTagModel((byte)1, this, Byte.toString(b)));
                    break;
                case 11:
                    for (int i : ((NBTTagIntArray) tag).getIntArray()) children.add(new NBTTagModel((byte)3, this, Integer.toString(i)));
                    break;
                case 12:
                    long[] longs = net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(NBTTagLongArray.class, (NBTTagLongArray) tag, 0);
                    for (long l : longs) children.add(new NBTTagModel((byte)4, this, Long.toString(l)));
                    break;
                case 8: setValue(((NBTTagString) tag).getString()); break;
                default: setValue(tag.toString().replaceFirst("[bBsSlLfFdD]$", ""));
            }
        }
        getChildren().addListener(() -> getRoot().setChildrenChanged(true));
        validProperty().bind(getChildren().allMatch(NBTTagModel::isValid, NBTTagModel::validProperty));
    }

    @Override
    public ObservableList<NBTTagModel> getChildren() {
        return children;
    }

    @Override
    public BooleanProperty expandedProperty() {
        return expandedProperty;
    }

    @Override
    public ObjectProperty<NBTTagModel> parentProperty() {
        return parentProperty;
    }

    @Override
    public BooleanProperty childrenChangedProperty() {
        return childrenChangedProperty;
    }

    public String getName() {
        return nameProperty().getValue();
    }

    public StringProperty nameProperty() {
        return nameProperty;
    }

    public void setName(String value) {
        nameProperty().setValue(value);
    }

    public String getValue() {
        return valueProperty().getValue();
    }

    public StringProperty valueProperty() {
        return valueProperty;
    }

    public void setValue(String value) {
        valueProperty().setValue(value);
    }

    public boolean isValid() {
        return validProperty().getValue();
    }

    public BooleanProperty validProperty() {
        return validProperty;
    }

    public void setValid(boolean value) {
        validProperty().setValue(value);
    }

    public byte getTagType() {
        return tag != null ? tag.getId() : forcedTagType;
    }

    public boolean canBuild() {
        return tag != null;
    }

    public NBTBase build() {
        switch (getTagType()) {
            case 1: return new NBTTagByte(Byte.parseByte(getValue()));
            case 2: return new NBTTagShort(Short.parseShort(getValue()));
            case 3: return new NBTTagInt(Integer.parseInt(getValue()));
            case 4: return new NBTTagLong(Long.parseLong(getValue()));
            case 5: return new NBTTagFloat(Float.parseFloat(getValue()));
            case 6: return new NBTTagDouble(Double.parseDouble(getValue()));
            case 7:
                byte[] bytes = new byte[children.size()];
                for (int i = 0; i < bytes.length; i++) bytes[i] = Byte.parseByte(children.get(i).getValue());
                return new NBTTagByteArray(bytes);
            case 8: return new NBTTagString(getValue());
            case 9:
                NBTTagList list = new NBTTagList();
                children.forEach(child -> list.appendTag(child.build()));
                return list;
            case 10:
                NBTTagCompound compound = new NBTTagCompound();
                children.forEach(child -> compound.setTag(child.getName(), child.build()));
                return compound;
            case 11: return new NBTTagIntArray(children.stream().mapToInt(child -> Integer.parseInt(child.getValue())).toArray());
            case 12: return new NBTTagLongArray(children.stream().mapToLong(child -> Long.parseLong(child.getValue())).toArray());
            default: throw new IllegalArgumentException("Unknown tag type " + getTagType());
        }
    }

    public NBTTagModel createClipboardTag() {
        return canBuild() ? new NBTTagModel(build(), null, getName(), getValue()) : new NBTTagModel(getTagType(), null, getValue());
    }
}
