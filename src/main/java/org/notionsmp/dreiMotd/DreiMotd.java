package org.notionsmp.dreiMotd;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.notionsmp.dreiMotd.commands.DreiMotdCommand;
import org.notionsmp.dreiMotd.config.ConfigManager;
import org.notionsmp.dreiMotd.utils.MessageUtils;
import org.notionsmp.dreiMotd.utils.Metrics;

import java.io.File;
import java.io.IOException;
import java.util.List;

public final class DreiMotd extends JavaPlugin implements Listener {
    private volatile ConfigManager settings = new ConfigManager(false, 0, true, List.of());

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadMessages();
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("dreimotd").setExecutor(new DreiMotdCommand(this));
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
