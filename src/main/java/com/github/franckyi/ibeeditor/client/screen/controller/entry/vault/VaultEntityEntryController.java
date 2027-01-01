package com.github.franckyi.ibeeditor.client.screen.controller.entry.vault;

import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.context.EntityEditorContext;
import com.github.franckyi.ibeeditor.client.screen.controller.entry.EntryController;
import com.github.franckyi.ibeeditor.client.screen.model.entry.vault.VaultEntityEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.vault.VaultEntityEntryView;
import com.github.franckyi.ibeeditor.common.EditorType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public class VaultEntityEntryController extends EntryController<VaultEntityEntryModel, VaultEntityEntryView> {
    public VaultEntityEntryController(VaultEntityEntryModel model, VaultEntityEntryView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        view.getImageView().setTextureId(getEntityIconTexture());
        view.getLabel().labelProperty().bind(model.entityProperty().map(e -> e == null ? net.minecraft.network.chat.Component.literal(model.getData().getStringOr("id", "?")) : e.getName()));
        view.getButtonBox().getChildren().remove(view.getResetButton());
        view.getOpenEditorButton().onAction(() -> openEditor(EditorType.STANDARD));
        view.getOpenNBTEditorButton().onAction(() -> openEditor(EditorType.NBT));
        view.getOpenSNBTEditorButton().onAction(() -> openEditor(EditorType.SNBT));
    }

    private void openEditor(EditorType editorType) {
        ModScreenHandler.openEditor(editorType, new EntityEditorContext(model.getData(),
                null, false, context -> model.setData(context.getTag())));
    }

    private Identifier getEntityIconTexture() {
        var id = Identifier.tryParse(model.getData().getStringOr("id", "minecraft:pig"));
        var resources = Minecraft.getInstance().getResourceManager();
        if (id != null) {
            String name = id.getPath();
            for (String path : java.util.List.of(name + "/" + name, name)) {
                var icon = Identifier.fromNamespaceAndPath("ibeeditor", "textures/entity_icon/" + path + ".png");
                if (resources.getResource(icon).isPresent()) return icon;
            }
        }
        return Identifier.parse("ibeeditor:textures/entity_icon/unknown.png");
    }
}
