package com.github.franckyi.ibeeditor.common;

import net.minecraftforge.fml.common.Loader;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CommonConfiguration {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path COMMON_CONFIG_FILE = Loader.instance().getConfigDir().toPath().resolve("ibeeditor-common.json");
    public static CommonConfiguration INSTANCE;
    private static boolean changed;

    private int version;
    private int permissionLevel;
    private boolean creativeOnly;

    private CommonConfiguration() {
        version = 0;
        permissionLevel = net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide().isServer() ? 4 : 0;
        creativeOnly = false;
    }

    public int getPermissionLevel() {
        return permissionLevel;
    }

    public void setPermissionLevel(int permissionLevel) {
        if (this.permissionLevel != permissionLevel) {
            this.permissionLevel = permissionLevel;
            changed = true;
        }
    }

    public boolean isCreativeOnly() {
        return creativeOnly;
    }

    public void setCreativeOnly(boolean creativeOnly) {
        if (this.creativeOnly != creativeOnly) {
            this.creativeOnly = creativeOnly;
            changed = true;
        }
    }

    public static void load() {
        if (Files.exists(COMMON_CONFIG_FILE)) {
            try (Reader r = Files.newBufferedReader(COMMON_CONFIG_FILE)) {
                INSTANCE = GSON.fromJson(r, CommonConfiguration.class);
                if (INSTANCE == null) INSTANCE = new CommonConfiguration();
                LOGGER.info("Common configuration loaded");
            } catch (IOException | JsonSyntaxException e) {
                LOGGER.error("Error while loading common configuration", e);
                INSTANCE = new CommonConfiguration();
            }
        } else {
            LOGGER.info("Generating default common configuration");
            INSTANCE = new CommonConfiguration();
            changed = true;
            save();
        }
    }

    public static void save() {
        if (changed) {
            try (Writer w = Files.newBufferedWriter(COMMON_CONFIG_FILE)) {
                GSON.toJson(INSTANCE, w);
                changed = false;
                LOGGER.info("Common configuration saved");
            } catch (IOException e) {
                LOGGER.error("Error while saving common configuration", e);
            }
        }
    }
}
