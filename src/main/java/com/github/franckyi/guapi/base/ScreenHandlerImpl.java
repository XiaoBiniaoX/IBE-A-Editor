package com.github.franckyi.guapi.base;

import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.ScreenHandler;
import com.github.franckyi.guapi.api.event.ScreenEvent;
import com.github.franckyi.guapi.api.node.Scene;
import com.github.franckyi.guapi.api.util.ScreenEventType;
import com.github.franckyi.guapi.base.event.*;
import net.minecraft.client.Minecraft;
import com.github.franckyi.guapi.api.GuiGraphics;
import net.minecraft.client.gui.GuiScreen;

import java.util.ArrayDeque;
import java.util.Deque;

public final class ScreenHandlerImpl implements ScreenHandler {
    public static final ScreenHandler INSTANCE = new ScreenHandlerImpl();
    private final Deque<Scene> scenes = new ArrayDeque<>();
    private final ObjectProperty<Scene> currentSceneProperty = ObjectProperty.create();
    private final IntegerProperty widthProperty = IntegerProperty.create();
    private final IntegerProperty heightProperty = IntegerProperty.create();
    private final GuiScreen screen = new GuapiScreen();
    private GuiScreen oldScreen;

    private ScreenHandlerImpl() {
        currentSceneProperty().addListener((oldVal, newVal) -> {
            if (newVal == null) {
                if (oldVal != null) {
                    oldVal.widthProperty().unbind();
                    oldVal.heightProperty().unbind();
                    oldVal.hide();
                }
                closeScreen();
            } else {
                if (oldVal == null) {
                    openScreen();
                } else {
                    oldVal.hide();
                }
                newVal.widthProperty().unbind();
                newVal.widthProperty().bind(widthProperty);
                newVal.heightProperty().unbind();
                newVal.heightProperty().bind(heightProperty);
                newVal.show();
            }
        });
    }

    @Override
    public void showScene(Scene scene) {
        checkScreen();
        scenes.push(scene);
        setCurrentScene(scene);
    }

    @Override
    public void replaceScene(Scene scene) {
        checkScreen();
        if (!scenes.isEmpty()) {
            scenes.pop();
        }
        showScene(scene);
    }

    @Override
    public void hideScene() {
        if (!scenes.isEmpty()) {
            scenes.pop();
            setCurrentScene(scenes.peek());
        }
    }

    @Override
    public GuiScreen getGuapiScreen() {
        return screen;
    }

    private void checkScreen() {
        if (Minecraft.getMinecraft().currentScreen != screen) {
            scenes.clear();
            setCurrentScene(null);
        }
    }

    public Scene getCurrentScene() {
        return currentSceneProperty().getValue();
    }

    private ObjectProperty<Scene> currentSceneProperty() {
        return currentSceneProperty;
    }

    private void setCurrentScene(Scene value) {
        currentSceneProperty().setValue(value);
    }

    private void openScreen() {
        oldScreen = Minecraft.getMinecraft().currentScreen;
        if (oldScreen instanceof net.minecraft.client.gui.inventory.GuiContainer) Minecraft.getMinecraft().currentScreen = null;
        Minecraft.getMinecraft().displayGuiScreen(screen);
    }

    private void closeScreen() {
        if (Minecraft.getMinecraft().currentScreen == screen) Minecraft.getMinecraft().displayGuiScreen(oldScreen);
        oldScreen = null;
    }

    private void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        try {
            getCurrentScene().render(guiGraphics, mouseX, mouseY, delta);
        } catch (Exception e) {
            Guapi.getExceptionHandler().handleRenderException(e, guiGraphics, mouseX, mouseY, delta, getCurrentScene());
            Guapi.getDefaultLogger().error(Guapi.LOG_MARKER, "Error while rendering GUAPI Scene", e);
            hideScene();
        }
    }

    private void tick() {
        if (currentSceneProperty().hasValue()) {
            try {
                getCurrentScene().tick();
            } catch (Exception e) {
                Guapi.getExceptionHandler().handleTickException(e, getCurrentScene());
                Guapi.getDefaultLogger().error(Guapi.LOG_MARKER, "Error while ticking GUAPI Scene", e);
                hideScene();
            }
        }
    }

    private void updateSize(int width, int height) {
        widthProperty.setValue(width);
        heightProperty.setValue(height);
    }

    private boolean mouseClicked(double mouseX, double mouseY, int button) {
        return handleEvent(ScreenEventType.MOUSE_CLICKED, new MouseButtonEventImpl(mouseX, mouseY, button));
    }

    private boolean mouseReleased(double mouseX, double mouseY, int button) {
        return handleEvent(ScreenEventType.MOUSE_RELEASED, new MouseButtonEventImpl(mouseX, mouseY, button));
    }

    private boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return handleEvent(ScreenEventType.MOUSE_DRAGGED, new MouseDragEventImpl(mouseX, mouseY, button, deltaX, deltaY));
    }

    private boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return handleEvent(ScreenEventType.MOUSE_SCOLLED, new MouseScrollEventImpl(mouseX, mouseY, 0, delta));
    }

    private boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return handleEvent(ScreenEventType.KEY_PRESSED, new KeyEventImpl(keyCode, scanCode, modifiers));
    }

    private boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return handleEvent(ScreenEventType.KEY_RELEASED, new KeyEventImpl(keyCode, scanCode, modifiers));
    }

    private boolean charTyped(char chr, int modifiers) {
        return handleEvent(ScreenEventType.CHAR_TYPED, new TypeEventImpl(chr, modifiers));
    }

    private void mouseMoved(double mouseX, double mouseY) {
        handleEvent(ScreenEventType.MOUSE_MOVED, new MouseEventImpl(mouseX, mouseY));
    }

    private <E extends ScreenEvent> boolean handleEvent(ScreenEventType<E> type, E event) {
        if (!currentSceneProperty().hasValue()) return false;
        try {
            getCurrentScene().handleEvent(type, event);
        } catch (Exception e) {
            Guapi.getExceptionHandler().handleEventException(e, type, event, getCurrentScene());
            Guapi.getDefaultLogger().error(Guapi.LOG_MARKER, "Error while handling " + type.getName() + " event on GUAPI Scene", e);
            hideScene();
        }
        return event.isConsumed();
    }

    private final class GuapiScreen extends GuiScreen {
        private final GuiGraphics graphics = new GuiGraphics();
        private int lastX, lastY;

        @Override
        public void initGui() {
            org.lwjgl.input.Keyboard.enableRepeatEvents(true);
            com.github.franckyi.ibeeditor.client.util.ScreenScalingManager.get().refresh();
        }

        @Override
        public void onGuiClosed() {
            org.lwjgl.input.Keyboard.enableRepeatEvents(false);
            com.github.franckyi.ibeeditor.client.ClientEvents.closed();
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float delta) {
            if (getCurrentScene() == null) return;
            if (getCurrentScene().isTexturedBackground() || mc.world == null) drawBackground(0);
            else drawGradientRect(0, 0, width, height, 0x30000000, 0x50000000);
            net.minecraft.client.renderer.GlStateManager.pushMatrix();
            float ratio = (float) graphics.scale / new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
            net.minecraft.client.renderer.GlStateManager.scale(ratio, ratio, 1);
            int x = (int)(mouseX / ratio), y = (int)(mouseY / ratio);
            try {
                ScreenHandlerImpl.this.mouseMoved(x, y);
                ScreenHandlerImpl.this.render(graphics, x, y, delta);
            } finally {
                net.minecraft.client.renderer.GlStateManager.popMatrix();
            }
        }

        @Override public void updateScreen() {
            tick();
            com.github.franckyi.ibeeditor.client.ClientEvents.tick();
        }

        private int logical(int coordinate) {
            return coordinate * new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor() / graphics.scale;
        }

        @Override protected void mouseClicked(int x, int y, int button) {
            if (!com.github.franckyi.ibeeditor.client.ClientEvents.waiting())
                ScreenHandlerImpl.this.mouseClicked(lastX = logical(x), lastY = logical(y), button);
        }

        @Override protected void mouseReleased(int x, int y, int button) {
            ScreenHandlerImpl.this.mouseReleased(logical(x), logical(y), button);
        }

        @Override protected void mouseClickMove(int x, int y, int button, long elapsed) {
            x = logical(x); y = logical(y);
            ScreenHandlerImpl.this.mouseDragged(x, y, button, x - lastX, y - lastY);
            lastX = x; lastY = y;
        }

        @Override public void handleMouseInput() throws java.io.IOException {
            super.handleMouseInput();
            int wheel = org.lwjgl.input.Mouse.getEventDWheel();
            if (wheel != 0) mouseScrolled(org.lwjgl.input.Mouse.getEventX() / graphics.scale,
                    (mc.displayHeight - org.lwjgl.input.Mouse.getEventY() - 1) / graphics.scale, Integer.signum(wheel));
        }

        @Override protected void keyTyped(char c, int key) {
            if (com.github.franckyi.ibeeditor.client.ClientEvents.waiting()) return;
            keyPressed(key, key, 0);
            if (net.minecraft.util.ChatAllowedCharacters.isAllowedCharacter(c) && !isCtrlKeyDown()) charTyped(c, 0);
        }

        @Override public void handleKeyboardInput() throws java.io.IOException {
            super.handleKeyboardInput();
            int key = org.lwjgl.input.Keyboard.getEventKey();
            if (!org.lwjgl.input.Keyboard.getEventKeyState()) keyReleased(key, key, 0);
        }

        @Override public boolean doesGuiPauseGame() { return false; }
    }

    public void resize(int scale) {
        Minecraft mc = Minecraft.getMinecraft();
        ((GuapiScreen) screen).graphics.scale = scale;
        updateSize((mc.displayWidth + scale - 1) / scale, (mc.displayHeight + scale - 1) / scale);
    }
}
