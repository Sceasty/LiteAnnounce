package dev.sceasty.liteannounce.announcement;

import org.bukkit.configuration.ConfigurationSection;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

public final class Announcement {
    private final String id;
    private final ConfigurationSection section;

    public Announcement(String id, ConfigurationSection section) {
        this.id = id;
        this.section = section;
    }

    public String id() {
        return id;
    }

    public boolean enabled() {
        return section.getBoolean("enabled", true);
    }

    public int weight() {
        return Math.max(1, section.getInt("weight", 1));
    }

    public String permission() {
        return section.getString("permission", "");
    }

    public List<String> worlds() {
        return section.getStringList("worlds");
    }

    public int minOnline() {
        return section.getInt("min-online", 0);
    }

    public boolean isTimeAllowed() {
        ConfigurationSection time = section.getConfigurationSection("time");
        if (time == null || !time.getBoolean("enabled", false)) {
            return true;
        }

        if (!isDayAllowed(time) || !isDateAllowed(time) || !isExactTimeAllowed(time)) {
            return false;
        }

        LocalTime now = LocalTime.now();
        LocalTime from = LocalTime.parse(time.getString("from", "00:00"));
        LocalTime to = LocalTime.parse(time.getString("to", "23:59"));
        if (from.isBefore(to) || from.equals(to)) {
            return !now.isBefore(from) && !now.isAfter(to);
        }
        return !now.isBefore(from) || !now.isAfter(to);
    }

    private boolean isDayAllowed(ConfigurationSection time) {
        List<String> days = time.getStringList("days");
        if (days.isEmpty()) {
            return true;
        }
        DayOfWeek current = LocalDate.now().getDayOfWeek();
        return days.stream().map(day -> day.toUpperCase(Locale.ROOT)).anyMatch(day -> day.equals(current.name()));
    }

    private boolean isDateAllowed(ConfigurationSection time) {
        List<String> dates = time.getStringList("dates");
        if (dates.isEmpty()) {
            return true;
        }
        String current = LocalDate.now().toString();
        return dates.contains(current);
    }

    private boolean isExactTimeAllowed(ConfigurationSection time) {
        List<String> exactTimes = time.getStringList("exact-times");
        if (exactTimes.isEmpty()) {
            return true;
        }
        String current = LocalTime.now().withSecond(0).withNano(0).toString();
        return exactTimes.contains(current);
    }

    public ConfigurationSection section() {
        return section;
    }
}
