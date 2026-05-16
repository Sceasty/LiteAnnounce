package dev.sceasty.liteannounce.api;

import dev.sceasty.liteannounce.LiteAnnouncePlugin;
import dev.sceasty.liteannounce.announcement.Announcement;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Optional;

public final class LiteAnnounceAPI {
    private static LiteAnnouncePlugin plugin;

    private LiteAnnounceAPI() {
    }

    public static void init(LiteAnnouncePlugin liteAnnouncePlugin) {
        plugin = liteAnnouncePlugin;
    }

    public static Optional<Announcement> getAnnouncement(String id) {
        ensureReady();
        return plugin.announcementService().find(id);
    }

    public static void sendAnnouncement(String id) {
        ensureReady();
        plugin.announcementService().find(id).ifPresent(announcement -> plugin.announcementService().send(announcement, Bukkit.getOnlinePlayers()));
    }

    public static void sendAnnouncement(String id, Collection<? extends Player> players) {
        ensureReady();
        plugin.announcementService().find(id).ifPresent(announcement -> plugin.announcementService().send(announcement, players));
    }

    public static void broadcast(String type, String message) {
        ensureReady();
        plugin.announcementService().broadcast(type, message);
    }

    private static void ensureReady() {
        if (plugin == null || !plugin.isEnabled()) {
            throw new IllegalStateException("LiteAnnounceAPI is not ready.");
        }
    }
}
