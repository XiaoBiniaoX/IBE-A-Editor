package com.github.franckyi.ibeeditor.common;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.management.UserListOpsEntry;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.FoodStats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import org.apache.logging.log4j.LogManager;

import java.util.*;

public final class EditorServer {
    // Only the server chooses the writable target. A save consumes a single open editor.
    private static final Map<EntityPlayerMP, EditorServer> open = new HashMap<>();
    private static int sequence;
    private int session;
    private Slot slot;
    private Container container;
    private Entity entity;
    private BlockPos pos;
    private IBlockState state;
    private TileEntity targetTile;
    private int dimension;
    private NBTTagCompound original;

    @SubscribeEvent
    public void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        open.remove(event.player);
    }

    @SubscribeEvent
    public void respawn(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
        open.remove(event.getOriginal());
    }

    @SubscribeEvent
    public void changeWorld(PlayerEvent.PlayerChangedDimensionEvent event) {
        open.remove(event.player);
    }

    public static boolean allowed(EntityPlayerMP player) {
        CommonConfiguration config = CommonConfiguration.INSTANCE;
        if (!player.isEntityAlive() || player.isSpectator() || config.isCreativeOnly() && !player.isCreative()) return false;
        if (player.connection.netManager.isLocalChannel()) {
            return config.getPermissionLevel() == 0 || player.canUseCommand(config.getPermissionLevel(), "ibe");
        }
        // LAN guests are remote too. Raw NBT and item grants require an authenticated administrator.
        if (!player.server.isServerInOnlineMode()) return false;
        UserListOpsEntry op = player.server.getPlayerList().getOppedPlayers().getEntry(player.getGameProfile());
        return op != null && op.getPermissionLevel() >= 4 && player.canUseCommand(4, "ibe");
    }

    static void handle(EntityPlayerMP player, EditorPacket packet) {
        if ("cancel".equals(packet.action)) {
            open.remove(player);
            return;
        }
        NBTTagCompound result = new NBTTagCompound();
        boolean permitted = allowed(player);
        if (!permitted || !packet.decode()) {
            open.remove(player);
            result.setString("error", permitted ? "ibeeditor.message.changed" : "ibeeditor.message.denied");
            EditorPacket.CHANNEL.sendTo(new EditorPacket("result", result), player);
            return;
        }
        NBTTagCompound data = packet.data;
        boolean success = false;
        String error = "ibeeditor.message.changed";
        try {
            if ("open".equals(packet.action)) {
                open.remove(player);
                EditorServer editor = new EditorServer();
                NBTTagCompound response = editor.read(player, data);
                if (response != null) {
                    EditorPacket reply = new EditorPacket("edit", response);
                    if (reply.fits()) {
                        open.put(player, editor);
                        EditorPacket.CHANNEL.sendTo(reply, player);
                        return;
                    }
                    error = "ibeeditor.message.too_large";
                }
            } else if ("save".equals(packet.action)) {
                EditorServer editor = open.get(player);
                if (editor != null && data.hasKey("session", 3) && data.getInteger("session") == editor.session && player.dimension == editor.dimension) {
                    success = editor.apply(player, data);
                    if (success) open.remove(player);
                }
            } else if ("give".equals(packet.action)) {
                ItemStack stack = item(data);
                if (!stack.isEmpty()) {
                    player.inventory.addItemStackToInventory(stack);
                    if (!stack.isEmpty()) player.dropItem(stack, false);
                    player.openContainer.detectAndSendChanges();
                    player.sendMessage(new TextComponentTranslation("ibeeditor.message.vault_item_give_success"));
                    return;
                }
            } else return;
        } catch (RuntimeException e) {
            error = "ibeeditor.message.error_generic";
            LogManager.getLogger().error("Could not edit target for {}", player.getName(), e);
        }
        result.setInteger("session", data.getInteger("session"));
        if (!success) result.setString("error", error);
        EditorPacket.CHANNEL.sendTo(new EditorPacket("result", result), player);
    }

    private static ItemStack item(NBTTagCompound tag) {
        if (!tag.hasKey("id", 8) || !tag.hasKey("Count", 1) || tag.getByte("Count") <= 0 ||
                tag.hasKey("tag") && !tag.hasKey("tag", 10)) return ItemStack.EMPTY;
        return new ItemStack(tag);
    }

    private boolean canEditBlock(EntityPlayerMP player) {
        return player.getDistanceSq(pos) <= 100 && player.world.isBlockLoaded(pos) &&
                player.world.getWorldBorder().contains(pos) && player.world.isBlockModifiable(player, pos)
                && !player.server.isBlockProtected(player.world, pos, player);
    }

    private boolean canEditEntity(EntityPlayerMP player) {
        return entity != null && entity.isEntityAlive() && entity.world == player.world && player.getDistanceSq(entity) <= 100
                && player.world.getEntityByID(entity.getEntityId()) == entity && (!(entity instanceof EntityPlayer) || entity == player);
    }

    private NBTTagCompound read(EntityPlayerMP player, NBTTagCompound request) {
        NBTTagCompound reply = new NBTTagCompound();
        String type = request.getString("type");
        int mode = request.getInteger("mode");
        if (mode < 0 || mode >= EditorType.values().length) return null;
        dimension = player.dimension;
        switch (type) {
            case "item":
                int index = request.getInteger("slot");
                if (!request.hasKey("slot", 3) || index < 0 || index >= player.inventory.getSizeInventory()) return null;
                slot = player.inventoryContainer.getSlotFromInventory(player.inventory, index);
                break;
            case "container":
                container = player.openContainer;
                int id = request.getInteger("slot");
                if (!request.hasKey("slot", 3) || !request.hasKey("window", 3) || !container.canInteractWith(player) ||
                        container.windowId != request.getInteger("window") || id < 0 || id >= container.inventorySlots.size()) return null;
                slot = container.getSlot(id);
                type = "item";
                break;
            case "block":
                pos = BlockPos.fromLong(request.getLong("pos"));
                if (!request.hasKey("pos", 4) || !canEditBlock(player) || player.world.isAirBlock(pos)) return null;
                state = player.world.getBlockState(pos);
                reply.setInteger("state", Block.getStateId(state));
                targetTile = player.world.getTileEntity(pos);
                if (targetTile != null) original = targetTile.writeToNBT(new NBTTagCompound());
                break;
            case "entity":
                entity = player.world.getEntityByID(request.getInteger("entity"));
                if (!request.hasKey("entity", 3) || !canEditEntity(player)) return null;
                original = entityData(entity);
                break;
            default: return null;
        }
        if (type.equals("item")) {
            if (slot == null || !slot.getHasStack() || !slot.canTakeStack(player)) return null;
            original = slot.getStack().writeToNBT(new NBTTagCompound());
        }
        session = ++sequence;
        reply.setString("type", type);
        reply.setInteger("mode", mode);
        reply.setInteger("session", session);
        if (original != null) {
            original = original.copy();
            reply.setTag("tag", original);
        }
        if (slot != null) reply.setInteger("limit", slot.getSlotStackLimit());
        return reply;
    }

    public static NBTTagCompound entityData(Entity entity) {
        NBTTagCompound tag = entity.writeToNBT(new NBTTagCompound());
        ResourceLocation key = EntityList.getKey(entity);
        if (key != null) tag.setString("id", key.toString());
        return tag;
    }

    private boolean apply(EntityPlayerMP player, NBTTagCompound request) {
        if (original != null && !request.hasKey("tag", 10)) return false;
        NBTTagCompound tag = request.getCompoundTag("tag");
        if (slot != null) {
            if (container != null && (player.openContainer != container || !container.canInteractWith(player))) return false;
            if (!slot.canTakeStack(player) || !original.equals(slot.getStack().writeToNBT(new NBTTagCompound()))) return false;
            ItemStack stack = item(tag);
            if (stack.isEmpty() || !slot.isItemValid(stack) || stack.getCount() > slot.getSlotStackLimit()) return false;
            slot.putStack(stack);
            player.openContainer.detectAndSendChanges();
            player.sendContainerToPlayer(player.inventoryContainer);
            return true;
        }
        if (entity != null) {
            if (!canEditEntity(player)) return false;
            NBTTagCompound live = entityData(entity);
            NBTTagCompound updated = changes(live, tag);
            if (updated == null) return false;
            if (entity == player) {
                // Never deserialize a client-supplied player save over a live connection.
                player.setHealth(updated.getFloat("Health"));
                player.setCustomNameTag(updated.getString("CustomName"));
                player.setAlwaysRenderNameTag(updated.getBoolean("CustomNameVisible"));
                player.setEntityInvulnerable(updated.getBoolean("Invulnerable"));
                player.setSilent(updated.getBoolean("Silent"));
                player.setNoGravity(updated.getBoolean("NoGravity"));
                player.setGlowing(updated.getBoolean("Glowing"));
                if (updated.getShort("Fire") != live.getShort("Fire")) {
                    player.extinguish();
                    if (updated.getShort("Fire") > 0) player.setFire((updated.getShort("Fire") + 19) / 20);
                }
                return true;
            }
            if (updated.equals(live)) return true;
            try {
                entity.readFromNBT(updated);
            } catch (RuntimeException ex) {
                entity.readFromNBT(live);
                throw ex;
            }
            return true;
        }
        if (!request.hasKey("state", 3) || !canEditBlock(player) || player.world.getBlockState(pos) != state) return false;
        IBlockState next = Block.getStateById(request.getInteger("state"));
        if (next.getBlock() != state.getBlock() || Block.getStateId(next) != request.getInteger("state")) return false;
        TileEntity tile = player.world.getTileEntity(pos);
        if (tile != targetTile) return false;
        NBTTagCompound live = tile == null ? null : tile.writeToNBT(new NBTTagCompound());
        NBTTagCompound updated = tile == null ? null : changes(live, tag);
        if (tile != null && updated == null) return false;
        if (next != state && !player.world.setBlockState(pos, next, 3)) return false;
        if (updated != null) {
            tile = player.world.getTileEntity(pos);
            if (tile == null) {
                player.world.setBlockState(pos, state, 3);
                return false;
            }
            try {
                tile.readFromNBT(updated);
            } catch (RuntimeException ex) {
                tile.readFromNBT(live);
                player.world.setBlockState(pos, state, 3);
                throw ex;
            }
            tile.markDirty();
            player.world.notifyBlockUpdate(pos, state, next, 3);
        }
        return true;
    }

    // An entity may have moved, or a hopper may have changed a chest while the screen was open.
    private NBTTagCompound changes(NBTTagCompound live, NBTTagCompound draft) {
        NBTTagCompound result = live.copy();
        Set<String> keys = new HashSet<>(original.getKeySet());
        keys.addAll(draft.getKeySet());
        for (String key : keys) {
            if (Objects.equals(original.getTag(key), draft.getTag(key))) continue;
            if (entity instanceof EntityPlayer && !Arrays.asList("Health", "CustomName", "CustomNameVisible", "Invulnerable",
                    "Silent", "NoGravity", "Glowing", "Fire").contains(key)) return null;
            if (Arrays.asList("id", "UUID", "UUIDMost", "UUIDLeast", "Dimension", "Pos", "Motion", "Rotation", "Passengers",
                    "x", "y", "z").contains(key)) return null;
            if (key.equals("Health") && (!draft.hasKey(key, 99) || draft.getFloat(key) < 0 || !Float.isFinite(draft.getFloat(key)))) return null;
            if (!key.equals("Fire") && !Objects.equals(original.getTag(key), live.getTag(key))) return null;
            if (draft.hasKey(key)) result.setTag(key, draft.getTag(key));
            else result.removeTag(key);
        }
        return result;
    }

    private final Map<EntityPlayer, float[]> beforeEating = new WeakHashMap<>();

    @SubscribeEvent
    public void eating(LivingEntityUseItemEvent.Tick event) {
        if (!event.getEntityLiving().world.isRemote && event.getEntityLiving() instanceof EntityPlayer && event.getItem().getSubCompound("IBEFood") != null) {
            EntityPlayer player = (EntityPlayer)event.getEntityLiving();
            FoodStats food = player.getFoodStats();
            beforeEating.put(player, new float[]{food.getFoodLevel(), food.getSaturationLevel()});
        }
    }

    @SubscribeEvent
    public void eaten(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntityLiving().world.isRemote || !(event.getEntityLiving() instanceof EntityPlayer) || !(event.getItem().getItem() instanceof ItemFood)) return;
        EntityPlayer player = (EntityPlayer)event.getEntityLiving();
        NBTTagCompound data = event.getItem().getSubCompound("IBEFood");
        float[] before = beforeEating.remove(player);
        if (data == null || before == null) return;
        FoodStats stats = player.getFoodStats();
        if (data.hasKey("nutrition")) stats.setFoodLevel((int)Math.min(20, before[0] + Math.max(0, data.getInteger("nutrition"))));
        if (data.hasKey("saturation") && Float.isFinite(data.getFloat("saturation"))) {
            // 1.12.2 strips the saturation setter from the dedicated server. Preserve the other food stats.
            NBTTagCompound food = new NBTTagCompound();
            stats.writeNBT(food);
            food.setFloat("foodSaturationLevel", Math.min(stats.getFoodLevel(), before[1] + Math.max(0, data.getFloat("saturation"))));
            stats.readNBT(food);
        }
        for (NBTBase entry : data.getTagList("effects", 10)) {
            NBTTagCompound effect = (NBTTagCompound)entry;
            Potion potion = Potion.getPotionFromResourceLocation(effect.getString("id"));
            if (potion == null || effect.hasKey("probability") && !(player.getRNG().nextFloat() < effect.getFloat("probability"))) continue;
            int ticks = effect.getInteger("duration");
            player.addPotionEffect(new PotionEffect(potion, ticks == -1 ? Integer.MAX_VALUE : ticks,
                    Math.max(0, Math.min(255, effect.getInteger("amplifier"))), effect.getBoolean("ambient"), effect.getBoolean("show_particles")));
        }
    }
}
