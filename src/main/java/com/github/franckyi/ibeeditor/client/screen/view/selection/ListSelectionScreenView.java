package com.github.franckyi.ibeeditor.client.screen.view.selection;

import com.mojang.blaze3d.platform.NativeImage;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.base.node.LabelImpl;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.mvc.ListSelectionElementMVC;
import com.github.franckyi.ibeeditor.client.screen.view.ScreenView;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.modlist.DefaultModDisplayInfo;
import net.neoforged.neoforge.client.gui.modlist.ImageResource;
import net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class ListSelectionScreenView extends ScreenView {
    public static final ModOption ALL_MODS = new ModOption("", ModTexts.ALL_MODS, null);

    private final boolean dualColumn;
    private final boolean groupByNamespace;
    private ListView<ListSelectionElementModel> listView;
    private ListView<ListSelectionElementModel> secondListView;
    private ListView<ModOption> modListView;
    private final Map<String, Optional<Icon>> icons = new HashMap<>();
    private TextField searchField;

    public ListSelectionScreenView(boolean dualColumn, boolean groupByNamespace) {
        this.dualColumn = dualColumn;
        this.groupByNamespace = groupByNamespace;
    }

    @Override
    protected Node createEditor() {
        if (groupByNamespace) {
            modListView = listView(ModOption.class, 24).renderer(this::createModRow).padding(5).childrenFocusable();
            modListView.sceneProperty().addListener(scene -> {
                if (scene != null) scene.onHide(ignored -> {
                    var textures = Minecraft.getInstance().getTextureManager();
                    icons.values().forEach(icon -> icon.ifPresent(value -> textures.release(value.texture())));
                    icons.clear();
                });
            });
            return vBox(editor -> {
                editor.add(searchField = textField().placeholder(ModTexts.SEARCH));
                editor.add(hBox(lists -> {
                    lists.add(listView = createListView(), 3);
                    lists.add(secondListView = createListView(), 3);
                    lists.add(modListView, 2);
                    lists.spacing(5).fillHeight();
                }), 1);
                editor.spacing(5).fillWidth();
            });
        }
        return hBox(editor -> {
            editor.add(vBox(), 1);
            editor.add(vBox(center -> {
                center.add(searchField = textField().placeholder(ModTexts.SEARCH));
                center.add(hBox(lists -> {
                    lists.add(listView = createListView(), 1);
                    if (dualColumn) {
                        lists.add(secondListView = createListView(), 1);
                    }
                    lists.spacing(5).fillHeight();
                }), 1);
                center.spacing(5).fillWidth();
            }), 4);
            editor.add(vBox(), 1);
            editor.spacing(10).fillHeight();
        });
    }

    private ListView<ListSelectionElementModel> createListView() {
        return listView(ListSelectionElementModel.class, 25)
                .renderer(item -> mvc(ListSelectionElementMVC.INSTANCE, item))
                .padding(5).childrenFocusable();
    }

    private Node createModRow(ModOption option) {
        return new LabelImpl(option.name()) {
            @Override
            public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
                int x = getX() + 2;
                if (option.display() != null) {
                    var icon = icons.computeIfAbsent(option.namespace(), ignored -> loadIcon(option));
                    if (icon.isPresent()) {
                        Icon image = icon.get();
                        int y = getY() + (getHeight() - image.height()) / 2;
                        graphics.blit(image.texture(), x, y, x + image.width(), y + image.height(), 0, 1, 0, 1);
                        x += 20;
                    }
                }
                var font = Minecraft.getInstance().font;
                int width = getRight() - x - 2;
                int y = getY() + (getHeight() - font.lineHeight) / 2;
                if (width >= font.width(option.name())) {
                    graphics.text(font, option.name(), x, y, -1);
                } else {
                    int ellipsis = font.width("…");
                    if (width >= ellipsis) {
                        String shortName = font.plainSubstrByWidth(option.name().getString(), width - ellipsis);
                        graphics.text(font, shortName + "…", x, y, -1);
                    }
                    if (modListView.inBounds(mouseX, mouseY) && inBounds(mouseX, mouseY)) {
                        graphics.setTooltipForNextFrame(option.name(), mouseX, mouseY);
                    }
                }
            }
        };
    }

    private Optional<Icon> loadIcon(ModOption option) {
        Minecraft minecraft = Minecraft.getInstance();
        for (ImageResource resource : new ImageResource[]{option.display().icon(), option.display().banner()}) {
            if (resource == null) continue;
            var supplier = resource.get(minecraft.getResourceManager());
            if (supplier == null) continue;
            try (var stream = supplier.get()) {
                NativeImage image = NativeImage.read(stream);
                int width = image.getWidth(), height = image.getHeight();
                int longest = Math.max(width, height);
                Identifier texture = Identifier.fromNamespaceAndPath("ibeeditor", "mod_filter/" + option.namespace());
                minecraft.getTextureManager().register(texture, new DynamicTexture(texture::toString, image));
                return Optional.of(new Icon(texture, Math.max(1, 16 * width / longest), Math.max(1, 16 * height / longest)));
            } catch (IOException ignored) {
                // Try the banner next; the mod name remains usable without an image.
            }
        }
        return Optional.empty();
    }

    private record Icon(Identifier texture, int width, int height) {}

    public record ModOption(String namespace, Component name, ModDisplayInfo display) {
        public static ModOption fromNamespace(String namespace) {
            return ModList.get().getModContainerById(namespace)
                    .map(container -> container.getCustomExtension(ModDisplayInfo.class)
                            .orElseGet(() -> new DefaultModDisplayInfo(container)))
                    .map(display -> new ModOption(namespace, display.displayName(), display))
                    .orElseGet(() -> new ModOption(namespace, Component.literal(namespace), null));
        }
    }

    public ListView<ListSelectionElementModel> getListView() {
        return listView;
    }

    public ListView<ListSelectionElementModel> getSecondListView() {
        return secondListView;
    }

    public ListView<ModOption> getModListView() {
        return modListView;
    }

    public TextField getSearchField() {
        return searchField;
    }
}
