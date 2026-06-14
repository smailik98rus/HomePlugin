package ru.plugin.sethome.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;

import java.util.Map;

public class HomesCommand implements CommandExecutor {

    private final SetHomePlugin plugin;

    public HomesCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Только игроки могут использовать эту команду.");
            return true;
        }

        Player player = (Player) sender;
        Map<String, ?> playerHomes = plugin.getHomeManager().getPlayerHomes(player);

        if (playerHomes.isEmpty()) {
            player.sendMessage(plugin.getMessage("no-homes"));
            return true;
        }

        int limit = plugin.getHomeManager().getLimit(player);
        String limitStr = (limit == Integer.MAX_VALUE) ? "∞" : String.valueOf(limit);

        player.sendMessage(plugin.getMessage("homes-list",
                "%count%", String.valueOf(playerHomes.size()),
                "%limit%", limitStr,
                "%homes%", SetHomePlugin.colorize(String.join("&7, &e", playerHomes.keySet()))));

        return true;
    }
}
