package com.github.asgard.welcomemotd.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public record ConfigManager(boolean enabled, long delay, boolean legacyColors, List<Motd> motds) {
    public record Motd(String key, String permission, List<String> lines) {}

    public static ConfigManager load(File file) throws IOException, InvalidConfigurationException {
        var config = new YamlConfiguration();
        config.load(file);
        if (config.contains("settings") && !config.isConfigurationSection("settings")) {
            throw new InvalidConfigurationException("Expected a section at settings");
        }
        for (String key : List.of("enabled", "settings.enabled", "settings.convert-legacy-to-modern")) {
            if (config.contains(key) && !config.isBoolean(key)) {
                throw new InvalidConfigurationException("Expected true or false at " + key);
            }
        }
        var messages = new ArrayList<Motd>();
        var section = config.getConfigurationSection("motds");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                var entry = section.getConfigurationSection(key);
                if (entry == null || entry.contains("permission") && !entry.isString("permission")) {
                    throw new InvalidConfigurationException("Invalid entry at motds." + key);
                }
                messages.add(new Motd(key, entry.getString("permission", ""), lines(entry, "message")));
            }
        } else if (config.contains("motds")) {
            throw new InvalidConfigurationException("Expected a section at motds");
        }
        if (messages.isEmpty() && config.contains("motd")) {
            messages.add(new Motd("motd", "", lines(config, "motd")));
        }
        long delay;
        try {
            delay = Long.parseLong(config.getString("settings.delay", "0"));
        } catch (NumberFormatException e) {
            throw new InvalidConfigurationException("Expected a number of ticks at settings.delay");
        }
        return new ConfigManager(config.getBoolean("enabled", config.getBoolean("settings.enabled", true)),
                Math.max(0, delay), config.getBoolean("settings.convert-legacy-to-modern", true), List.copyOf(messages));
    }

    private static List<String> lines(ConfigurationSection section, String key) throws InvalidConfigurationException {
        if (section.isString(key)) return List.of(section.getString(key));
        if (section.get(key) instanceof List<?> list && !list.isEmpty() && list.stream().allMatch(String.class::isInstance)) {
            return List.copyOf(section.getStringList(key));
        }
        throw new InvalidConfigurationException("Missing or invalid message in " + section.getCurrentPath() + "." + key);
    }
}
