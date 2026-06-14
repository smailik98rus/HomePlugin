package ru.plugin.sethome.managers;

import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import ru.plugin.sethome.SetHomePlugin;
import ru.plugin.sethome.models.Home;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class HomeManager {

    private final SetHomePlugin plugin;
    private final File homesFile;
    private FileConfiguration homesConfig;

    // UUID -> (homeName -> Home)
    private final Map<UUID, Map<String, Home>> homes = new HashMap<>();

    public HomeManager(SetHomePlugin plugin) {
        this.plugin = plugin;
        this.homesFile = new File(plugin.getDataFolder(), "homes.yml");
    }

    public void loadHomes() {
        if (!homesFile.exists()) {
            try {
                homesFile.getParentFile().mkdirs();
                homesFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create homes.yml: " + e.getMessage());
                return;
            }
        }

        homesConfig = YamlConfiguration.loadConfiguration(homesFile);
        homes.clear();

        for (String uuidStr : homesConfig.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(uuidStr);
            } catch (IllegalArgumentException e) {
                continue;
            }

            Map<String, Home> playerHomes = new HashMap<>();

            if (homesConfig.isConfigurationSection(uuidStr)) {
                for (String homeName : homesConfig.getConfigurationSection(uuidStr).getKeys(false)) {
                    String path = uuidStr + "." + homeName + ".";
                    String world = homesConfig.getString(path + "world");
                    double x = homesConfig.getDouble(path + "x");
                    double y = homesConfig.getDouble(path + "y");
                    double z = homesConfig.getDouble(path + "z");
                    float yaw = (float) homesConfig.getDouble(path + "yaw");
                    float pitch = (float) homesConfig.getDouble(path + "pitch");
                    String description = homesConfig.getString(path + "description", "");
                    boolean main = homesConfig.getBoolean(path + "main", false);

                    if (world != null) {
                        playerHomes.put(homeName.toLowerCase(), new Home(homeName, world, x, y, z, yaw, pitch, description, main));
                    }
                }
            }

            homes.put(uuid, playerHomes);
        }

        plugin.getLogger().info("Loaded homes: " + homes.values().stream().mapToInt(Map::size).sum());
    }

    public void saveHomes() {
        homesConfig = new YamlConfiguration();

        for (Map.Entry<UUID, Map<String, Home>> entry : homes.entrySet()) {
            String uuidStr = entry.getKey().toString();
            for (Map.Entry<String, Home> homeEntry : entry.getValue().entrySet()) {
                Home home = homeEntry.getValue();
                String path = uuidStr + "." + homeEntry.getKey() + ".";
                homesConfig.set(path + "world", home.getWorldName());
                homesConfig.set(path + "x", home.getX());
                homesConfig.set(path + "y", home.getY());
                homesConfig.set(path + "z", home.getZ());
                homesConfig.set(path + "yaw", (double) home.getYaw());
                homesConfig.set(path + "pitch", (double) home.getPitch());
                homesConfig.set(path + "description", home.getDescription());
                homesConfig.set(path + "main", home.isMain());
            }
        }

        try {
            homesConfig.save(homesFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save homes.yml: " + e.getMessage());
        }
    }

    public int getLimit(Player player) {
        if (player.hasPermission("sethomesjsl.limit.unlimited")) return Integer.MAX_VALUE;
        return plugin.getConfig().getInt("default-limit", 3);
    }

    public int getWorldLimit(Player player, World.Environment env) {
        if (player.hasPermission("sethomesjsl.limit.unlimited")) return Integer.MAX_VALUE;
        switch (env) {
            case NETHER: return plugin.getConfig().getInt("world-limits.nether", 2);
            case THE_END: return plugin.getConfig().getInt("world-limits.end", 1);
            default: return plugin.getConfig().getInt("world-limits.overworld", 3);
        }
    }

    public String getWorldType(World.Environment env) {
        switch (env) {
            case NETHER: return "nether";
            case THE_END: return "end";
            default: return "overworld";
        }
    }

    public int countHomesByWorld(Player player, World.Environment env) {
        String worldType = getWorldType(env);
        Map<String, Home> playerHomes = getPlayerHomes(player);
        int count = 0;
        for (Home home : playerHomes.values()) {
            org.bukkit.World w = org.bukkit.Bukkit.getWorld(home.getWorldName());
            if (w != null && getWorldType(w.getEnvironment()).equals(worldType)) count++;
        }
        return count;
    }

    public Map<String, Home> getPlayerHomes(Player player) {
        return homes.getOrDefault(player.getUniqueId(), new HashMap<>());
    }

    public Optional<Home> getHome(Player player, String name) {
        Map<String, Home> playerHomes = getPlayerHomes(player);
        return Optional.ofNullable(playerHomes.get(name.toLowerCase()));
    }

    public boolean hasHome(Player player, String name) {
        return getPlayerHomes(player).containsKey(name.toLowerCase());
    }

    public boolean setHome(Player player, String name) {
        UUID uuid = player.getUniqueId();
        Map<String, Home> playerHomes = homes.computeIfAbsent(uuid, k -> new HashMap<>());

        int limit = getLimit(player);
        if (!playerHomes.containsKey(name.toLowerCase()) && playerHomes.size() >= limit) {
            return false; // лимит достигнут
        }

        playerHomes.put(name.toLowerCase(), new Home(name, player.getLocation()));
        saveHomes();
        return true;
    }

    public boolean deleteHome(Player player, String name) {
        Map<String, Home> playerHomes = homes.get(player.getUniqueId());
        if (playerHomes == null) return false;

        boolean removed = playerHomes.remove(name.toLowerCase()) != null;
        if (removed) saveHomes();
        return removed;
    }

    public int getHomeCount(Player player) {
        return getPlayerHomes(player).size();
    }

    // ---- Админ методы (по UUID) ----

    public Map<String, Home> getHomesByUUID(UUID uuid) {
        return homes.getOrDefault(uuid, new HashMap<>());
    }

    public Optional<Home> getHomeByUUID(UUID uuid, String name) {
        return Optional.ofNullable(getHomesByUUID(uuid).get(name.toLowerCase()));
    }

    public boolean deleteHomeByUUID(UUID uuid, String name) {
        Map<String, Home> playerHomes = homes.get(uuid);
        if (playerHomes == null) return false;
        boolean removed = playerHomes.remove(name.toLowerCase()) != null;
        if (removed) saveHomes();
        return removed;
    }

    public int deleteAllHomesByUUID(UUID uuid) {
        Map<String, Home> playerHomes = homes.get(uuid);
        if (playerHomes == null || playerHomes.isEmpty()) return 0;
        int count = playerHomes.size();
        playerHomes.clear();
        saveHomes();
        return count;
    }

    public boolean renameHome(Player player, String oldName, String newName) {
        Map<String, Home> playerHomes = homes.get(player.getUniqueId());
        if (playerHomes == null) return false;

        Home home = playerHomes.remove(oldName.toLowerCase());
        if (home == null) return false;

        playerHomes.put(newName.toLowerCase(), new Home(newName, home.getWorldName(),
                home.getX(), home.getY(), home.getZ(), home.getYaw(), home.getPitch(),
                home.getDescription(), home.isMain()));
        saveHomes();
        return true;
    }

    public void setHomeByUUID(UUID uuid, String name, org.bukkit.Location location) {
        Map<String, Home> playerHomes = homes.computeIfAbsent(uuid, k -> new HashMap<>());
        playerHomes.put(name.toLowerCase(), new Home(name, location));
        saveHomes();
    }

    // ---- Главный дом ----

    public Optional<Home> getMainHome(Player player) {
        for (Home home : getPlayerHomes(player).values()) {
            if (home.isMain()) return Optional.of(home);
        }
        // Если главный не задан явно — первый дом в обычном мире
        for (Home home : getPlayerHomes(player).values()) {
            org.bukkit.World w = org.bukkit.Bukkit.getWorld(home.getWorldName());
            if (w != null && w.getEnvironment() == org.bukkit.World.Environment.NORMAL)
                return Optional.of(home);
        }
        return Optional.empty();
    }

    public boolean setMainHome(Player player, String name) {
        Map<String, Home> playerHomes = homes.get(player.getUniqueId());
        if (playerHomes == null) return false;

        Home target = playerHomes.get(name.toLowerCase());
        if (target == null) return false;

        // Снимаем флаг со всех
        for (Home home : playerHomes.values()) home.setMain(false);
        // Ставим нужному
        target.setMain(true);
        saveHomes();
        return true;
    }

    // ---- Описание дома ----

    public boolean setHomeDescription(Player player, String name, String description) {
        Map<String, Home> playerHomes = homes.get(player.getUniqueId());
        if (playerHomes == null) return false;
        Home home = playerHomes.get(name.toLowerCase());
        if (home == null) return false;
        home.setDescription(description);
        saveHomes();
        return true;
    }

    // ---- Последний посещённый дом ----
    private final Map<UUID, String> lastHomes = new HashMap<>();

    public void setLastHome(Player player, String homeName) {
        lastHomes.put(player.getUniqueId(), homeName);
    }

    public Optional<Home> getLastHome(Player player) {
        String lastName = lastHomes.get(player.getUniqueId());
        if (lastName == null) return Optional.empty();
        return getHome(player, lastName);
    }
}
