package ru.plugin.sethome.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;
import ru.plugin.sethome.managers.CooldownManager;
import ru.plugin.sethome.models.Home;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HomeCommand implements CommandExecutor, TabCompleter {

    private final SetHomePlugin plugin;

    public HomeCommand(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Только игроки могут использовать эту команду.");
            return true;
        }

        Player player = (Player) sender;
        Map<String, Home> playerHomes = plugin.getHomeManager().getPlayerHomes(player);

        if (playerHomes.isEmpty()) {
            player.sendMessage(plugin.getMessage("no-homes"));
            return true;
        }

        String homeName;
        if (args.length > 0) {
            homeName = args[0];
        } else if (playerHomes.size() == 1) {
            // Если дом один — телепортируемся без аргумента
            homeName = playerHomes.keySet().iterator().next();
        } else {
            // Несколько домов, имя не указано — показываем список
            player.sendMessage(plugin.getMessage("homes-list",
                    "%count%", String.valueOf(playerHomes.size()),
                    "%limit%", String.valueOf(plugin.getHomeManager().getLimit(player)),
                    "%homes%", SetHomePlugin.colorize(String.join("&7, &e", playerHomes.keySet()))));
            return true;
        }

        plugin.getHomeManager().getHome(player, homeName).ifPresentOrElse(home -> {
            // Cooldown проверка
            var cd = plugin.getCooldownManager();
            if (cd.isOnCooldown(player)) {
                player.sendMessage(plugin.getMessage("cooldown-active",
                        "%seconds%", String.valueOf(cd.getRemainingCooldown(player))));
                return;
            }

            if (home.getLocation() == null) {
                player.sendMessage("§cМир дома не найден.");
                return;
            }

            cd.scheduleTeleport(player, home.getLocation(), home.getName());

        }, () -> player.sendMessage(plugin.getMessage("home-not-found", "%name%", homeName)));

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

    // Геттер для доступа к CooldownManager через этот класс
    private ru.plugin.sethome.managers.CooldownManager getCooldownManager() {
        return plugin.getCooldownManager();
    }
}
