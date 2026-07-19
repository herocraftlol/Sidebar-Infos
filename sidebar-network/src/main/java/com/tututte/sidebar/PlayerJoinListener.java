package com.tututte.sidebar;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerJoinListener implements Listener {

    private final SidebarPlugin plugin;

    public PlayerJoinListener(SidebarPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getSidebarManager().createSidebar(event.getPlayer());
        plugin.getTabListManager().updateTabList(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getSidebarManager().removeSidebar(event.getPlayer());
    }
}
