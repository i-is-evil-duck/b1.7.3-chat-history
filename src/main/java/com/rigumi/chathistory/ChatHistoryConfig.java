package com.rigumi.chathistory;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ChatHistoryConfig {
    private static final String FILE_NAME = "chathistory.properties";
    private static final String KEY_MAX_HISTORY = "maxHistory";
    private static final int DEFAULT_MAX_HISTORY = 200;
    private static final int MIN_MAX_HISTORY = 10;
    private static final int MAX_MAX_HISTORY_LIMIT = 5000;

    private static boolean loaded = false;
    private static int maxHistory = DEFAULT_MAX_HISTORY;

    private ChatHistoryConfig() {
    }

    public static synchronized int getMaxHistory() {
        if (!loaded) {
            load();
        }
        return maxHistory;
    }

    public static synchronized void setMaxHistory(int value) {
        if (!loaded) {
            load();
        }
        maxHistory = clamp(value);
        save();
    }

    public static synchronized void reload() {
        loaded = false;
        load();
    }

    public static int clamp(int value) {
        if (value < MIN_MAX_HISTORY) return MIN_MAX_HISTORY;
        if (value > MAX_MAX_HISTORY_LIMIT) return MAX_MAX_HISTORY_LIMIT;
        return value;
    }

    public static int getMinMaxHistory() {
        return MIN_MAX_HISTORY;
    }

    public static int getMaxMaxHistoryLimit() {
        return MAX_MAX_HISTORY_LIMIT;
    }

    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    private static void load() {
        loaded = true;
        Path path = getConfigPath();
        Properties props = new Properties();
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
                String raw = props.getProperty(KEY_MAX_HISTORY);
                if (raw != null) {
                    maxHistory = clamp(Integer.parseInt(raw.trim()));
                    return;
                }
            } catch (Exception ignored) {
                // Fall back to defaults and rewrite a clean config.
            }
        }
        maxHistory = DEFAULT_MAX_HISTORY;
        save();
    }

    private static void save() {
        Path path = getConfigPath();
        Properties props = new Properties();
        props.setProperty(KEY_MAX_HISTORY, Integer.toString(clamp(maxHistory)));
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) {
                props.store(out, "Chat History config");
            }
        } catch (IOException ignored) {
            // If config can't be written, keep in-memory value.
        }
    }
}
