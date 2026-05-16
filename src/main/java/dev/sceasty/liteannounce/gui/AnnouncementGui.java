package dev.sceasty.liteannounce.gui;

import dev.sceasty.liteannounce.LiteAnnouncePlugin;
import dev.sceasty.liteannounce.announcement.Announcement;
import dev.sceasty.liteannounce.announcement.AnnouncementService;
import dev.sceasty.liteannounce.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AnnouncementGui implements Listener {
    private final LiteAnnouncePlugin plugin;
    private final AnnouncementService announcementService;
    private final Map<UUID, Integer> pages = new HashMap<>();

    public AnnouncementGui(LiteAnnouncePlugin plugin, AnnouncementService announcementService) {
        this.plugin = plugin;
        this.announcementService = announcementService;
    }

    public void open(Player player) {
        open(player, pages.getOrDefault(player.getUniqueId(), 0));
    }

    public void open(Player player, int page) {
        List<Announcement> announcements = announcementService.announcements();
        int maxPage = Math.max(0, (int) Math.ceil(announcements.size() / 45.0) - 1);
        int safePage = Math.max(0, Math.min(page, maxPage));
        pages.put(player.getUniqueId(), safePage);

        Inventory inventory = Bukkit.createInventory(null, 54, TextUtil.color("&5LiteAnnounce &8- &fManager &7(" + (safePage + 1) + "/" + (maxPage + 1) + ")"));
        int start = safePage * 45;
        int end = Math.min(start + 45, announcements.size());
        for (int i = start; i < end; i++) {
            Announcement announcement = announcements.get(i);
            Material material = announcement.enabled() ? Material.LIME_DYE : Material.GRAY_DYE;
            inventory.setItem(i - start, item(material, "&d" + announcement.id(), List.of(
                    "&7Status: " + (announcement.enabled() ? "&aenabled" : "&cdisabled"),
                    "&7Weight: &f" + announcement.weight(),
                    "&7Sent: &f" + announcementService.statsService().sentCount(announcement.id()),
                    "&7Last sent: &f" + announcementService.statsService().lastSent(announcement.id()),
                    "",
                    "&eLeft click &7to preview.",
                    "&eRight click &7to toggle."
            )));
        }
        inventory.setItem(45, item(Material.ARROW, "&ePrevious Page", List.of("&7Click to go back.")));
        inventory.setItem(49, item(Material.NETHER_STAR, "&aReload Plugin", List.of("&7Click to reload configuration.")));
        inventory.setItem(53, item(Material.ARROW, "&eNext Page", List.of("&7Click to continue.")));
        player.openInventory(inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().startsWith(TextUtil.color("&5LiteAnnounce &8- &fManager"))) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        int slot = event.getRawSlot();
        int page = pages.getOrDefault(player.getUniqueId(), 0);
        if (slot == 45) {
            open(player, page - 1);
            return;
        }
        if (slot == 49) {
            plugin.reloadPlugin();
            player.sendMessage(plugin.message("reload"));
            open(player, page);
            return;
        }
        if (slot == 53) {
            open(player, page + 1);
            return;
        }
        List<Announcement> announcements = announcementService.announcements();
        int index = (page * 45) + slot;
        if (slot < 0 || slot >= 45 || index >= announcements.size()) {
            return;
        }
        Announcement announcement = announcements.get(index);
        if (event.isLeftClick()) {
            announcementService.sendToPlayer(player, announcement);
        } else if (event.isRightClick()) {
            boolean nextState = !announcement.enabled();
            plugin.getConfig().set("announcements." + announcement.id() + ".enabled", nextState);
            plugin.saveConfig();
            plugin.reloadPlugin();
            player.sendMessage(plugin.message("toggled").replace("%id%", announcement.id()).replace("%state%", nextState ? "enabled" : "disabled"));
            open(player, page);
        }
    }

    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta meta = itemStack.getItemMeta();
        meta.setDisplayName(TextUtil.color(name));
        List<String> coloredLore = new ArrayList<>();
        for (String line : lore) {
            coloredLore.add(TextUtil.color(line));
        }
        meta.setLore(coloredLore);
        itemStack.setItemMeta(meta);
        return itemStack;
    }
}
