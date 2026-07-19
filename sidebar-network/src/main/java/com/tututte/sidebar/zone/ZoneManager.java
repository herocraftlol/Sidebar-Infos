package com.tututte.sidebar.zone;

import com.tututte.sidebar.SidebarPlugin;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gère la persistance (zones.yml) et la recherche des zones où afficher des sidebars custom.
 */
public class ZoneManager {

    private final SidebarPlugin plugin;
    private final File file;
    private final Map<String, Zone> zones = new LinkedHashMap<>();

    public ZoneManager(SidebarPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "zones.yml");
        load();
    }

    public void load() {
        zones.clear();

        if (!file.exists()) {
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("zones");
        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            String path = key + ".";
            String world = section.getString(path + "world");
            if (world == null) {
                continue;
            }
            int x1 = section.getInt(path + "x1");
            int y1 = section.getInt(path + "y1");
            int z1 = section.getInt(path + "z1");
            int x2 = section.getInt(path + "x2");
            int y2 = section.getInt(path + "y2");
            int z2 = section.getInt(path + "z2");
            String layout = section.getString(path + "layout", "default");

            zones.put(key, new Zone(key, world, x1, y1, z1, x2, y2, z2, layout));
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        for (Zone zone : zones.values()) {
            String path = "zones." + zone.getName() + ".";
            config.set(path + "world", zone.getWorld());
            config.set(path + "x1", zone.getMinX());
            config.set(path + "y1", zone.getMinY());
            config.set(path + "z1", zone.getMinZ());
            config.set(path + "x2", zone.getMaxX());
            config.set(path + "y2", zone.getMaxY());
            config.set(path + "z2", zone.getMaxZ());
            config.set(path + "layout", zone.getLayout());
        }

        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Impossible de sauvegarder zones.yml : " + e.getMessage());
        }
    }

    public boolean createZone(String name, String world, int x1, int y1, int z1, int x2, int y2, int z2, String layout) {
        if (zones.containsKey(name)) {
            return false;
        }
        zones.put(name, new Zone(name, world, x1, y1, z1, x2, y2, z2, layout));
        save();
        return true;
    }

    public boolean deleteZone(String name) {
        boolean removed = zones.remove(name) != null;
        if (removed) {
            save();
        }
        return removed;
    }

    public Zone getZone(String name) {
        return zones.get(name);
    }

    public Map<String, Zone> getZones() {
        return zones;
    }

    /**
     * Retourne la première zone contenant cette position (par ordre de création), ou null.
     */
    public Zone getZoneAt(Location loc) {
        for (Zone zone : zones.values()) {
            if (zone.contains(loc)) {
                return zone;
            }
        }
        return null;
    }
}
