package dev.sceasty.liteannounce.storage;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class StatsService {
    private final Plugin plugin;
    private final File statsFile;
    private final File logFile;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private FileConfiguration stats;
    private FileConfiguration logs;

    public StatsService(Plugin plugin) {
        this.plugin = plugin;
        this.statsFile = new File(plugin.getDataFolder(), "stats.yml");
        this.logFile = new File(plugin.getDataFolder(), "logs.yml");
        this.stats = YamlConfiguration.loadConfiguration(statsFile);
        this.logs = YamlConfiguration.loadConfiguration(logFile);
    }

    public void recordAnnouncement(String id, int recipients) {
        String base = "announcements." + id;
        stats.set(base + ".sent", stats.getInt(base + ".sent", 0) + 1);
        stats.set(base + ".last-sent", now());
        stats.set(base + ".last-recipients", recipients);
        saveStatsAsync();
    }

    public void recordBroadcast(String sender, String type, String message, int recipients) {
        String key = String.valueOf(System.currentTimeMillis());
        logs.set("broadcasts." + key + ".sender", sender);
        logs.set("broadcasts." + key + ".type", type);
        logs.set("broadcasts." + key + ".message", message);
        logs.set("broadcasts." + key + ".recipients", recipients);
        logs.set("broadcasts." + key + ".time", now());
        saveLogsAsync();
    }

    public int sentCount(String id) {
        return stats.getInt("announcements." + id + ".sent", 0);
    }

    public String lastSent(String id) {
        return stats.getString("announcements." + id + ".last-sent", "never");
    }

    private String now() {
        return LocalDateTime.now().format(formatter);
    }

    private void saveStatsAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> save(stats, statsFile));
    }

    private void saveLogsAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> save(logs, logFile));
    }

    private void save(FileConfiguration configuration, File file) {
        try {
            configuration.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("Could not save " + file.getName() + ": " + exception.getMessage());
        }
    }
}
