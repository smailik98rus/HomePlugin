package ru.plugin.sethome.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;
import ru.plugin.sethome.models.Home;

import java.util.Optional;

public class LastHomeCommand implements CommandExecutor {

    private final SetHomePlugin plugin;

    public LastHomeCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;
        Optional<Home> lastHome = plugin.getHomeManager().getLastHome(player);

        if (lastHome.isEmpty()) {
            player.sendMessage(plugin.getMessage("no-last-home"));
            return true;
        }

        Home home = lastHome.get();

        var cd = plugin.getCooldownManager();
        if (cd.isOnCooldown(player)) {
            player.sendMessage(plugin.getMessage("cooldown-active",
                    "%seconds%", String.valueOf(cd.getRemainingCooldown(player))));
            return true;
        }

        if (home.getLocation() == null) {
            player.sendMessage(SetHomePlugin.colorize("&cWorld not found."));
            return true;
        }

        cd.scheduleTeleport(player, home.getLocation(), home.getName());
        return true;
    }
}
