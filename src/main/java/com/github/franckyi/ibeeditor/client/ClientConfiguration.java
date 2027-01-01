package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.guapi.api.util.DebugMode;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ClientConfiguration {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CLIENT_CONFIG_FILE = Loader.instance().getConfigDir().toPath().resolve("ibeeditor-client.json");
    public static ClientConfiguration INSTANCE;
    private static boolean changed;

    private final int version;
    private int editorScale;
    private String guapiTheme;
    private DebugMode guapiDebugMode;
    private int selectionScreenMaxItems;
    private List<String> keyWhitelist;

    private ClientConfiguration() {
        version = 0;
        editorScale = -1;
        guapiTheme = "vanilla";
        guapiDebugMode = DebugMode.OFF;
        selectionScreenMaxItems = 100;
        keyWhitelist = new ArrayList<>();
    }

    public int getEditorScale() {
        return editorScale;
    }

    public void setEditorScale(int editorScale) {
        if (this.editorScale != editorScale) {
            this.editorScale = editorScale;
            changed = true;
        }
    }

    public String getGuapiTheme() {
        return guapiTheme;
    }

    public void setGuapiTheme(String guapiTheme) {
        if (!this.guapiTheme.equals(guapiTheme)) {
            this.guapiTheme = guapiTheme;
            changed = true;
        }
    }

    public DebugMode getGuapiDebugMode() {
        return guapiDebugMode;
    }

    public void setGuapiDebugMode(DebugMode guapiDebugMode) {
        if (this.guapiDebugMode != guapiDebugMode) {
            this.guapiDebugMode = guapiDebugMode;
            changed = true;
        }
    }

    public int getSelectionScreenMaxItems() {
        return selectionScreenMaxItems;
    }

    public void setSelectionScreenMaxItems(int selectionScreenMaxItems) {
        if (this.selectionScreenMaxItems != selectionScreenMaxItems) {
            this.selectionScreenMaxItems = selectionScreenMaxItems;
            changed = true;
        }
    }

    public List<String> getKeyWhitelist() {
        return keyWhitelist == null ? java.util.Collections.emptyList() : java.util.Collections.unmodifiableList(keyWhitelist);
    }

    public void setKeyWhitelist(Collection<String> entries) {
        Set<String> normalized = new LinkedHashSet<>();
        if (entries != null) {
            for (String entry : entries) {
                if (entry != null && !entry.trim().isEmpty()) {
                    normalized.add(entry.trim());
                }
            }
        }
        List<String> newWhitelist = new ArrayList<>(normalized);
        if (!getKeyWhitelist().equals(newWhitelist)) {
            keyWhitelist = newWhitelist;
            changed = true;
        }
    }

    public String getKeyWhitelistText() {
        return String.join(", ", getKeyWhitelist());
    }

    public void setKeyWhitelistText(String text) {
        List<String> entries = new ArrayList<>();
        if (text != null) {
            for (String entry : text.split("[,;\\r\\n]+")) {
                if (!entry.trim().isEmpty()) {
                    entries.add(entry.trim());
                }
            }
        }
        setKeyWhitelist(entries);
    }

    public boolean isKeyWhitelisted(String playerName, UUID playerUuid) {
        if (playerName == null && playerUuid == null) {
            return false;
        }
        String uuid = playerUuid == null ? null : playerUuid.toString();
        String compactUuid = uuid == null ? null : uuid.replace("-", "");
        for (String rawEntry : getKeyWhitelist()) {
            String entry = rawEntry.trim();
            if (entry.isEmpty()) {
                continue;
            }
            if ("*".equals(entry)) {
                return true;
            }
            if (playerName != null && entry.equalsIgnoreCase(playerName)) {
                return true;
            }
            if (uuid != null && (entry.equalsIgnoreCase(uuid)
                    || entry.replace("-", "").equalsIgnoreCase(compactUuid))) {
                return true;
            }
        }
        return false;
    }

    public static void ensureLoaded() {
        if (INSTANCE == null) {
            load();
        }
    }

    public static void load() {
        if (Files.exists(CLIENT_CONFIG_FILE)) {
            try (Reader r = Files.newBufferedReader(CLIENT_CONFIG_FILE)) {
                ClientConfiguration loaded = GSON.fromJson(r, ClientConfiguration.class);
                INSTANCE = loaded == null ? new ClientConfiguration() : loaded;
                LOGGER.info("Client configuration loaded");
            } catch (IOException | JsonSyntaxException e) {
                LOGGER.error("Error while loading client configuration", e);
                INSTANCE = new ClientConfiguration();
            }
        } else {
            LOGGER.info("Generating default client configuration");
            INSTANCE = new ClientConfiguration();
            changed = true;
            save();
        }

    }

    public static void save() {
        if (changed) {
            try (Writer w = Files.newBufferedWriter(CLIENT_CONFIG_FILE)) {
                GSON.toJson(INSTANCE, w);
                changed = false;
                LOGGER.info("Client configuration saved");
            } catch (IOException e) {
                LOGGER.error("Error while saving client configuration", e);
            }
        }
    }
}
