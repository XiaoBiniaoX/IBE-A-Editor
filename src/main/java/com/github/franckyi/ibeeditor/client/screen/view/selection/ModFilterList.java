package com.github.franckyi.ibeeditor.client.screen.view.selection;

import com.github.franckyi.guapi.api.RenderHelper;
import com.github.franckyi.guapi.base.node.LabelImpl;
import com.github.franckyi.guapi.base.node.ListViewImpl;
import com.github.franckyi.ibeeditor.ClientPlatformUtil.ModInfo;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.Minecraft;
import com.github.franckyi.guapi.api.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import com.github.franckyi.guapi.api.Component;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

final class ModFilterList extends ListViewImpl<ModInfo> {
    private final Map<ModInfo, CompletableFuture<Icon>> icons = new HashMap<>();

    ModFilterList() {
        super(24);
        padding(5).childrenFocusable().renderer(mod -> {
            LabelImpl row = new LabelImpl(mod.name()) {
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
                    net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRenderer;
                    int width = getRight() - x - 2;
                    int y = getY() + (getHeight() - font.FONT_HEIGHT) / 2;
                    if (RenderHelper.getFontWidth(getLabel()) <= width) {
                        graphics.drawString(font, getLabel(), x, y, 0xffffff);
                    } else if (width >= font.getStringWidth("…")) {
                        String name = font.trimStringToWidth(getLabel().getString(), width - font.getStringWidth("…"));
                        graphics.drawString(font, name + "…", x, y, 0xffffff);
                    }
                }
            };
            if (!mod.namespace().isEmpty()) {
                row.tooltip(mod.name(), Component.literal(mod.namespace()).withStyle(TextFormatting.GRAY));
            }
            return row;
        });
        sceneProperty().addListener(scene -> {
            if (scene != null) scene.onHide(ignored -> {
                net.minecraft.client.renderer.texture.TextureManager textures = Minecraft.getMinecraft().getTextureManager();
                icons.values().forEach(future -> future.thenAccept(icon -> {
                    if (icon != null) textures.deleteTexture(icon.texture());
                }));
                icons.clear();
            });
        });
    }

    private static CompletableFuture<Icon> loadIcon(ModInfo mod) {
        Minecraft minecraft = Minecraft.getMinecraft();
        return CompletableFuture.supplyAsync(() -> {
            try (java.io.InputStream stream = mod.logo().get()) {
                return javax.imageio.ImageIO.read(stream);
            } catch (IOException | IllegalArgumentException ignored) {
                return null; // A missing or invalid logo leaves the mod name usable.
            }
        }).thenApplyAsync(image -> {
            if (image == null) return null;
            int longest = Math.max(image.getWidth(), image.getHeight());
            ResourceLocation texture = minecraft.getTextureManager().getDynamicTextureLocation("ibeeditor_mod", new DynamicTexture(image));
            return new Icon(texture, Math.max(1, 16 * image.getWidth() / longest),
                    Math.max(1, 16 * image.getHeight() / longest));
        }, minecraft::addScheduledTask);
    }

    private static final class Icon {
        private final ResourceLocation texture;
        private final int width;
        private final int height;
        public Icon(ResourceLocation texture, int width, int height) {
            this.texture = texture;
            this.width = width;
            this.height = height;
        }
        public ResourceLocation texture() { return texture; }
        public int width() { return width; }
        public int height() { return height; }}
}
