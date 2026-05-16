package dev.sceasty.liteannounce.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextUtil {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder().character('&').hexColors().build();
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    private TextUtil() {
    }

    public static String color(String text) {
        if (text == null) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', convertHex(text));
    }

    public static List<String> color(List<String> lines) {
        return lines.stream().map(TextUtil::color).toList();
    }

    public static Component component(String text) {
        if (text == null) {
            return Component.empty();
        }
        if (text.contains("<") && text.contains(">")) {
            return MINI_MESSAGE.deserialize(text);
        }
        return LEGACY.deserialize(convertHex(text));
    }

    public static Component component(String text, String hover, String clickAction, String clickValue) {
        Component component = component(text);
        if (hover != null && !hover.isBlank()) {
            component = component.hoverEvent(HoverEvent.showText(component(hover)));
        }
        if (clickAction != null && clickValue != null && !clickAction.isBlank() && !clickValue.isBlank()) {
            component = switch (clickAction.toLowerCase()) {
                case "open_url", "url" -> component.clickEvent(ClickEvent.openUrl(clickValue));
                case "run_command", "run" -> component.clickEvent(ClickEvent.runCommand(clickValue));
                case "suggest_command", "suggest" -> component.clickEvent(ClickEvent.suggestCommand(clickValue));
                case "copy_to_clipboard", "copy" -> component.clickEvent(ClickEvent.copyToClipboard(clickValue));
                default -> component;
            };
        }
        return component;
    }

    public static String stripColor(String text) {
        return ChatColor.stripColor(color(text));
    }

    private static String convertHex(String text) {
        Matcher matcher = HEX_PATTERN.matcher(text);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(builder, "&x&" + matcher.group(1).charAt(0) + "&" + matcher.group(1).charAt(1) + "&" + matcher.group(1).charAt(2) + "&" + matcher.group(1).charAt(3) + "&" + matcher.group(1).charAt(4) + "&" + matcher.group(1).charAt(5));
        }
        matcher.appendTail(builder);
        return builder.toString();
    }
}
