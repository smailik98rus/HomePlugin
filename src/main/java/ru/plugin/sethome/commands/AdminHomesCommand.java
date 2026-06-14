package ru.plugin.sethome.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import ru.plugin.sethome.SetHomePlugin;
import ru.plugin.sethome.models.Home;

import java.util.*;

public class AdminHomesCommand implements CommandExecutor, TabCompleter {

    private final SetHomePlugin plugin;

    public AdminHomesCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("sethomesjsl.admin")) {
            sender.sendMessage(plugin.getMessage("no-permission"));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(SetHomePlugin.colorize("&cUsage: /adminhomes <player>"));
            return true;
        }

        OfflinePlayer target = getOfflinePlayer(args[0]);
        if (target == null) {
            sender.sendMessage(plugin.getMessage("admin-player-not-found", "%player%", args[0]));
            return true;
        }

        Map<String, Home> playerHomes = plugin.getHomeManager().getHomesByUUID(target.getUniqueId());

        if (playerHomes.isEmpty()) {
            sender.sendMessage(plugin.getMessage("admin-no-homes", "%player%", target.getName()));
            return true;
        }

        sender.sendMessage(plugin.getMessage("admin-homes-list",
                "%player%", target.getName(),
                "%count%", String.valueOf(playerHomes.size()),
                "%homes%", SetHomePlugin.colorize(String.join("&7, &e", playerHomes.keySet()))));

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("sethomesjsl.admin")) return new ArrayList<>();
        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            String input = args[0].toLowerCase();
            for (org.bukkit.entity.Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(input)) names.add(p.getName());
            }
            return names;
        }
        return new ArrayList<>();
    }

    @SuppressWarnings("deprecation")
    private OfflinePlayer getOfflinePlayer(String name) {
        for (org.bukkit.entity.Player p : Bukkit.getOnlinePlayers()) {
            if (p.getName().equalsIgnoreCase(name)) return p;
        }
        OfflinePlayer op = Bukkit.getOfflinePlayer(name);
        return op.hasPlayedBefore() ? op : null;
    }
}
