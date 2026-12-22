package com.github.asgard.welcomemotd;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import com.github.asgard.welcomemotd.commands.WelcomeMOTDCommand;
import com.github.asgard.welcomemotd.config.ConfigManager;
import com.github.asgard.welcomemotd.utils.MessageUtils;
import com.github.asgard.welcomemotd.utils.Metrics;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public final class WelcomeMOTD extends JavaPlugin implements Listener {
    private volatile ConfigManager settings = new ConfigManager(false, 0, true, List.of());

    @Override
    public void onEnable() {
        var target = getDataFolder().toPath().resolve("config.yml");
        var previous = getDataFolder().toPath().resolveSibling("DreiMotd").resolve("config.yml");
        if (Files.notExists(target) && Files.isRegularFile(previous)) {
            try {
                Files.createDirectories(target.getParent());
                Files.copy(previous, target);
            } catch (IOException e) {
                throw new IllegalStateException("Could not copy the existing config from " + previous, e);
            }
        } else {
            saveDefaultConfig();
        }
        reloadMessages();
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("welcomemotd").setExecutor(new WelcomeMOTDCommand(this));
        new Metrics(this, 25705);
    }

    public ConfigManager settings() {
        return settings;
    }

    public boolean reloadMessages() {
        try {
            settings = ConfigManager.load(new File(getDataFolder(), "config.yml"));
            return true;
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().warning("Could not load config.yml. " + e.getMessage());
            return false;
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var current = settings;
        if (!current.enabled()) return;
        var player = event.getPlayer();
        player.getScheduler().runDelayed(this, task -> {
            var latest = settings;
            if (latest.enabled() && player.isOnline()) MessageUtils.send(player, latest, List.of());
        }, null, Math.max(1, current.delay()));
    }
}
