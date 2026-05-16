package dev.sceasty.liteannounce.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;

public final class ConfigUpdater {
    private static final int CONFIG_VERSION = 2;
    private final Plugin plugin;

    public ConfigUpdater(Plugin plugin) {
        this.plugin = plugin;
    }

    public void update() {
        FileConfiguration config = plugin.getConfig();
        int version = config.getInt("config-version", 1);
        if (version >= CONFIG_VERSION) {
            return;
        }

        config.set("config-version", CONFIG_VERSION);
        config.addDefault("settings.interval-seconds", 60);
        config.addDefault("settings.mode", "sequential");
        config.addDefault("settings.no-repeat-random", true);
        config.addDefault("settings.prefix", "&8[&5Lite&dAnnounce&8] &f");
        config.addDefault("settings.default-sound", "BLOCK_NOTE_BLOCK_PLING");
        config.options().copyDefaults(true);
        plugin.saveConfig();
        plugin.getLogger().info("Configuration updated to version " + CONFIG_VERSION + ".");
    }
}
