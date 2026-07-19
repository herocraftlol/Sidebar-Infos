package com.tututte.sidebar;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Remplacement des placeholders internes (+ PlaceholderAPI si présent),
 * partagé entre le sidebar et le tab list.
 */
public final class PlaceholderUtil {

    private PlaceholderUtil() {
    }

    public static String apply(SidebarPlugin plugin, Player player, String text) {
        if (text == null) {
            text = "";
        }

        text = text.replace("%player%", player.getName())
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%max_players%", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("%server_name%", plugin.getConfig().getString("server.name", "Server"))
                .replace("%server_address%", plugin.getConfig().getString("server.address", ""))
                .replace("%network_players%", String.valueOf(plugin.getBungeeMessenger().getNetworkPlayers()));

        if (plugin.isPlaceholderApiEnabled()) {
            text = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, text);
        }

        return text;
    }
}
