package com.github.franckyi.ibeeditor.client.screen.view.selection;

import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.TextField;
import com.github.franckyi.guapi.base.node.LabelImpl;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.mvc.ListSelectionElementMVC;
import com.github.franckyi.ibeeditor.client.screen.view.ScreenView;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class ListSelectionScreenView extends ScreenView {
    public static final ModOption ALL_MODS = new ModOption("", ModTexts.ALL_MODS, null);
    private final boolean separateByNamespace;
    private ListView<ListSelectionElementModel> listView;
    private ListView<ListSelectionElementModel> secondListView;
    private ListView<ModOption> modListView;
    private final Map<Path, Optional<Icon>> icons = new HashMap<>();
    private TextField searchField;

    public ListSelectionScreenView(boolean separateByNamespace) {
        this.separateByNamespace = separateByNamespace;
    }

    @Override
    protected Node createEditor() {
        Node content = vBox(center -> {
            center.add(searchField = textField().placeholder(ModTexts.SEARCH));
            center.add(hBox(lists -> {
                lists.add(listView = createListView(), 3);
                lists.add(secondListView = createListView(), 3);
                if (separateByNamespace) {
                    modListView = listView(ModOption.class, 24).renderer(this::createModRow).padding(5).childrenFocusable();
                    lists.add(modListView, 2);
                }
                lists.spacing(5).fillHeight();
            }), 1);
            center.spacing(5).fillWidth();
        });
        if (separateByNamespace) {
            content.sceneProperty().addListener(scene -> {
                if (scene != null) scene.onHide(ignored -> {
                    var textures = Minecraft.getInstance().getTextureManager();
                    icons.values().forEach(icon -> icon.ifPresent(value -> textures.release(value.texture())));
                    icons.clear();
                });
            });
            return content;
        }
        return hBox(editor -> {
            editor.add(vBox(), 1);
            editor.add(content, 4);
            editor.add(vBox(), 1);
            editor.spacing(10).fillHeight();
        });
    }

    private ListView<ListSelectionElementModel> createListView() {
        return listView(ListSelectionElementModel.class, 25)
                .itemHeightProvider(item -> item.getType() == ListSelectionElementModel.Type.ENCHANTMENT ? 36 : 25)
                .renderer(item -> mvc(ListSelectionElementMVC.INSTANCE, item))
                .padding(5).childrenFocusable();
    }

    private Node createModRow(ModOption option) {
        return new LabelImpl(option.name()) {
            @Override
            public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
                Minecraft client = Minecraft.getInstance();
                int x = getLeft() + 6;
                if (option.logo() != null) {
                    var icon = icons.computeIfAbsent(option.logo(), Icon::load);
                    if (icon.isPresent()) {
                        Icon image = icon.get();
                        graphics.blitInscribed(image.texture(), x, getY() + (getHeight() - 16) / 2,
                                16, 16, image.width(), image.height());
                        x += 20;
                    }
                }
                int width = getRight() - x - 5;
                var font = client.font;
                String name = option.name().getString();
                if (font.width(name) > width) {
                    if (inBounds(mouseX, mouseY) && modListView.inBounds(mouseX, mouseY)) {
                        client.screen.setTooltipForNextRenderPass(option.name());
                    }
                    if (width < font.width("…")) return;
                    name = font.plainSubstrByWidth(name, width - font.width("…")) + "…";
                }
                graphics.drawString(font, name, x, getY() + (getHeight() - font.lineHeight) / 2, 0xffffff);
            }
        };
    }

    private record Icon(ResourceLocation texture, int width, int height) {
        static Optional<Icon> load(Path path) {
            try (var stream = Files.newInputStream(path)) {
                NativeImage image = NativeImage.read(stream);
                var texture = Minecraft.getInstance().getTextureManager().register("ibeeditor_mod", new DynamicTexture(image));
                return Optional.of(new Icon(texture, image.getWidth(), image.getHeight()));
            } catch (IOException ignored) {
                // A missing or unreadable logo still leaves a selectable name.
                return Optional.empty();
            }
        }
    }

    public record ModOption(String namespace, Component name, Path logo) {
        public static ModOption fromNamespace(String namespace) {
            return ModList.get().getModContainerById(namespace).map(container -> {
                var info = container.getModInfo();
                Path logo = info.getLogoFile().map(file -> info.getOwningFile().getFile().findResource(file)).orElse(null);
                return new ModOption(namespace, text(info.getDisplayName()), logo);
            }).orElseGet(() -> new ModOption(namespace, text(namespace), null));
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
