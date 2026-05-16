package dev.sceasty.liteannounce.command;

import dev.sceasty.liteannounce.LiteAnnouncePlugin;
import dev.sceasty.liteannounce.announcement.Announcement;
import dev.sceasty.liteannounce.announcement.AnnouncementService;
import dev.sceasty.liteannounce.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class LiteAnnounceCommand implements CommandExecutor, TabCompleter {
    private final LiteAnnouncePlugin plugin;
    private final AnnouncementService announcementService;

    public LiteAnnounceCommand(LiteAnnouncePlugin plugin, AnnouncementService announcementService) {
        this.plugin = plugin;
        this.announcementService = announcementService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase(Locale.ROOT);
        switch (subCommand) {
            case "reload" -> reload(sender);
            case "gui" -> gui(sender);
            case "list" -> list(sender);
            case "info" -> info(sender, args);
            case "announce" -> announce(sender, args);
            case "preview" -> preview(sender, args);
            case "toggle" -> toggle(sender, args);
            case "settings" -> settings(sender, args);
            case "broadcast" -> broadcast(sender, args);
            case "scheduler" -> scheduler(sender, args);
            default -> sender.sendMessage(plugin.message("unknown-command"));
        }
        return true;
    }

    private void reload(CommandSender sender) {
        if (!hasPermission(sender, "liteannounce.reload")) {
            return;
        }
        plugin.reloadPlugin();
        sender.sendMessage(plugin.message("reload"));
    }

    private void gui(CommandSender sender) {
        if (!hasPermission(sender, "liteannounce.gui")) {
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.message("player-only"));
            return;
        }
        plugin.announcementGui().open(player);
    }

    private void list(CommandSender sender) {
        if (!hasPermission(sender, "liteannounce.list")) {
            return;
        }
        sender.sendMessage(TextUtil.color("&5&lLiteAnnounce &8- &fAnnouncements"));
        for (Announcement announcement : announcementService.announcements()) {
            String state = announcement.enabled() ? "&aenabled" : "&cdisabled";
            sender.sendMessage(TextUtil.color("&8- &d" + announcement.id() + " &7(" + state + "&7)"));
        }
    }

    private void announce(CommandSender sender, String[] args) {
        if (!hasPermission(sender, "liteannounce.announce")) {
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.message("usage-announce"));
            return;
        }
        Announcement announcement = findOrMessage(sender, args[1]);
        if (announcement == null) {
            return;
        }
        announcementService.send(announcement, Bukkit.getOnlinePlayers());
        sender.sendMessage(plugin.message("announce-sent").replace("%id%", announcement.id()));
    }

    private void info(CommandSender sender, String[] args) {
        if (!hasPermission(sender, "liteannounce.info")) {
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.message("usage-info"));
            return;
        }
        Announcement announcement = findOrMessage(sender, args[1]);
        if (announcement == null) {
            return;
        }
        sender.sendMessage(TextUtil.color("&5&lLiteAnnounce &8- &fAnnouncement Info"));
        sender.sendMessage(TextUtil.color("&8- &fID: &d" + announcement.id()));
        sender.sendMessage(TextUtil.color("&8- &fState: " + (announcement.enabled() ? "&aenabled" : "&cdisabled")));
        sender.sendMessage(TextUtil.color("&8- &fWeight: &d" + announcement.weight()));
        sender.sendMessage(TextUtil.color("&8- &fPermission: &d" + (announcement.permission().isBlank() ? "none" : announcement.permission())));
        sender.sendMessage(TextUtil.color("&8- &fMinimum online: &d" + announcement.minOnline()));
        sender.sendMessage(TextUtil.color("&8- &fWorlds: &d" + (announcement.worlds().isEmpty() ? "all" : String.join(", ", announcement.worlds()))));
        sender.sendMessage(TextUtil.color("&8- &fSent count: &d" + announcementService.statsService().sentCount(announcement.id())));
        sender.sendMessage(TextUtil.color("&8- &fLast sent: &d" + announcementService.statsService().lastSent(announcement.id())));
    }

    private void preview(CommandSender sender, String[] args) {
        if (!hasPermission(sender, "liteannounce.preview")) {
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.message("player-only"));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.message("usage-preview"));
            return;
        }
        Announcement announcement = findOrMessage(sender, args[1]);
        if (announcement != null) {
            announcementService.sendToPlayer(player, announcement);
        }
    }

    private void toggle(CommandSender sender, String[] args) {
        if (!hasPermission(sender, "liteannounce.toggle")) {
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(plugin.message("usage-toggle"));
            return;
        }
        Announcement announcement = findOrMessage(sender, args[1]);
        if (announcement == null) {
            return;
        }
        boolean nextState = !announcement.enabled();
        plugin.getConfig().set("announcements." + announcement.id() + ".enabled", nextState);
        plugin.saveConfig();
        plugin.reloadPlugin();
        sender.sendMessage(plugin.message("toggled").replace("%id%", announcement.id()).replace("%state%", nextState ? "enabled" : "disabled"));
    }

    private void broadcast(CommandSender sender, String[] args) {
        if (!hasPermission(sender, "liteannounce.broadcast")) {
            return;
        }
        if (args.length < 3) {
            sender.sendMessage(plugin.message("usage-broadcast"));
            return;
        }
        String type = args[1].toLowerCase(Locale.ROOT);
        if (!List.of("chat", "title", "actionbar", "bossbar").contains(type)) {
            sender.sendMessage(plugin.message("invalid-type"));
            return;
        }
        String message = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        announcementService.broadcast(type, message);
        plugin.statsService().recordBroadcast(sender.getName(), type, message, Bukkit.getOnlinePlayers().size());
        sender.sendMessage(plugin.message("broadcast"));
    }

    private void settings(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.message("player-only"));
            return;
        }
        if (args.length < 2 || !args[1].equalsIgnoreCase("toggle")) {
            sender.sendMessage(plugin.message("usage-settings"));
            return;
        }
        boolean enabled = plugin.playerSettingsService().toggle(player);
        sender.sendMessage(plugin.message(enabled ? "player-toggle-on" : "player-toggle-off"));
    }

    private void scheduler(CommandSender sender, String[] args) {
        if (!hasPermission(sender, "liteannounce.admin")) {
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(TextUtil.color("&cUsage: /liteannounce scheduler <start/stop>"));
            return;
        }
        if (args[1].equalsIgnoreCase("start")) {
            announcementService.start();
            sender.sendMessage(plugin.message("scheduler-started"));
        } else if (args[1].equalsIgnoreCase("stop")) {
            announcementService.stop();
            sender.sendMessage(plugin.message("scheduler-stopped"));
        } else {
            sender.sendMessage(TextUtil.color("&cUsage: /liteannounce scheduler <start/stop>"));
        }
    }

    private Announcement findOrMessage(CommandSender sender, String id) {
        return announcementService.find(id).orElseGet(() -> {
            sender.sendMessage(plugin.message("not-found", "%id%", id));
            return null;
        });
    }

    private boolean hasPermission(CommandSender sender, String permission) {
        if (sender.hasPermission(permission) || sender.hasPermission("liteannounce.admin")) {
            return true;
        }
        sender.sendMessage(plugin.message("no-permission"));
        return false;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(TextUtil.color("&5&lLiteAnnounce &8- &fCommand Help"));
        sender.sendMessage(TextUtil.color("&d/la reload &8- &fReload the plugin."));
        sender.sendMessage(TextUtil.color("&d/la gui &8- &fOpen the manager GUI."));
        sender.sendMessage(TextUtil.color("&d/la list &8- &fList announcements."));
        sender.sendMessage(TextUtil.color("&d/la info <id> &8- &fShow announcement details."));
        sender.sendMessage(TextUtil.color("&d/la announce <id> &8- &fSend an announcement to everyone."));
        sender.sendMessage(TextUtil.color("&d/la preview <id> &8- &fPreview an announcement."));
        sender.sendMessage(TextUtil.color("&d/la toggle <id> &8- &fEnable or disable an announcement."));
        sender.sendMessage(TextUtil.color("&d/la settings toggle &8- &fToggle personal announcements."));
        sender.sendMessage(TextUtil.color("&d/la broadcast <type> <message> &8- &fSend an instant broadcast."));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return filter(List.of("help", "reload", "gui", "list", "info", "announce", "preview", "toggle", "settings", "broadcast", "scheduler"), args[0]);
        }
        if (args.length == 2 && List.of("info", "announce", "preview", "toggle").contains(args[0].toLowerCase(Locale.ROOT))) {
            return filter(announcementService.announcements().stream().map(Announcement::id).toList(), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("broadcast")) {
            return filter(List.of("chat", "title", "actionbar", "bossbar"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("scheduler")) {
            return filter(List.of("start", "stop"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("settings")) {
            return filter(List.of("toggle"), args[1]);
        }
        return List.of();
    }

    private List<String> filter(List<String> values, String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(value);
            }
        }
        return result;
    }
}
