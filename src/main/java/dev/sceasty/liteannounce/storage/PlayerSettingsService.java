package dev.sceasty.liteannounce.storage;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class PlayerSettingsService {
    private final File file;
    private FileConfiguration config;

    public PlayerSettingsService(Plugin plugin) {
        this.file = new File(plugin.getDataFolder(), "players.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public boolean isEnabled(Player player) {
        UUID uuid = player.getUniqueId();
        return config.getBoolean("players." + uuid + ".announcements", true);
    }

    public boolean toggle(Player player) {
        boolean next = !isEnabled(player);
        config.set("players." + player.getUniqueId() + ".name", player.getName());
        config.set("players." + player.getUniqueId() + ".announcements", next);
        save();
        return next;
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save players.yml", exception);
        }
    }
}
