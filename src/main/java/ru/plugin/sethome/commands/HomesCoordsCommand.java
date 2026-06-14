package ru.plugin.sethome.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;
import ru.plugin.sethome.models.Home;

import java.util.Map;

public class HomesCoordsCommand implements CommandExecutor {

    private final SetHomePlugin plugin;

    public HomesCoordsCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;
        Map<String, Home> playerHomes = plugin.getHomeManager().getPlayerHomes(player);

        if (playerHomes.isEmpty()) {
            player.sendMessage(plugin.getMessage("no-homes"));
            return true;
        }

        int limit = plugin.getHomeManager().getLimit(player);
        String limitStr = (limit == Integer.MAX_VALUE) ? "∞" : String.valueOf(limit);

        player.sendMessage(SetHomePlugin.colorize("&bYour homes &7(" + playerHomes.size() + "/" + limitStr + ")&b:"));

        for (Map.Entry<String, Home> entry : playerHomes.entrySet()) {
            Home home = entry.getValue();
            if (home.getLocation() != null) {
                player.sendMessage(SetHomePlugin.colorize(
                        "&e" + home.getName() +
                        " &7| " + home.getWorldName() +
                        " &7| X: &f" + (int) home.getX() +
                        " &7Y: &f" + (int) home.getY() +
                        " &7Z: &f" + (int) home.getZ()
                ));
            }
        }

        return true;
    }
}
