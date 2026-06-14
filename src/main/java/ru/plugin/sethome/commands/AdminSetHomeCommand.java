package ru.plugin.sethome.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;

import java.util.ArrayList;
import java.util.List;

public class AdminSetHomeCommand implements CommandExecutor, TabCompleter {

    private final SetHomePlugin plugin;

    public AdminSetHomeCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!sender.hasPermission("sethomesjsl.admin")) {
            sender.sendMessage(plugin.getMessage("no-permission"));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(SetHomePlugin.colorize("&cUsage: /adminsethouse <player> <home>"));
            return true;
        }

        Player admin = (Player) sender;
        OfflinePlayer target = getOfflinePlayer(args[0]);

        if (target == null) {
            sender.sendMessage(plugin.getMessage("admin-player-not-found", "%player%", args[0]));
            return true;
        }

        String homeName = args[1];

        plugin.getHomeManager().setHomeByUUID(target.getUniqueId(), homeName, admin.getLocation());
        sender.sendMessage(plugin.getMessage("admin-home-set",
                "%name%", homeName,
                "%player%", target.getName()));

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
