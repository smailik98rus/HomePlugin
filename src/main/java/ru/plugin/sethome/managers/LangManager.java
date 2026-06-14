package ru.plugin.sethome.managers;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.plugin.sethome.SetHomePlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class LangManager {

    private final SetHomePlugin plugin;
    private FileConfiguration lang;

    public LangManager(SetHomePlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        String language = plugin.getConfig().getString("language", "en");

        // Сохраняем файл языка из ресурсов если его нет
        File langFolder = new File(plugin.getDataFolder(), "lang");
        if (!langFolder.exists()) langFolder.mkdirs();

        File langFile = new File(langFolder, language + ".yml");

        // Если файла нет — копируем из jar
        if (!langFile.exists()) {
            InputStream in = plugin.getResource("lang/" + language + ".yml");
            if (in == null) {
                plugin.getLogger().warning("Language '" + language + "' not found, using 'en'.");
                in = plugin.getResource("lang/en.yml");
                langFile = new File(langFolder, "en.yml");
            }
            if (in != null) {
                final InputStream streamToCopy = in;
                try (streamToCopy) {
                    java.nio.file.Files.copy(streamToCopy, langFile.toPath());
                } catch (IOException e) {
                    plugin.getLogger().severe("Failed to copy language file: " + e.getMessage());
                }
            }
        }

        // Загружаем файл языка
        lang = YamlConfiguration.loadConfiguration(langFile);

        // Подгружаем дефолтные значения из jar на случай если в файле чего-то не хватает
        InputStream defStream = plugin.getResource("lang/" + language + ".yml");
        if (defStream == null) defStream = plugin.getResource("lang/en.yml");
        if (defStream != null) {
            lang.setDefaults(YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defStream, StandardCharsets.UTF_8)));
        }

        plugin.getLogger().info("Language loaded: " + language);
    }

    public String get(String key) {
        return SetHomePlugin.colorize(lang.getString(key, "&cМissing key: " + key));
    }

    public String get(String key, String... replacements) {
        String msg = get(key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            msg = msg.replace(replacements[i], replacements[i + 1]);
        }
        return msg;
    }

    public String getPrefix() {
        return get("prefix");
    }
}
