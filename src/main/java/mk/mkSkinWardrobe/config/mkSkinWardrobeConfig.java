package mk.mkSkinWardrobe.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import mk.mkSkinWardrobe.mkSkinWardrobe;
import net.minecraft.client.MinecraftClient;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class mkSkinWardrobeConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile mkSkinWardrobeConfig instance;

    /**
     * Per-server skin commands. Key = server address, value = command to send.
     * An empty string means no command is configured for that server.
     */
    public Map<String, String> serverCommands = defaultServerCommands();

    private static Map<String, String> defaultServerCommands() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("example-server.com", "/reloadskin");
        return map;
    }

    /**
     * Returns the command for the given server address, or null if the server is not registered.
     */
    public String getCommandForServer(String address) {
        if (address == null) return null;
        return serverCommands.get(address);
    }

    /**
     * Adds an entry with an empty command for the server if not already registered,
     * then persists the config.
     */
    public void registerServerIfAbsent(String address) {
        if (address == null) return;
        if (!serverCommands.containsKey(address)) {
            serverCommands.put(address, "");
            save();
        }
    }

    public static mkSkinWardrobeConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static void save() {
        if (instance == null) return;
        try {
            File configFile = getConfigFile();
            configFile.getParentFile().mkdirs();
            try (Writer writer = new FileWriter(configFile)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            mkSkinWardrobe.LOGGER.error("Failed to save config: {}", e.getMessage());
        }
    }

    private static mkSkinWardrobeConfig load() {
        File configFile = getConfigFile();
        if (configFile.exists()) {
            try (Reader reader = new FileReader(configFile)) {
                mkSkinWardrobeConfig loaded = GSON.fromJson(reader, mkSkinWardrobeConfig.class);
                if (loaded != null) {
                    if (loaded.serverCommands == null) {
                        loaded.serverCommands = defaultServerCommands();
                    }
                    return loaded;
                }
            } catch (IOException e) {
                mkSkinWardrobe.LOGGER.error("Failed to load config: {}", e.getMessage());
            }
        }
        return new mkSkinWardrobeConfig();
    }

    private static File getConfigFile() {
        return MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("config")
                .resolve("mkSkinWardrobe.json")
                .toFile();
    }
}
