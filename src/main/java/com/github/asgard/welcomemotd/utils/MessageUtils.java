package com.github.asgard.welcomemotd.utils;

import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import com.github.asgard.welcomemotd.config.ConfigManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

public final class MessageUtils {
    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Pattern COLOR = Pattern.compile("(?i)[&§](#[0-9a-f]{6}|[0-9a-fk-or])");
    private static final String CODES = "0123456789abcdefklmnor";
    private static final String[] TAGS = {
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray",
            "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white",
            "obf", "b", "st", "u", "i", "reset"
    };

    public static void send(Player player, ConfigManager config, List<String> filter) {
        var now = LocalDateTime.now();
        boolean papi = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
        var tags = TagResolver.resolver(
                Placeholder.unparsed("player", player.getName()),
                Placeholder.component("displayname", player.displayName()),
                Placeholder.unparsed("world", player.getWorld().getName()),
                Placeholder.unparsed("online_players", String.valueOf(Bukkit.getOnlinePlayers().size())),
                Placeholder.unparsed("max_players", String.valueOf(Bukkit.getMaxPlayers())),
                Placeholder.unparsed("server_name", Bukkit.getServer().getName()),
                Placeholder.unparsed("server_version", Bukkit.getServer().getVersion()),
                Placeholder.unparsed("time", now.format(TIME)),
                Placeholder.unparsed("date", now.toLocalDate().toString())
        );
        for (var entry : config.motds()) {
            String permission = entry.permission();
            if (!permission.isEmpty() && (!player.hasPermission(permission)
                    || !filter.isEmpty() && !filter.contains(permission))) continue;
            for (String line : entry.lines()) {
                String text = papi ? PlaceholderAPI.setPlaceholders(player, line) : line;
                player.sendMessage(MINI.deserialize(config.legacyColors() ? convertLegacyColors(text) : text, tags));
            }
        }
    }

    static String convertLegacyColors(String text) {
        return COLOR.matcher(text).replaceAll(match -> {
            String code = match.group(1);
            int index = CODES.indexOf(Character.toLowerCase(code.charAt(0)));
            return "<" + (index < 0 ? code : TAGS[index]) + ">";
        });
    }
}
