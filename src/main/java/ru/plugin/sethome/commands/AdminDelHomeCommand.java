package ru.plugin.sethome.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;

import java.util.*;

public class AdminDelHomeCommand implements CommandExecutor, TabCompleter {

    private final SetHomePlugin plugin;

    public AdminDelHomeCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("sethomesjsl.admin")) {
            sender.sendMessage(plugin.getMessage("no-permission"));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(SetHomePlugin.colorize("&cUsage: /admindelhome <player> <home|*>"));
            return true;
        }

        OfflinePlayer target = getOfflinePlayer(args[0]);
        if (target == null) {
            sender.sendMessage(plugin.getMessage("admin-player-not-found", "%player%", args[0]));
            return true;
        }

        String homeName = args[1];

        // Удалить все дома
        if (homeName.equals("*")) {
            int count = plugin.getHomeManager().deleteAllHomesByUUID(target.getUniqueId());
            if (count == 0) {
                sender.sendMessage(plugin.getMessage("admin-no-homes", "%player%", target.getName()));
            } else {
                sender.sendMessage(plugin.getMessage("admin-all-homes-deleted",
                        "%player%", target.getName(),
                        "%count%", String.valueOf(count)));
            }
            return true;
        }

        // Удалить конкретный дом
        boolean deleted = plugin.getHomeManager().deleteHomeByUUID(target.getUniqueId(), homeName);
        if (deleted) {
            sender.sendMessage(plugin.getMessage("admin-home-deleted",
                    "%name%", homeName,
                    "%player%", target.getName()));
        } else {
            sender.sendMessage(plugin.getMessage("admin-home-not-found",
                    "%player%", target.getName(),
                    "%name%", homeName));
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("sethomesjsl.admin")) return new ArrayList<>();

        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            String input = args[0].toLowerCase();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(input)) names.add(p.getName());
            }
            return names;
        }

        if (args.length == 2) {
            OfflinePlayer target = getOfflinePlayer(args[0]);
            if (target == null) return new ArrayList<>();
            List<String> homes = new ArrayList<>();
            homes.add("*");
            String input = args[1].toLowerCase();
            for (String name : plugin.getHomeManager().getHomesByUUID(target.getUniqueId()).keySet()) {
                if (name.startsWith(input)) homes.add(name);
            }
            return homes;
        }

        return new ArrayList<>();
    }

    @SuppressWarnings("deprecation")
    private OfflinePlayer getOfflinePlayer(String name) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getName().equalsIgnoreCase(name)) return p;
        }
        OfflinePlayer op = Bukkit.getOfflinePlayer(name);
        return op.hasPlayedBefore() ? op : null;
    }
}
