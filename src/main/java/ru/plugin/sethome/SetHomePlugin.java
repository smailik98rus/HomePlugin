package ru.plugin.sethome;

import org.bukkit.plugin.java.JavaPlugin;
import ru.plugin.sethome.commands.AdminDelHomeCommand;
import ru.plugin.sethome.commands.AdminHomeCommand;
import ru.plugin.sethome.commands.AdminHomesCommand;
import ru.plugin.sethome.commands.AdminSetHomeCommand;
import ru.plugin.sethome.commands.DelHomeCommand;
import ru.plugin.sethome.commands.HomeDescCommand;
import ru.plugin.sethome.commands.HomesCommand;
import ru.plugin.sethome.commands.HomeCommand;
import ru.plugin.sethome.commands.HomesCoordsCommand;
import ru.plugin.sethome.commands.LastHomeCommand;
import ru.plugin.sethome.commands.RenameHomeCommand;
import ru.plugin.sethome.commands.SetHomeCommand;
import ru.plugin.sethome.commands.SetMainHomeCommand;
import ru.plugin.sethome.managers.CooldownManager;
import ru.plugin.sethome.managers.EffectsManager;
import ru.plugin.sethome.managers.HomeManager;
import ru.plugin.sethome.managers.LangManager;

public class SetHomePlugin extends JavaPlugin {

    private static SetHomePlugin instance;
    private HomeManager homeManager;
    private CooldownManager cooldownManager;
    private LangManager langManager;
    private EffectsManager effectsManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        langManager = new LangManager(this);
        langManager.load();

        homeManager = new HomeManager(this);
        cooldownManager = new CooldownManager(this);
        effectsManager = new EffectsManager(this);

        homeManager.loadHomes();

        getCommand("sethome").setExecutor(new SetHomeCommand(this));
        getCommand("home").setExecutor(new HomeCommand(this));
        getCommand("delhome").setExecutor(new DelHomeCommand(this));
        getCommand("homes").setExecutor(new HomesCommand(this));

        HomeCommand homeCmd = new HomeCommand(this);
        getCommand("home").setTabCompleter(homeCmd);
        DelHomeCommand delCmd = new DelHomeCommand(this);
        getCommand("delhome").setTabCompleter(delCmd);

        AdminHomesCommand adminHomesCmd = new AdminHomesCommand(this);
        getCommand("adminhomes").setExecutor(adminHomesCmd);
        getCommand("adminhomes").setTabCompleter(adminHomesCmd);

        AdminHomeCommand adminHomeCmd = new AdminHomeCommand(this);
        getCommand("adminhome").setExecutor(adminHomeCmd);
        getCommand("adminhome").setTabCompleter(adminHomeCmd);

        AdminDelHomeCommand adminDelHomeCmd = new AdminDelHomeCommand(this);
        getCommand("admindelhome").setExecutor(adminDelHomeCmd);
        getCommand("admindelhome").setTabCompleter(adminDelHomeCmd);

        AdminSetHomeCommand adminSetHomeCmd = new AdminSetHomeCommand(this);
        getCommand("adminsethouse").setExecutor(adminSetHomeCmd);
        getCommand("adminsethouse").setTabCompleter(adminSetHomeCmd);

        RenameHomeCommand renameHomeCmd = new RenameHomeCommand(this);
        getCommand("renamehome").setExecutor(renameHomeCmd);
        getCommand("renamehome").setTabCompleter(renameHomeCmd);

        getCommand("homescoord").setExecutor(new HomesCoordsCommand(this));

        getCommand("lasthome").setExecutor(new LastHomeCommand(this));

        SetMainHomeCommand setMainCmd = new SetMainHomeCommand(this);
        getCommand("setmainhome").setExecutor(setMainCmd);
        getCommand("setmainhome").setTabCompleter(setMainCmd);

        HomeDescCommand homeDescCmd = new HomeDescCommand(this);
        getCommand("homedesc").setExecutor(homeDescCmd);
        getCommand("homedesc").setTabCompleter(homeDescCmd);

        getLogger().info("SetHomesJSL plugin enabled!");
    }

    @Override
    public void onDisable() {
        if (homeManager != null) homeManager.saveHomes();
        getLogger().info("SetHomesJSL plugin disabled.");
    }

    public static SetHomePlugin getInstance() {
        return instance;
    }

    public HomeManager getHomeManager() {
        return homeManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public LangManager getLangManager() {
        return langManager;
    }

    public EffectsManager getEffectsManager() {
        return effectsManager;
    }

    public String getMessage(String key) {
        return langManager.getPrefix() + langManager.get(key);
    }

    public String getMessage(String key, String... replacements) {
        return langManager.getPrefix() + langManager.get(key, replacements);
    }

    public static String colorize(String text) {
        return text.replace("&", "\u00a7");
    }
}

