package ru.plugin.sethome.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomeDescCommand implements CommandExecutor, TabCompleter {

    private final SetHomePlugin plugin;

    public HomeDescCommand(SetHomePlugin plugin) {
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
            sender.sendMessage(SetHomePlugin.colorize("&cUsage: /homedesc <name> <description>"));
            return true;
        }

        String homeName = args[0];
        String description = String.join(" ", Arrays.copyOfRange(args, 1, args.length));

        boolean success = plugin.getHomeManager().setHomeDescription(player, homeName, description);

        if (success) {
            player.sendMessage(plugin.getMessage("home-desc-set", "%name%", homeName, "%desc%", description));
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
