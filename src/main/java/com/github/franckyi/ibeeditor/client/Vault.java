package com.github.franckyi.ibeeditor.client;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.Loader;
import org.apache.logging.log4j.LogManager;
import java.io.*;
import java.nio.file.*;
import java.util.*;

import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.guapi.api.Component;

public final class Vault {
    private static final Path FILE = Loader.instance().getConfigDir().toPath().resolve("ibeeditor-vault.dat");
    public static final List<NBTTagCompound> items = new ArrayList<>(), entities = new ArrayList<>();
    private static boolean readable;

    static void load() {
        readable = true;
        items.clear();
        entities.clear();
        if (!Files.exists(FILE)) return;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(FILE)))) {
            if (in.readInt() != 0) throw new IOException("Unsupported vault version");
            for (List<NBTTagCompound> list : Arrays.asList(items, entities)) {
                for (int n = in.readInt(); n > 0; n--) list.add(CompressedStreamTools.read(in));
            }
        } catch (IOException | RuntimeException ex) {
            readable = false;
            LogManager.getLogger().error("Cannot read vault; preserving file", ex);
        }
    }

    public static void add(NBTTagCompound tag, Component type) {
        List<NBTTagCompound> list = type == ModTexts.ITEM ? items : entities;
        if (list.contains(tag)) {
            ClientUtil.showMessage(Component.translatable("ibeeditor.message.not_saved_vault", type));
            return;
        }
        list.add(tag.copy());
        if (save()) ClientUtil.showMessage(ModTexts.Messages.successSavedVault(type));
    }

    public static boolean save() {
        if (!readable) return false;
        Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeInt(0);
                for (List<NBTTagCompound> list : Arrays.asList(items, entities)) {
                    out.writeInt(list.size());
                    for (NBTTagCompound tag : list) CompressedStreamTools.write(tag, out);
                }
            }
            Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            load();
            return readable;
        } catch (IOException ex) {
            LogManager.getLogger().error("Cannot save vault", ex);
            load();
            ClientUtil.showMessage(ModTexts.Messages.ERROR_GENERIC);
            return false;
        }
    }
}
