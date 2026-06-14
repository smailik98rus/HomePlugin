package ru.plugin.sethome.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;

import java.util.ArrayList;
import java.util.List;

public class DelHomeCommand implements CommandExecutor, TabCompleter {

    private final SetHomePlugin plugin;

    public DelHomeCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Только игроки могут использовать эту команду.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage(SetHomePlugin.colorize("&cИспользование: /delhome <название>"));
            return true;
        }

        String homeName = args[0];
        boolean deleted = plugin.getHomeManager().deleteHome(player, homeName);

        if (deleted) {
            player.sendMessage(plugin.getMessage("home-deleted", "%name%", homeName));
        } else {
            player.sendMessage(plugin.getMessage("home-not-found", "%name%", homeName));
        }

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
