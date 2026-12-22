package com.github.asgard.welcomemotd.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import com.github.asgard.welcomemotd.WelcomeMOTD;
import com.github.asgard.welcomemotd.utils.MessageUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public record WelcomeMOTDCommand(WelcomeMOTD plugin) implements TabExecutor {
    private static final List<String> COMMANDS = List.of("reload", "test", "list");

    private boolean allowed(CommandSender sender, String action) {
        String node = "welcomemotd." + action;
        String previous = "dreimotd." + action;
        return sender.isPermissionSet(node) || !sender.isPermissionSet(previous)
                ? sender.hasPermission(node) : sender.hasPermission(previous);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = switch (args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT)) {
            case "reload", "rl" -> "reload";
            case "list", "ls" -> "list";
            case "test" -> "test";
            default -> "";
        };
        if (action.isEmpty()) {
            sender.sendMessage("/" + label + " reload | list | test [-p <permissions>]");
        } else if (!allowed(sender, action)) {
            sender.sendMessage("You don't have permission to do that.");
        } else if (action.equals("reload")) {
            sender.sendMessage(plugin.reloadMessages() ? "Config reloaded." : "Reload failed. Check the console.");
        } else if (action.equals("list")) {
            var entries = plugin.settings().motds();
            sender.sendMessage("MOTDs (" + entries.size() + ")");
            for (var entry : entries) {
                String permission = entry.permission().isEmpty() ? "everyone" : entry.permission();
                sender.sendMessage(entry.key() + " (" + permission + ") " + entry.lines().getFirst());
            }
        } else if (!(sender instanceof Player player)) {
            sender.sendMessage("Run this command in game.");
        } else if (args.length == 1) {
            MessageUtils.send(player, plugin.settings(), List.of());
        } else if (args.length > 2 && args[1].equalsIgnoreCase("-p")) {
            MessageUtils.send(player, plugin.settings(), Arrays.asList(args).subList(2, args.length));
        } else {
            sender.sendMessage("/" + label + " test -p <permissions>");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return COMMANDS.stream().filter(name -> name.startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .filter(name -> allowed(sender, name)).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("test") && allowed(sender, "test")) {
            return List.of("-p");
        }
        return List.of();
    }
}
