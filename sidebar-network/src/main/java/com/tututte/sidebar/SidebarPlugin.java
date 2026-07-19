package com.tututte.sidebar;

import com.tututte.sidebar.zone.SelectionManager;
import com.tututte.sidebar.zone.ZoneManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class SidebarPlugin extends JavaPlugin {

    private SidebarManager sidebarManager;
    private TabListManager tabListManager;
    private BungeeMessenger bungeeMessenger;
    private ZoneManager zoneManager;
    private SelectionManager selectionManager;
    private boolean placeholderApiEnabled;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.placeholderApiEnabled = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;
        if (placeholderApiEnabled) {
            getLogger().info("PlaceholderAPI détecté, les placeholders externes sont supportés.");
        } else {
            getLogger().info("PlaceholderAPI non trouvé, seuls les placeholders internes seront disponibles.");
        }

        this.bungeeMessenger = new BungeeMessenger(this);
        this.bungeeMessenger.register();

        this.zoneManager = new ZoneManager(this);
        this.selectionManager = new SelectionManager();

        this.sidebarManager = new SidebarManager(this);
        this.tabListManager = new TabListManager(this);

        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(this), this);

        SidebarCommand commandExecutor = new SidebarCommand(this);
        if (getCommand("sidebar") != null) {
            getCommand("sidebar").setExecutor(commandExecutor);
            getCommand("sidebar").setTabCompleter(commandExecutor);
        }

        // Rafraîchissement régulier de l'affichage du sidebar
        long updateInterval = Math.max(1L, getConfig().getLong("update-interval-ticks", 20L));
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            sidebarManager.updateAll();
            tabListManager.updateAll();
        }, 0L, updateInterval);

        // Requête régulière du nombre de joueurs sur le réseau BungeeCord
        long bungeeInterval = Math.max(1L, getConfig().getLong("bungee-update-interval-seconds", 5L)) * 20L;
        Bukkit.getScheduler().runTaskTimer(this, () -> bungeeMessenger.requestNetworkPlayerCount(), 20L, bungeeInterval);

        // Applique le sidebar aux joueurs déjà connectés (en cas de /reload)
        for (Player player : Bukkit.getOnlinePlayers()) {
            sidebarManager.createSidebar(player);
            tabListManager.updateTabList(player);
        }

        getLogger().info("SidebarNetwork activé !");
    }

    @Override
    public void onDisable() {
        if (bungeeMessenger != null) {
            bungeeMessenger.unregister();
        }
        if (Bukkit.getScoreboardManager() != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
                if (tabListManager != null) {
                    tabListManager.resetTabList(player);
                }
            }
        }
        getLogger().info("SidebarNetwork désactivé.");
    }

    public SidebarManager getSidebarManager() {
        return sidebarManager;
    }

    public TabListManager getTabListManager() {
        return tabListManager;
    }

    public BungeeMessenger getBungeeMessenger() {
        return bungeeMessenger;
    }

    public ZoneManager getZoneManager() {
        return zoneManager;
    }

    public SelectionManager getSelectionManager() {
        return selectionManager;
    }

    public boolean isPlaceholderApiEnabled() {
        return placeholderApiEnabled;
    }
}
