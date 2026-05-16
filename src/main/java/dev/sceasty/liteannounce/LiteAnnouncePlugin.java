package dev.sceasty.liteannounce;

import dev.sceasty.liteannounce.api.LiteAnnounceAPI;
import dev.sceasty.liteannounce.announcement.AnnouncementService;
import dev.sceasty.liteannounce.command.LiteAnnounceCommand;
import dev.sceasty.liteannounce.config.ConfigUpdater;
import dev.sceasty.liteannounce.gui.AnnouncementGui;
import dev.sceasty.liteannounce.hook.PlaceholderHook;
import dev.sceasty.liteannounce.storage.PlayerSettingsService;
import dev.sceasty.liteannounce.storage.StatsService;
import dev.sceasty.liteannounce.util.TextUtil;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class LiteAnnouncePlugin extends JavaPlugin {
    private AnnouncementService announcementService;
    private AnnouncementGui announcementGui;
    private PlayerSettingsService playerSettingsService;
    private StatsService statsService;
    private FileConfiguration messages;

    @Override
    public void onEnable() {
        printAsciiArt();
        saveDefaultConfig();
        new ConfigUpdater(this).update();
        saveResource("messages.yml", false);
        reloadMessages();

        PlaceholderHook placeholderHook = new PlaceholderHook(this);
        playerSettingsService = new PlayerSettingsService(this);
        statsService = new StatsService(this);
        announcementService = new AnnouncementService(this, placeholderHook, playerSettingsService, statsService);
        announcementService.reload();
        announcementService.start();
        LiteAnnounceAPI.init(this);
        announcementGui = new AnnouncementGui(this, announcementService);
        getServer().getPluginManager().registerEvents(announcementGui, this);

        PluginCommand pluginCommand = getCommand("liteannounce");
        if (pluginCommand != null) {
            LiteAnnounceCommand command = new LiteAnnounceCommand(this, announcementService);
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }
    }

    @Override
    public void onDisable() {
        if (announcementService != null) {
            announcementService.stop();
        }
        getServer().getConsoleSender().sendMessage(TextUtil.color("&5[SceastyDEV] &fPlugin disabled."));
    }

    public void reloadPlugin() {
        reloadConfig();
        reloadMessages();
        announcementService.reload();
        announcementService.start();
    }

    public String message(String path) {
        return TextUtil.color(messages.getString("messages." + path, "&cMissing message: " + path));
    }

    public String message(String path, String placeholder, String value) {
        return message(path).replace(placeholder, value);
    }

    public PlayerSettingsService playerSettingsService() {
        return playerSettingsService;
    }

    public StatsService statsService() {
        return statsService;
    }

    public AnnouncementGui announcementGui() {
        return announcementGui;
    }

    public AnnouncementService announcementService() {
        return announcementService;
    }

    private void reloadMessages() {
        messages = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "messages.yml"));
    }

    private void printAsciiArt() {
        String[] lines = {
                "&5 ███████╗ ██████╗███████╗ █████╗ ███████╗████████╗██╗   ██╗",
                "&5 ██╔════╝██╔════╝██╔════╝██╔══██╗██╔════╝╚══██╔══╝╚██╗ ██╔╝",
                "&5 ███████╗██║     █████╗  ███████║███████╗   ██║    ╚████╔╝  ",
                "&5 ╚════██║██║     ██╔══╝  ██╔══██║╚════██║   ██║     ╚██╔╝   ",
                "&5 ███████║╚██████╗███████╗██║  ██║███████║   ██║      ██║    ",
                "&5 ╚══════╝ ╚═════╝╚══════╝╚═╝  ╚═╝╚══════╝   ╚═╝      ╚═╝   ",
                "&d                    ██████╗ ███████╗██╗   ██╗                ",
                "&d                    ██╔══██╗██╔════╝██║   ██║                ",
                "&d                    ██║  ██║█████╗  ██║   ██║                ",
                "&d                    ██║  ██║██╔══╝  ╚██╗ ██╔╝                ",
                "&d                    ██████╔╝███████╗ ╚████╔╝                 ",
                "&d                    ╚═════╝ ╚══════╝  ╚═══╝                  "
        };
        for (String line : lines) {
            getServer().getConsoleSender().sendMessage(TextUtil.color(line));
        }
    }

}
