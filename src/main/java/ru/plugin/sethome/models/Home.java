package ru.plugin.sethome.models;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class Home {

    private final String name;
    private final String worldName;
    private final double x, y, z;
    private final float yaw, pitch;
    private String description;
    private boolean main;

    public Home(String name, Location location) {
        this.name = name;
        this.worldName = location.getWorld().getName();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
        this.description = "";
        this.main = false;
    }

    public Home(String name, String worldName, double x, double y, double z, float yaw, float pitch, String description, boolean main) {
        this.name = name;
        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.description = description != null ? description : "";
        this.main = main;
    }

    public String getName() { return name; }
    public String getWorldName() { return worldName; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isMain() { return main; }
    public void setMain(boolean main) { this.main = main; }

    public Location getLocation() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        return new Location(world, x, y, z, yaw, pitch);
    }
}
