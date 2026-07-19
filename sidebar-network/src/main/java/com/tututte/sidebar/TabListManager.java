package com.tututte.sidebar;

import com.tututte.sidebar.zone.Zone;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

/**
 * Gère le header/footer du tab list (liste des joueurs), avec les mêmes placeholders
 * que le sidebar et la même logique de zones (une zone peut définir son propre tab list
 * via layouts.<nom>.tablist, sinon le tab list par défaut de config.yml est utilisé).
 */
public class TabListManager {

    private final SidebarPlugin plugin;

    public TabListManager(SidebarPlugin plugin) {
        this.plugin = plugin;
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            updateTabList(player);
        }
    }

    public void updateTabList(Player player) {
        if (!plugin.getConfig().getBoolean("tablist.enabled", true)) {
            return;
        }

        TabList tabList = resolveTabList(player);

        String header = buildText(player, tabList.getHeader());
        String footer = buildText(player, tabList.getFooter());

        player.setPlayerListHeaderFooter(header, footer);
    }

    /**
     * Réinitialise le tab list d'un joueur (utilisé à la désactivation du plugin).
     */
    public void resetTabList(Player player) {
        player.setPlayerListHeaderFooter("", "");
    }

    private TabList resolveTabList(Player player) {
        Zone zone = plugin.getZoneManager().getZoneAt(player.getLocation());
        if (zone != null) {
            TabList named = getNamedTabList(zone.getLayout());
            if (named != null) {
                return named;
            }
        }
        return getDefaultTabList();
    }

    private TabList getDefaultTabList() {
        return new TabList(
                plugin.getConfig().getStringList("tablist.header"),
                plugin.getConfig().getStringList("tablist.footer")
        );
    }

    private TabList getNamedTabList(String layoutName) {
        if (layoutName == null || layoutName.equalsIgnoreCase("default")) {
            return null;
        }
        String path = "layouts." + layoutName + ".tablist";
        if (!plugin.getConfig().isConfigurationSection(path)) {
            return null;
        }
        List<String> header = plugin.getConfig().getStringList(path + ".header");
        List<String> footer = plugin.getConfig().getStringList(path + ".footer");
        return new TabList(
                header.isEmpty() ? Collections.emptyList() : header,
                footer.isEmpty() ? Collections.emptyList() : footer
        );
    }

    private String buildText(Player player, List<String> lines) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            String line = colorize(PlaceholderUtil.apply(plugin, player, lines.get(i)));
            sb.append(line);
            if (i < lines.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
