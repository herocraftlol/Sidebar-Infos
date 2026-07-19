package com.tututte.sidebar;

import com.tututte.sidebar.zone.Selection;
import com.tututte.sidebar.zone.Zone;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class SidebarCommand implements CommandExecutor, TabCompleter {

    private static final double MAX_RAY_DISTANCE = 100.0;

    private final SidebarPlugin plugin;

    public SidebarCommand(SidebarPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload":
                return handleReload(sender);
            case "pos1":
                return handlePos(sender, 1);
            case "pos2":
                return handlePos(sender, 2);
            case "zone":
                return handleZone(sender, args);
            default:
                sendHelp(sender);
                return true;
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.YELLOW + "--- SidebarNetwork ---");
        sender.sendMessage(ChatColor.YELLOW + "/sidebar reload" + ChatColor.GRAY + " - recharge la config et les zones");
        sender.sendMessage(ChatColor.YELLOW + "/sidebar pos1" + ChatColor.GRAY + " - définit la position 1 sur le bloc regardé");
        sender.sendMessage(ChatColor.YELLOW + "/sidebar pos2" + ChatColor.GRAY + " - définit la position 2 sur le bloc regardé");
        sender.sendMessage(ChatColor.YELLOW + "/sidebar zone create <nom> [layout]" + ChatColor.GRAY + " - crée une zone depuis pos1/pos2");
        sender.sendMessage(ChatColor.YELLOW + "/sidebar zone delete <nom>" + ChatColor.GRAY + " - supprime une zone");
        sender.sendMessage(ChatColor.YELLOW + "/sidebar zone list" + ChatColor.GRAY + " - liste les zones");
        sender.sendMessage(ChatColor.YELLOW + "/sidebar zone info <nom>" + ChatColor.GRAY + " - détails d'une zone");
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("sidebar.reload")) {
            sender.sendMessage(ChatColor.RED + "Vous n'avez pas la permission d'utiliser cette commande.");
            return true;
        }
        plugin.reloadConfig();
        plugin.getZoneManager().load();
        plugin.getSidebarManager().updateAll();
        plugin.getTabListManager().updateAll();
        sender.sendMessage(ChatColor.GREEN + "Configuration et zones rechargées !");
        return true;
    }

    private boolean handlePos(CommandSender sender, int posNumber) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande doit être exécutée par un joueur.");
            return true;
        }
        if (!player.hasPermission("sidebar.zone")) {
            player.sendMessage(ChatColor.RED + "Vous n'avez pas la permission d'utiliser cette commande.");
            return true;
        }

        RayTraceResult result = player.rayTraceBlocks(MAX_RAY_DISTANCE);
        if (result == null || result.getHitBlock() == null) {
            player.sendMessage(ChatColor.RED + "Aucun bloc visé (trop loin ou hors de portée).");
            return true;
        }

        Location target = result.getHitBlock().getLocation();
        Selection selection = plugin.getSelectionManager().getSelection(player);

        if (posNumber == 1) {
            selection.setPos1(target);
            player.sendMessage(ChatColor.GREEN + "Position 1 définie : " + formatLoc(target));
        } else {
            selection.setPos2(target);
            player.sendMessage(ChatColor.GREEN + "Position 2 définie : " + formatLoc(target));
        }
        return true;
    }

    private boolean handleZone(CommandSender sender, String[] args) {
        if (!sender.hasPermission("sidebar.zone")) {
            sender.sendMessage(ChatColor.RED + "Vous n'avez pas la permission d'utiliser cette commande.");
            return true;
        }
        if (args.length < 2) {
            sendHelp(sender);
            return true;
        }

        switch (args[1].toLowerCase()) {
            case "create":
                return handleZoneCreate(sender, args);
            case "delete":
            case "remove":
                return handleZoneDelete(sender, args);
            case "list":
                return handleZoneList(sender);
            case "info":
                return handleZoneInfo(sender, args);
            default:
                sendHelp(sender);
                return true;
        }
    }

    private boolean handleZoneCreate(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Cette commande doit être exécutée par un joueur.");
            return true;
        }
        if (args.length < 3) {
            player.sendMessage(ChatColor.YELLOW + "Utilisation: /sidebar zone create <nom> [layout]");
            return true;
        }

        String name = args[2];
        String layout = args.length >= 4 ? args[3] : "default";

        Selection selection = plugin.getSelectionManager().getSelection(player);
        if (!selection.isComplete()) {
            player.sendMessage(ChatColor.RED + "Vous devez d'abord définir /sidebar pos1 et /sidebar pos2 (dans le même monde).");
            return true;
        }

        if (plugin.getZoneManager().getZone(name) != null) {
            player.sendMessage(ChatColor.RED + "Une zone nommée '" + name + "' existe déjà.");
            return true;
        }

        if (!layout.equalsIgnoreCase("default") && !plugin.getConfig().isConfigurationSection("layouts." + layout)) {
            player.sendMessage(ChatColor.RED + "Le layout '" + layout + "' n'existe pas dans config.yml (section layouts). La zone utilisera le layout par défaut tant qu'il n'est pas créé.");
        }

        Location p1 = selection.getPos1();
        Location p2 = selection.getPos2();

        boolean created = plugin.getZoneManager().createZone(
                name, p1.getWorld().getName(),
                p1.getBlockX(), p1.getBlockY(), p1.getBlockZ(),
                p2.getBlockX(), p2.getBlockY(), p2.getBlockZ(),
                layout
        );

        if (created) {
            player.sendMessage(ChatColor.GREEN + "Zone '" + name + "' créée avec le layout '" + layout + "'.");
            plugin.getSelectionManager().clear(player);
        } else {
            player.sendMessage(ChatColor.RED + "Erreur lors de la création de la zone.");
        }
        return true;
    }

    private boolean handleZoneDelete(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ChatColor.YELLOW + "Utilisation: /sidebar zone delete <nom>");
            return true;
        }
        String name = args[2];
        if (plugin.getZoneManager().deleteZone(name)) {
            sender.sendMessage(ChatColor.GREEN + "Zone '" + name + "' supprimée.");
        } else {
            sender.sendMessage(ChatColor.RED + "Aucune zone nommée '" + name + "'.");
        }
        return true;
    }

    private boolean handleZoneList(CommandSender sender) {
        Map<String, Zone> zones = plugin.getZoneManager().getZones();
        if (zones.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "Aucune zone définie.");
            return true;
        }
        sender.sendMessage(ChatColor.YELLOW + "Zones définies (" + zones.size() + ") :");
        for (Zone zone : zones.values()) {
            sender.sendMessage(ChatColor.GRAY + " - " + ChatColor.WHITE + zone.getName()
                    + ChatColor.GRAY + " (monde: " + zone.getWorld() + ", layout: " + zone.getLayout() + ")");
        }
        return true;
    }

    private boolean handleZoneInfo(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ChatColor.YELLOW + "Utilisation: /sidebar zone info <nom>");
            return true;
        }
        Zone zone = plugin.getZoneManager().getZone(args[2]);
        if (zone == null) {
            sender.sendMessage(ChatColor.RED + "Aucune zone nommée '" + args[2] + "'.");
            return true;
        }
        sender.sendMessage(ChatColor.YELLOW + "Zone " + zone.getName() + " :");
        sender.sendMessage(ChatColor.GRAY + "Monde: " + zone.getWorld());
        sender.sendMessage(ChatColor.GRAY + "Coin 1: " + zone.getMinX() + ", " + zone.getMinY() + ", " + zone.getMinZ());
        sender.sendMessage(ChatColor.GRAY + "Coin 2: " + zone.getMaxX() + ", " + zone.getMaxY() + ", " + zone.getMaxZ());
        sender.sendMessage(ChatColor.GRAY + "Layout: " + zone.getLayout());
        return true;
    }

    private String formatLoc(Location loc) {
        return loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + " (" + loc.getWorld().getName() + ")";
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(Arrays.asList("reload", "pos1", "pos2", "zone"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("zone")) {
            return filter(Arrays.asList("create", "delete", "list", "info"), args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("zone")
                && (args[1].equalsIgnoreCase("delete") || args[1].equalsIgnoreCase("info"))) {
            return filter(new ArrayList<>(plugin.getZoneManager().getZones().keySet()), args[2]);
        }
        return new ArrayList<>();
    }

    private List<String> filter(List<String> options, String prefix) {
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase().startsWith(prefix.toLowerCase())) {
                result.add(option);
            }
        }
        return result;
    }
}
