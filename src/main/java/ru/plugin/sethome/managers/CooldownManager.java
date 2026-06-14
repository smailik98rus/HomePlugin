package ru.plugin.sethome.managers;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import ru.plugin.sethome.SetHomePlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final SetHomePlugin plugin;

    // UUID -> время последней телепортации (ms)
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    // UUID -> время последней установки дома (ms)
    private final Map<UUID, Long> sethomeCooldowns = new HashMap<>();

    // UUID -> активная задача ожидания
    private final Map<UUID, BukkitTask> pendingTeleports = new HashMap<>();

    // UUID -> позиция на момент запроса телепортации
    private final Map<UUID, Location> startLocations = new HashMap<>();

    // UUID -> активный bossbar
    private final Map<UUID, BossBar> bossBars = new HashMap<>();

    public CooldownManager(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isOnCooldown(Player player) {
        if (player.hasPermission("sethomesjsl.nocooldown")) return false;

        long cooldownMs = plugin.getConfig().getInt("cooldown", 3) * 1000L;
        long lastUse = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        return (System.currentTimeMillis() - lastUse) < cooldownMs;
    }

    public int getRemainingCooldown(Player player) {
        long cooldownMs = plugin.getConfig().getInt("cooldown", 3) * 1000L;
        long lastUse = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        long remaining = cooldownMs - (System.currentTimeMillis() - lastUse);
        return (int) Math.ceil(remaining / 1000.0);
    }

    public boolean hasPendingTeleport(Player player) {
        return pendingTeleports.containsKey(player.getUniqueId());
    }

    public void scheduleTeleport(Player player, Location destination, String homeName) {
        UUID uuid = player.getUniqueId();

        cancelPendingTeleport(player);

        int delaySeconds = plugin.getConfig().getInt("cooldown", 3);
        boolean hasCooldown = !player.hasPermission("sethomesjsl.nocooldown");

        if (hasCooldown) {
            startLocations.put(uuid, player.getLocation().clone());

            // Создаём bossbar с цветом зависящим от мира
            BarColor barColor = plugin.getEffectsManager().getBossBarColor(player);
            BossBar bar = plugin.getServer().createBossBar(
                    SetHomePlugin.colorize("&eTeleporting to &b" + homeName + " &ein &b" + delaySeconds + "s &7— Don't move!"),
                    barColor,
                    BarStyle.SOLID
            );
            bar.addPlayer(player);
            bar.setProgress(1.0);
            bossBars.put(uuid, bar);

            // Анимация вращения перед телепортацией
            plugin.getEffectsManager().playPreTeleportAnimation(player, delaySeconds);

            // Обновляем bossbar каждую секунду
            final int[] remaining = {delaySeconds};
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!bossBars.containsKey(uuid)) {
                        cancel();
                        return;
                    }
                    remaining[0]--;
                    if (remaining[0] <= 0) {
                        cancel();
                        return;
                    }
                    bar.setProgress((double) remaining[0] / delaySeconds);
                    bar.setTitle(SetHomePlugin.colorize("&eTeleporting to &b" + homeName + " &ein &b" + remaining[0] + "s &7— Don't move!"));
                }
            }.runTaskTimer(plugin, 20L, 20L);
        }

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (hasCooldown) {
                    Location start = startLocations.get(uuid);
                    Location current = player.getLocation();
                    if (start != null && hasPlayerMoved(start, current)) {
                        player.sendMessage(plugin.getMessage("teleport-cancelled"));
                        removeBossBar(uuid);
                        pendingTeleports.remove(uuid);
                        startLocations.remove(uuid);
                        return;
                    }
                }

                if (destination.getWorld() == null) return;

                // Проверка заблокированных миров
                String destWorld = destination.getWorld().getName();
                java.util.List<String> blockedWorlds = plugin.getConfig().getStringList("blocked-worlds");
                if (blockedWorlds.contains(destWorld)) {
                    player.sendMessage(plugin.getMessage("blocked-world"));
                    removeBossBar(uuid);
                    pendingTeleports.remove(uuid);
                    startLocations.remove(uuid);
                    return;
                }

                if (plugin.getConfig().getBoolean("safe-teleport", true) && !isSafeLocation(destination)) {
                    player.sendMessage(plugin.getMessage("unsafe-location"));
                    removeBossBar(uuid);
                    pendingTeleports.remove(uuid);
                    startLocations.remove(uuid);
                    return;
                }

                player.teleport(destination);
                player.sendMessage(plugin.getMessage("teleported", "%name%", homeName));
                plugin.getEffectsManager().playTeleportEffect(player);
                plugin.getHomeManager().setLastHome(player, homeName);
                cooldowns.put(uuid, System.currentTimeMillis());

                removeBossBar(uuid);
                pendingTeleports.remove(uuid);
                startLocations.remove(uuid);
            }
        }.runTaskLater(plugin, hasCooldown ? delaySeconds * 20L : 0L);

        pendingTeleports.put(uuid, task);
    }

    private void removeBossBar(UUID uuid) {
        BossBar bar = bossBars.remove(uuid);
        if (bar != null) {
            bar.removeAll();
        }
    }

    public void cancelPendingTeleport(Player player) {
        UUID uuid = player.getUniqueId();
        BukkitTask task = pendingTeleports.remove(uuid);
        if (task != null) task.cancel();
        startLocations.remove(uuid);
        removeBossBar(uuid);
    }

    private boolean hasPlayerMoved(Location a, Location b) {
        return Math.abs(a.getX() - b.getX()) > 0.1
                || Math.abs(a.getY() - b.getY()) > 0.1
                || Math.abs(a.getZ() - b.getZ()) > 0.1;
    }

    // ---- Кулдаун на установку дома ----

    public boolean isOnSethomeCooldown(Player player) {
        if (player.hasPermission("sethomesjsl.nocooldown")) return false;
        long cooldownMs = plugin.getConfig().getInt("sethome-cooldown", 2) * 1000L;
        long lastUse = sethomeCooldowns.getOrDefault(player.getUniqueId(), 0L);
        return (System.currentTimeMillis() - lastUse) < cooldownMs;
    }

    public int getRemainingSethomeCooldown(Player player) {
        long cooldownMs = plugin.getConfig().getInt("sethome-cooldown", 2) * 1000L;
        long lastUse = sethomeCooldowns.getOrDefault(player.getUniqueId(), 0L);
        long remaining = cooldownMs - (System.currentTimeMillis() - lastUse);
        return (int) Math.ceil(remaining / 1000.0);
    }

    public void setSethomeCooldown(Player player) {
        sethomeCooldowns.put(player.getUniqueId(), System.currentTimeMillis());
    }

    // ---- Проверка безопасности точки ----

    public boolean isSafeLocation(Location loc) {
        if (loc.getWorld() == null) return false;

        // Блок под ногами должен быть твёрдым
        Location below = loc.clone().subtract(0, 1, 0);
        if (!below.getBlock().getType().isSolid()) return false;

        // Два блока на уровне тела должны быть проходимыми
        Location feet = loc.getBlock().getLocation();
        Location head = feet.clone().add(0, 1, 0);

        if (isBlockingPassage(feet.getBlock().getType())) return false;
        if (isBlockingPassage(head.getBlock().getType())) return false;

        return true;
    }

    private boolean isBlockingPassage(Material material) {
        if (!material.isSolid()) return false;
        switch (material) {
            case LADDER:
            case VINE:
            case SNOW:
            case TORCH:
            case WALL_TORCH:
            case REDSTONE_TORCH:
            case REDSTONE_WALL_TORCH:
            case OAK_SIGN:
            case BIRCH_SIGN:
            case SPRUCE_SIGN:
            case JUNGLE_SIGN:
            case ACACIA_SIGN:
            case DARK_OAK_SIGN:
            case MANGROVE_SIGN:
            case CHERRY_SIGN:
            case BAMBOO_SIGN:
            case OAK_WALL_SIGN:
            case BIRCH_WALL_SIGN:
            case SPRUCE_WALL_SIGN:
            case JUNGLE_WALL_SIGN:
            case ACACIA_WALL_SIGN:
            case DARK_OAK_WALL_SIGN:
            case MANGROVE_WALL_SIGN:
            case CHERRY_WALL_SIGN:
            case BAMBOO_WALL_SIGN:
                return false;
            default:
                return true;
        }
    }
}
