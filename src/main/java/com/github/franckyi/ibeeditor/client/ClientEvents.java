package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.ibeeditor.common.*;
import com.github.franckyi.ibeeditor.client.context.*;
import com.github.franckyi.guapi.api.Component;
import com.github.franckyi.guapi.api.Guapi;
import net.minecraft.network.play.client.CPacketCreativeInventoryAction;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.network.handshake.NetworkDispatcher;
import org.lwjgl.input.Keyboard;
import java.util.*;

public final class ClientEvents implements IModGuiFactory {
    private static final Minecraft MC = Minecraft.getMinecraft();
    private static KeyBinding[] keys;
    private static int session, waitTicks;
    private static EditorContext<?> pending;
    static String lastError = "";

    public static void init() {
        ClientInit.init();
        ClientInit.setup();
        if (ClientConfiguration.INSTANCE.isKeyWhitelisted(MC.getSession().getUsername(), MC.getSession().getProfile().getId())) {
            keys = new KeyBinding[]{KeyBindings.getEditorKey(), KeyBindings.getNBTEditorKey(), KeyBindings.getSNBTEditorKey(), KeyBindings.getVaultKey()};
            for (KeyBinding key : keys) ClientRegistry.registerKeyBinding(key);
            MinecraftForge.EVENT_BUS.register(new ClientEvents());
        }
    }

    public void initialize(Minecraft mc) {}
    public boolean hasConfigGui() { return true; }
    public GuiScreen createConfigGui(GuiScreen parent) {
        ModScreenHandler.openSettingsScreen();
        return Guapi.getScreenHandler().getGuapiScreen();
    }
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() { return Collections.emptySet(); }

    public static boolean installed() {
        if (MC.isSingleplayer()) return true;
        NetworkDispatcher dispatcher = NetworkDispatcher.get(MC.getConnection().getNetworkManager());
        return dispatcher != null && dispatcher.getModList() != null && dispatcher.getModList().containsKey("ibeeditor");
    }

    @SubscribeEvent
    public void worldKey(InputEvent.KeyInputEvent event) {
        if (MC.currentScreen != null || MC.player == null || !Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()) return;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].getKeyCode() != Keyboard.getEventKey()) continue;
            if (i == 3) ModScreenHandler.openVault();
            else world("", i);
            return;
        }
    }

    @SubscribeEvent
    public void inventoryKey(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (!(event.getGui() instanceof GuiContainer) || !Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()) return;
        GuiContainer screen = (GuiContainer)event.getGui();
        if (screen instanceof GuiContainerCreative && ((GuiContainerCreative)screen).getSelectedTabIndex() == CreativeTabs.SEARCH.getIndex()) return;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].getKeyCode() != Keyboard.getEventKey()) continue;
            if (i == 3) ModScreenHandler.openVault();
            else if (!inventory(screen, i)) return;
            event.setCanceled(true);
            return;
        }
    }

    static boolean inventory(GuiContainer screen, int mode) {
        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !slot.getHasStack()) return false;
        if (screen instanceof GuiContainerCreative && ((GuiContainerCreative)screen).getSelectedTabIndex() == CreativeTabs.INVENTORY.getIndex()) {
            // Creative's inventory tab wraps actual inventoryContainer slots.
            for (Slot candidate : MC.player.inventoryContainer.inventorySlots) {
                if (candidate.getStack() == slot.getStack()) { slot = candidate; break; }
            }
        }
        NBTTagCompound request = new NBTTagCompound();
        if (slot.inventory == MC.player.inventory) {
            request.setString("type", "item");
            request.setInteger("slot", slot.getSlotIndex());
        } else {
            if (screen instanceof GuiContainerCreative) return false;
            request.setString("type", "container");
            request.setInteger("slot", slot.slotNumber);
            request.setInteger("window", screen.inventorySlots.windowId);
        }
        request.setInteger("mode", mode);
        request(request, slot.getStack());
        return true;
    }

    static void world(String target, int mode) {
        RayTraceResult hit = MC.objectMouseOver;
        Entity entity = hit == null ? null : hit.entityHit;
        boolean block = hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK;
        ItemStack hand = MC.player.getHeldItemMainhand();
        if (target.isEmpty()) target = entity != null ? "entity" : block ? "block" : !hand.isEmpty() ? "item" : "self";
        if (target.equals("self")) { entity = MC.player; target = "entity"; }
        NBTTagCompound request = new NBTTagCompound();
        request.setString("type", target);
        request.setInteger("mode", mode);
        if (target.equals("item") && !hand.isEmpty()) request.setInteger("slot", MC.player.inventory.currentItem);
        else if (target.equals("entity") && entity != null) request.setInteger("entity", entity.getEntityId());
        else if (target.equals("block") && block) request.setLong("pos", hit.getBlockPos().toLong());
        else {
            MC.player.sendMessage(new TextComponentTranslation("ibeeditor.message.no_target_found", new TextComponentTranslation("ibeeditor.text." + target)));
            return;
        }
        request(request, hand);
    }

    private static void request(NBTTagCompound data, ItemStack stack) {
        if (installed()) {
            EditorPacket.CHANNEL.sendToServer(new EditorPacket("open", data));
            return;
        }
        data.setBoolean("readonly", true);
        switch (data.getString("type")) {
            case "block":
                net.minecraft.util.math.BlockPos pos = MC.objectMouseOver.getBlockPos();
                data.setInteger("state", Block.getStateId(MC.world.getBlockState(pos)));
                TileEntity tile = MC.world.getTileEntity(pos);
                if (tile != null) data.setTag("tag", tile.writeToNBT(new NBTTagCompound()));
                break;
            case "entity": data.setTag("tag", EditorServer.entityData(MC.world.getEntityByID(data.getInteger("entity")))); break;
            case "item":
                if (MC.player.isCreative()) {
                    int index = data.getInteger("slot");
                    data.setInteger("creative", MC.player.inventoryContainer.getSlotFromInventory(MC.player.inventory, index).slotNumber);
                    data.setBoolean("readonly", false);
                }
            default:
                data.setString("type", "item");
                data.setTag("tag", stack.writeToNBT(new NBTTagCompound()));
        }
        open(data);
    }

    private static void open(NBTTagCompound data) {
        session = data.getInteger("session");
        lastError = "";
        Component error = data.getBoolean("readonly") ? ModTexts.Messages.NO_PERMISSION : null;
        NBTTagCompound tag = data.hasKey("tag") ? data.getCompoundTag("tag") : null;
        EditorContext<?> context;
        switch (data.getString("type")) {
            case "item":
                context = new ItemEditorContext(new ItemStack(tag), error, true, item -> {
                    if (data.hasKey("creative")) {
                        MC.player.connection.sendPacket(new CPacketCreativeInventoryAction(data.getInteger("creative"), item.getItemStack()));
                    } else save(item);
                });
                break;
            case "entity": context = new EntityEditorContext(tag, error, true, ClientEvents::save); break;
            case "block": context = new BlockEditorContext(Block.getStateById(data.getInteger("state")), tag, error, ClientEvents::save); break;
            default: return;
        }
        ModScreenHandler.openEditor(EditorType.values()[data.getInteger("mode")], context);
    }

    private static void save(EditorContext<?> context) {
        NBTTagCompound update = new NBTTagCompound();
        update.setInteger("session", session);
        if (context instanceof BlockEditorContext)
            update.setInteger("state", Block.getStateId(((BlockEditorContext) context).getBlockState()));
        if (context.getTag() != null) update.setTag("tag", context.getTag());
        EditorPacket packet = new EditorPacket("save", update);
        if (!packet.fits()) {
            error("ibeeditor.message.too_large");
            return;
        }
        pending = context;
        waitTicks = 200;
        EditorPacket.CHANNEL.sendToServer(packet);
    }

    public static void give(ItemStack item) {
        lastError = "";
        if (installed()) {
            EditorPacket packet = new EditorPacket("give", item.writeToNBT(new NBTTagCompound()));
            if (packet.fits()) EditorPacket.CHANNEL.sendToServer(packet);
            else error("ibeeditor.message.too_large");
        } else if (MC.player.isCreative()) {
            int index = MC.player.inventory.getFirstEmptyStack();
            if (index >= 0) MC.player.connection.sendPacket(new CPacketCreativeInventoryAction(
                    MC.player.inventoryContainer.getSlotFromInventory(MC.player.inventory, index).slotNumber, item));
        }
    }

    private static void error(String key) {
        lastError = key;
        MC.player.sendMessage(new TextComponentTranslation(key));
    }

    public static boolean waiting() { return pending != null; }

    public static void tick() {
        if (waiting() && --waitTicks == 0) {
            pending = null;
            error("ibeeditor.message.timeout");
        }
    }

    public static void closed() {
        if (session != 0 && MC.getConnection() != null)
            EditorPacket.CHANNEL.sendToServer(new EditorPacket("cancel", new NBTTagCompound()));
        session = 0;
        pending = null;
        lastError = "";
    }

    public static boolean submit(EditorContext<?> context) {
        lastError = "";
        context.update();
        if (waiting() || !lastError.isEmpty()) return false;
        context.finish();
        return true;
    }

    public static void receive(EditorPacket message) {
        MC.addScheduledTask(() -> {
            if (MC.player == null) return;
            NBTTagCompound data = message.data;
            switch (message.action) {
                case "command": world(data.getString("target"), data.getInteger("mode")); break;
                case "edit":
                    if (data.getInteger("mode") < 0 || data.getInteger("mode") >= EditorType.values().length ||
                            !Arrays.asList("item", "block", "entity").contains(data.getString("type"))) return;
                    open(data); break;
                case "result":
                    if (data.hasKey("session") && data.getInteger("session") != session) return;
                    EditorContext<?> saved = pending;
                    pending = null;
                    if (data.hasKey("error")) error(data.getString("error"));
                    else if (saved != null) {
                        session = 0;
                        ClientUtil.showMessage(ModTexts.Messages.successUpdate(saved.getTargetName()));
                        saved.finish();
                        Guapi.getScreenHandler().hideScene();
                    }
                    break;
            }
        });
    }
}
