package ru.plugin.sethome.commands;

import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;

public class SetHomeCommand implements CommandExecutor {

    private final SetHomePlugin plugin;

    public SetHomeCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;
        String homeName = args.length > 0 ? args[0] : "home";

        if (!homeName.matches("[a-zA-Zа-яА-Я0-9_-]{1,16}")) {
            player.sendMessage(plugin.getMessage("home-not-found",
                    "%name%", "— invalid name. Use letters, numbers, _ or -"));
            return true;
        }

        boolean exists = plugin.getHomeManager().hasHome(player, homeName);
        boolean perWorld = plugin.getConfig().getBoolean("per-world-homes", false);

        if (perWorld) {
            World.Environment env = player.getWorld().getEnvironment();
            int worldLimit = plugin.getHomeManager().getWorldLimit(player, env);
            int worldCount = plugin.getHomeManager().countHomesByWorld(player, env);

            if (!exists && worldCount >= worldLimit) {
                player.sendMessage(plugin.getMessage("world-limit-reached",
                        "%limit%", String.valueOf(worldLimit)));
                return true;
            }
        } else {
            int limit = plugin.getHomeManager().getLimit(player);
            int count = plugin.getHomeManager().getHomeCount(player);

            if (!exists && count >= limit) {
                player.sendMessage(plugin.getMessage("limit-reached", "%limit%", String.valueOf(limit)));
                return true;
            }
        }

        if (plugin.getCooldownManager().isOnSethomeCooldown(player)) {
            player.sendMessage(plugin.getMessage("sethome-cooldown-active",
                    "%seconds%", String.valueOf(plugin.getCooldownManager().getRemainingSethomeCooldown(player))));
            return true;
        }

        plugin.getHomeManager().setHome(player, homeName);
        plugin.getCooldownManager().setSethomeCooldown(player);
        plugin.getEffectsManager().playSetHomeEffect(player);
        player.sendMessage(plugin.getMessage("home-set", "%name%", homeName));
        return true;
    }
}
