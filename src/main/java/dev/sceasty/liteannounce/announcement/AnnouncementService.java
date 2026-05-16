package dev.sceasty.liteannounce.announcement;

import dev.sceasty.liteannounce.api.event.AnnouncementSendEvent;
import dev.sceasty.liteannounce.hook.PlaceholderHook;
import dev.sceasty.liteannounce.storage.PlayerSettingsService;
import dev.sceasty.liteannounce.storage.StatsService;
import dev.sceasty.liteannounce.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;

public final class AnnouncementService {
    private final Plugin plugin;
    private final PlaceholderHook placeholderHook;
    private final PlayerSettingsService playerSettingsService;
    private final StatsService statsService;
    private final Random random = new Random();
    private final List<Announcement> announcements = new ArrayList<>();
    private BukkitTask schedulerTask;
    private int currentIndex;
    private String lastRandomId = "";

    public AnnouncementService(Plugin plugin, PlaceholderHook placeholderHook, PlayerSettingsService playerSettingsService, StatsService statsService) {
        this.plugin = plugin;
        this.placeholderHook = placeholderHook;
        this.playerSettingsService = playerSettingsService;
        this.statsService = statsService;
    }

    public void reload() {
        announcements.clear();
        ConfigurationSection root = plugin.getConfig().getConfigurationSection("announcements");
        if (root == null) {
            return;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section != null) {
                announcements.add(new Announcement(id, section));
            }
        }
    }

    public void start() {
        stop();
        int interval = Math.max(5, plugin.getConfig().getInt("settings.interval-seconds", 60));
        schedulerTask = Bukkit.getScheduler().runTaskTimer(plugin, this::runNext, interval * 20L, interval * 20L);
    }

    public void stop() {
        if (schedulerTask != null) {
            schedulerTask.cancel();
            schedulerTask = null;
        }
    }

    public void runNext() {
        selectNext().ifPresent(announcement -> send(announcement, Bukkit.getOnlinePlayers()));
    }

    public Optional<Announcement> find(String id) {
        return announcements.stream().filter(announcement -> announcement.id().equalsIgnoreCase(id)).findFirst();
    }

    public List<Announcement> announcements() {
        return List.copyOf(announcements);
    }

    public void send(Announcement announcement, Collection<? extends Player> players) {
        AnnouncementSendEvent event = new AnnouncementSendEvent(announcement, players);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }
        int recipients = 0;
        for (Player player : event.getRecipients()) {
            if (canReceive(player, announcement)) {
                sendToPlayer(player, announcement);
                recipients++;
            }
        }
        statsService.recordAnnouncement(announcement.id(), recipients);
    }

    public void sendToPlayer(Player player, Announcement announcement) {
        ConfigurationSection section = announcement.section();
        if (section.getBoolean("chat.enabled", false)) {
            sendChat(player, section);
        }
        if (section.getBoolean("title.enabled", false)) {
            String title = TextUtil.color(placeholderHook.apply(player, section.getString("title.title", "")));
            String subtitle = TextUtil.color(placeholderHook.apply(player, section.getString("title.subtitle", "")));
            player.showTitle(net.kyori.adventure.title.Title.title(TextUtil.component(title), TextUtil.component(subtitle)));
        }
        if (section.getBoolean("actionbar.enabled", false)) {
            player.sendActionBar(TextUtil.component(placeholderHook.apply(player, section.getString("actionbar.message", ""))));
        }
        if (section.getBoolean("bossbar.enabled", false)) {
            sendBossBar(player, section);
        }
        if (section.getBoolean("sound.enabled", false)) {
            playSound(player, section);
        }
    }

    public void broadcast(String type, String message) {
        String normalized = type.toLowerCase(Locale.ROOT);
        for (Player player : Bukkit.getOnlinePlayers()) {
            String parsed = TextUtil.color(placeholderHook.apply(player, message));
            switch (normalized) {
                case "chat" -> player.sendMessage(TextUtil.component(parsed));
                case "title" -> player.showTitle(net.kyori.adventure.title.Title.title(TextUtil.component(parsed), net.kyori.adventure.text.Component.empty()));
                case "actionbar" -> player.sendActionBar(TextUtil.component(parsed));
                case "bossbar" -> sendTemporaryBossBar(player, parsed, BarColor.PURPLE, BarStyle.SOLID, 5);
                default -> {
                }
            }
        }
    }

    private Optional<Announcement> selectNext() {
        List<Announcement> available = announcements.stream()
                .filter(Announcement::enabled)
                .filter(Announcement::isTimeAllowed)
                .filter(announcement -> Bukkit.getOnlinePlayers().size() >= announcement.minOnline())
                .toList();
        if (available.isEmpty()) {
            return Optional.empty();
        }

        String mode = plugin.getConfig().getString("settings.mode", "sequential").toLowerCase(Locale.ROOT);
        if (mode.equals("random")) {
            return Optional.of(selectWeightedRandom(available));
        }

        Announcement announcement = available.get(currentIndex % available.size());
        currentIndex++;
        return Optional.of(announcement);
    }

    private Announcement selectWeightedRandom(List<Announcement> available) {
        boolean noRepeat = plugin.getConfig().getBoolean("settings.no-repeat-random", true);
        List<Announcement> pool = available;
        if (noRepeat && available.size() > 1) {
            pool = available.stream().filter(announcement -> !announcement.id().equals(lastRandomId)).toList();
        }

        int totalWeight = pool.stream().mapToInt(Announcement::weight).sum();
        int value = random.nextInt(totalWeight);
        for (Announcement announcement : pool) {
            value -= announcement.weight();
            if (value < 0) {
                lastRandomId = announcement.id();
                return announcement;
            }
        }
        return pool.get(0);
    }

    private boolean canReceive(Player player, Announcement announcement) {
        String permission = announcement.permission();
        if (permission != null && !permission.isBlank() && !player.hasPermission(permission)) {
            return false;
        }
        List<String> worlds = announcement.worlds();
        return playerSettingsService.isEnabled(player) && (worlds.isEmpty() || worlds.contains(player.getWorld().getName()));
    }

    public StatsService statsService() {
        return statsService;
    }

    private void sendChat(Player player, ConfigurationSection section) {
        String hover = placeholderHook.apply(player, section.getString("chat.hover", ""));
        String clickAction = section.getString("chat.click.action", "");
        String clickValue = placeholderHook.apply(player, section.getString("chat.click.value", ""));
        for (String line : section.getStringList("chat.messages")) {
            String parsed = placeholderHook.apply(player, line);
            player.sendMessage(TextUtil.component(parsed, hover, clickAction, clickValue));
        }
    }

    private void sendBossBar(Player player, ConfigurationSection section) {
        String message = TextUtil.color(placeholderHook.apply(player, section.getString("bossbar.message", "")));
        BarColor color = parseEnum(BarColor.class, section.getString("bossbar.color", "PURPLE"), BarColor.PURPLE);
        BarStyle style = parseEnum(BarStyle.class, section.getString("bossbar.style", "SOLID"), BarStyle.SOLID);
        int seconds = Math.max(1, section.getInt("bossbar.seconds", 5));
        sendTemporaryBossBar(player, message, color, style, seconds);
    }

    private void sendTemporaryBossBar(Player player, String message, BarColor color, BarStyle style, int seconds) {
        BossBar bossBar = Bukkit.createBossBar(message, color, style);
        bossBar.addPlayer(player);
        bossBar.setProgress(1.0);
        for (int tick = 1; tick <= seconds * 20; tick++) {
            int currentTick = tick;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double progress = Math.max(0.0, 1.0 - (currentTick / (seconds * 20.0)));
                bossBar.setProgress(progress);
            }, tick);
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            bossBar.removeAll();
            bossBar.setVisible(false);
        }, seconds * 20L);
    }

    private void playSound(Player player, ConfigurationSection section) {
        String soundName = section.getString("sound.name", plugin.getConfig().getString("settings.default-sound", "BLOCK_NOTE_BLOCK_PLING"));
        float volume = (float) section.getDouble("sound.volume", 1.0);
        float pitch = (float) section.getDouble("sound.pitch", 1.0);
        player.playSound(player.getLocation(), soundName.toLowerCase(Locale.ROOT), volume, pitch);
    }

    private <T extends Enum<T>> T parseEnum(Class<T> enumClass, String value, T fallback) {
        try {
            return Enum.valueOf(enumClass, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }
}
