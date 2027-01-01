package com.github.franckyi.ibeeditor;

import com.github.franckyi.ibeeditor.client.ClientEvents;
import com.github.franckyi.ibeeditor.common.*;
import net.minecraft.command.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.network.handshake.NetworkDispatcher;
import java.util.*;

@Mod(modid = "ibeeditor", name = "IBE Editor", version = "1.0.0", useMetadata = true, acceptedMinecraftVersions = "[1.12.2]",
        acceptableRemoteVersions = "*", guiFactory = "com.github.franckyi.ibeeditor.client.ClientEvents")
public final class ForgeIBEEditorMod {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        CommonConfiguration.load();
        EditorPacket.register();
        MinecraftForge.EVENT_BUS.register(new EditorServer());
        if (event.getSide().isClient()) ClientEvents.init();
    }

    @Mod.EventHandler
    public void starting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandBase() {
            private final List<String> targets = Arrays.asList("item", "block", "entity", "self");
            private final List<String> modes = Arrays.asList("nbt", "snbt");

            public String getName() { return "ibe"; }
            public String getUsage(ICommandSender sender) { return "/ibe [item|block|entity|self] [nbt|snbt]"; }
            public int getRequiredPermissionLevel() { return CommonConfiguration.INSTANCE.getPermissionLevel(); }
            public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
                return sender instanceof EntityPlayerMP && EditorServer.allowed((EntityPlayerMP)sender);
            }

            public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
                List<String> options = new ArrayList<>();
                if (args.length == 1 || modes.contains(args[0])) options.addAll(targets);
                if (args.length == 1 || targets.contains(args[0])) options.addAll(modes);
                return getListOfStringsMatchingLastWord(args, options);
            }

            public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
                EntityPlayerMP player = getCommandSenderAsPlayer(sender);
                NetworkDispatcher dispatcher = NetworkDispatcher.get(player.connection.netManager);
                if (!player.connection.netManager.isLocalChannel() && (dispatcher == null || !dispatcher.getModList().containsKey("ibeeditor"))) {
                    player.sendMessage(new TextComponentTranslation("ibeeditor.message.install_required"));
                    return;
                }
                NBTTagCompound cmd = new NBTTagCompound();
                for (String arg : args) {
                    if (targets.contains(arg) && !cmd.hasKey("target")) cmd.setString("target", arg);
                    else if (modes.contains(arg) && !cmd.hasKey("mode")) cmd.setInteger("mode", modes.indexOf(arg) + 1);
                    else throw new WrongUsageException(getUsage(sender));
                }
                EditorPacket.CHANNEL.sendTo(new EditorPacket("command", cmd), player);
            }
        });
    }
}
