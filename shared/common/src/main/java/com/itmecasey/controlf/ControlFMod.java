package com.itmecasey.controlf;

import com.itmecasey.controlf.core.cache.ClientInventoryCache;
import com.itmecasey.controlf.core.config.ControlFConfig;

import java.nio.file.Path;

/**
 * Shared initialization and singleton state for Control+F.
 */
public final class ControlFMod {

    private static volatile ControlFConfig config;
    private static final ClientInventoryCache CLIENT_CACHE = new ClientInventoryCache();

    private ControlFMod() {}

    public static void init(Path configDir) {
        if (config == null) {
            config = ControlFConfig.loadOrCreate(configDir);
            CLIENT_CACHE.setMaxEntries(config.maxCacheEntries());
            ControlFConstants.LOGGER.info("Control+F initialized (radius={}, style={}, massStorageMode={})",
                    config.searchRadius(), config.highlightStyle(), config.massStorageMode());
        }
    }

    public static ControlFConfig config() {
        if (config == null) {
            config = new ControlFConfig();
        }
        return config;
    }

    public static void reloadConfig(Path configDir) {
        config = ControlFConfig.loadOrCreate(configDir);
        CLIENT_CACHE.setMaxEntries(config.maxCacheEntries());
    }

    public static ClientInventoryCache clientCache() {
        return CLIENT_CACHE;
    }
}
