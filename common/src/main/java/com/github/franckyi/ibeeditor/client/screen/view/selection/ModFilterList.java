package com.github.franckyi.ibeeditor.client.screen.view.selection;

import com.github.franckyi.guapi.api.RenderHelper;
import com.github.franckyi.guapi.base.node.LabelImpl;
import com.github.franckyi.guapi.base.node.ListViewImpl;
import com.github.franckyi.ibeeditor.ClientPlatformUtil.ModInfo;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

final class ModFilterList extends ListViewImpl<ModInfo> {
    private final Map<ModInfo, CompletableFuture<Icon>> icons = new HashMap<>();

    ModFilterList() {
        super(24);
        padding(5).childrenFocusable().renderer(mod -> {
            var row = new LabelImpl(mod.name()) {
                @Override
                public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
                    int x = getX() + 2;
                    if (mod.logo() != null) {
                        Icon icon = icons.computeIfAbsent(mod, ModFilterList::loadIcon).getNow(null);
                        if (icon != null) {
                            int y = getY() + (getHeight() - icon.height()) / 2;
                            RenderHelper.drawTexture(graphics, icon.texture(), x, y, icon.width(), icon.height(),
                                    0, 0, icon.width(), icon.height());
                            x += 20;
                        }
                    }
                    var font = Minecraft.getInstance().font;
                    int width = getRight() - x - 2;
                    int y = getY() + (getHeight() - font.lineHeight) / 2;
                    if (font.width(getLabel()) <= width) {
                        graphics.drawString(font, getLabel(), x, y, 0xffffff);
                    } else if (width >= font.width("…")) {
                        String name = font.plainSubstrByWidth(getLabel().getString(), width - font.width("…"));
                        graphics.drawString(font, name + "…", x, y, 0xffffff);
                    }
                }
            };
            if (!mod.namespace().isEmpty()) {
                row.tooltip(mod.name(), Component.literal(mod.namespace()).withStyle(ChatFormatting.GRAY));
            }
            return row;
        });
        sceneProperty().addListener(scene -> {
            if (scene != null) scene.onHide(ignored -> {
                var textures = Minecraft.getInstance().getTextureManager();
                icons.values().forEach(future -> future.thenAccept(icon -> {
                    if (icon != null) textures.release(icon.texture());
                }));
                icons.clear();
            });
        });
    }

    private static CompletableFuture<Icon> loadIcon(ModInfo mod) {
        var minecraft = Minecraft.getInstance();
        return CompletableFuture.supplyAsync(() -> {
            try (var stream = mod.logo().get()) {
                return NativeImage.read(stream);
            } catch (IOException | IllegalArgumentException ignored) {
                return null; // A missing or invalid logo leaves the mod name usable.
            }
        }, Util.ioPool()).thenApplyAsync(image -> {
            if (image == null) return null;
            int longest = Math.max(image.getWidth(), image.getHeight());
            var texture = minecraft.getTextureManager().register("ibeeditor_mod", new DynamicTexture(image));
            return new Icon(texture, Math.max(1, 16 * image.getWidth() / longest),
                    Math.max(1, 16 * image.getHeight() / longest));
        }, minecraft);
    }

    private record Icon(ResourceLocation texture, int width, int height) {}
}
