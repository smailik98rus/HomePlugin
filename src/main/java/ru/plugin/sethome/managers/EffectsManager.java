package ru.plugin.sethome.managers;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.plugin.sethome.SetHomePlugin;

public class EffectsManager {

    private final SetHomePlugin plugin;

    public EffectsManager(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    // Цвет BossBar в зависимости от мира
    public BarColor getBossBarColor(Player player) {
        World.Environment env = player.getWorld().getEnvironment();
        switch (env) {
            case NETHER: return BarColor.RED;
            case THE_END: return BarColor.BLUE;
            default: return BarColor.YELLOW;
        }
    }

    // Анимация перед телепортацией — вращающийся круг
    public void playPreTeleportAnimation(Player player, int durationSeconds) {
        if (!plugin.getConfig().getBoolean("effects.particles-enabled", true)) return;

        new BukkitRunnable() {
            double angle = 0;
            int ticks = 0;
            final int maxTicks = durationSeconds * 20;

            @Override
            public void run() {
                if (ticks >= maxTicks || !player.isOnline()) {
                    cancel();
                    return;
                }

                Location loc = player.getLocation().clone().add(0, 1, 0);
                double radius = 1.0;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;

                World.Environment env = player.getWorld().getEnvironment();
                Particle particle = getWorldParticle(env);

                loc.getWorld().spawnParticle(particle, loc.clone().add(x, 0, z), 1, 0, 0, 0, 0);
                loc.getWorld().spawnParticle(particle, loc.clone().add(-x, 0, -z), 1, 0, 0, 0, 0);

                angle += Math.PI / 8;
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    // Партикли при прибытии
    public void playTeleportEffect(Player player) {
        boolean soundEnabled = plugin.getConfig().getBoolean("effects.sound-enabled", true);
        boolean particlesEnabled = plugin.getConfig().getBoolean("effects.particles-enabled", true);

        Location loc = player.getLocation();
        World.Environment env = player.getWorld().getEnvironment();

        if (soundEnabled) {
            player.playSound(loc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
        }

        if (particlesEnabled) {
            Particle worldParticle = getWorldParticle(env);
            loc.getWorld().spawnParticle(worldParticle, loc.clone().add(0, 1, 0), 60, 0.3, 0.5, 0.3, 0.3);
            loc.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(0, 1, 0), 20, 0.2, 0.4, 0.2, 0.05);
        }
    }

    // Звук при установке дома
    public void playSetHomeEffect(Player player) {
        if (plugin.getConfig().getBoolean("effects.sound-enabled", true)) {
            player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 1.5f);
        }
    }

    // Партикль в зависимости от мира
    private Particle getWorldParticle(World.Environment env) {
        switch (env) {
            case NETHER: return Particle.FLAME;
            case THE_END: return Particle.DRAGON_BREATH;
            default: return Particle.PORTAL;
        }
    }
}
