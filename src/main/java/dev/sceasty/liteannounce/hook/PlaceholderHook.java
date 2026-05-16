package dev.sceasty.liteannounce.hook;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class PlaceholderHook {
    private final boolean enabled;

    public PlaceholderHook(Plugin plugin) {
        this.enabled = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
        if (enabled) {
            plugin.getLogger().info("PlaceholderAPI support enabled.");
        }
    }

    public String apply(Player player, String text) {
        String parsed = text
                .replace("%player%", player.getName())
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%max_players%", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("%world%", player.getWorld().getName());
        if (enabled) {
            return PlaceholderAPI.setPlaceholders(player, parsed);
        }
        return parsed;
    }
}
