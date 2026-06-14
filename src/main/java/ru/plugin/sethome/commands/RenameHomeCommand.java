package ru.plugin.sethome.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;
import ru.plugin.sethome.models.Home;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RenameHomeCommand implements CommandExecutor, TabCompleter {

    private final SetHomePlugin plugin;

    public RenameHomeCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 2) {
            sender.sendMessage(SetHomePlugin.colorize("&cUsage: /renamehome <old> <new>"));
            return true;
        }

        String oldName = args[0];
        String newName = args[1];

        if (!newName.matches("[a-zA-Zа-яА-Я0-9_-]{1,16}")) {
            player.sendMessage(plugin.getMessage("home-not-found",
                    "%name%", "— invalid name. Use letters, numbers, _ or -"));
            return true;
        }

        Optional<Home> home = plugin.getHomeManager().getHome(player, oldName);
        if (home.isEmpty()) {
            player.sendMessage(plugin.getMessage("home-not-found", "%name%", oldName));
            return true;
        }

        if (plugin.getHomeManager().hasHome(player, newName)) {
            player.sendMessage(plugin.getMessage("home-exists", "%name%", newName));
            return true;
        }

        plugin.getHomeManager().renameHome(player, oldName, newName);
        player.sendMessage(plugin.getMessage("home-renamed", "%old%", oldName, "%new%", newName));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (!(sender instanceof Player) || args.length != 1) return completions;

        Player player = (Player) sender;
        String input = args[0].toLowerCase();

        for (String name : plugin.getHomeManager().getPlayerHomes(player).keySet()) {
            if (name.startsWith(input)) completions.add(name);
        }

        return completions;
    }
}
