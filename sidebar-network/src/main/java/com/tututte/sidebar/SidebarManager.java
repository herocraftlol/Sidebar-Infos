package com.tututte.sidebar;

import com.tututte.sidebar.zone.Zone;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SidebarManager {

    private static final String OBJECTIVE_NAME = "network_sb";

    private final SidebarPlugin plugin;
    private final Map<UUID, Scoreboard> playerScoreboards = new HashMap<>();

    public SidebarManager(SidebarPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Crée (ou recrée) le scoreboard d'un joueur.
     */
    public void createSidebar(Player player) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) {
            return;
        }

        Scoreboard board = manager.getNewScoreboard();
        Objective objective = board.registerNewObjective(OBJECTIVE_NAME, "dummy", "Sidebar");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        player.setScoreboard(board);
        playerScoreboards.put(player.getUniqueId(), board);

        updateSidebar(player);
    }

    public void removeSidebar(Player player) {
        playerScoreboards.remove(player.getUniqueId());
    }

    /**
     * Met à jour le sidebar de tous les joueurs connectés (appelé périodiquement).
     */
    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            updateSidebar(player);
        }
    }

    /**
     * Recalcule et réaffiche toutes les lignes du sidebar pour un joueur donné,
     * en tenant compte de la zone dans laquelle il se trouve.
     */
    public void updateSidebar(Player player) {
        Scoreboard board = playerScoreboards.get(player.getUniqueId());
        if (board == null) {
            createSidebar(player);
            return;
        }

        Objective objective = board.getObjective(OBJECTIVE_NAME);
        if (objective == null) {
            createSidebar(player);
            return;
        }

        Layout layout = resolveLayout(player);

        objective.setDisplayName(colorize(PlaceholderUtil.apply(plugin, player, layout.getTitle())));

        // Nettoie les anciennes lignes avant de tout réafficher
        for (String entry : new HashSet<>(board.getEntries())) {
            board.resetScores(entry);
        }
        for (Team team : new HashSet<>(board.getTeams())) {
            team.unregister();
        }

        List<String> lines = layout.getLines();
        int score = lines.size();
        int index = 0;

        for (String rawLine : lines) {
            String line = colorize(PlaceholderUtil.apply(plugin, player, rawLine));

            String entry = uniqueEntry(index);
            index++;

            Team team = board.getTeam("line" + score);
            if (team == null) {
                team = board.registerNewTeam("line" + score);
            }
            team.addEntry(entry);

            // Le prefix/suffix d'une team supporte largement assez de caractères pour une ligne de sidebar
            if (line.length() <= 64) {
                team.setPrefix(line);
                team.setSuffix("");
            } else {
                team.setPrefix(line.substring(0, 64));
                String remaining = line.substring(64);
                team.setSuffix(remaining.length() <= 64 ? remaining : remaining.substring(0, 64));
            }

            objective.getScore(entry).setScore(score);
            score--;
        }
    }

    /**
     * Détermine le layout à afficher pour un joueur : celui de la zone dans laquelle
     * il se trouve (si elle existe et que son layout est défini), sinon le layout par défaut
     * (racine de config.yml : "title" / "lines").
     */
    private Layout resolveLayout(Player player) {
        Zone zone = plugin.getZoneManager().getZoneAt(player.getLocation());
        if (zone != null) {
            Layout named = getNamedLayout(zone.getLayout());
            if (named != null) {
                return named;
            }
        }
        return getDefaultLayout();
    }

    private Layout getDefaultLayout() {
        return new Layout(
                plugin.getConfig().getString("title", "&6Server"),
                plugin.getConfig().getStringList("lines")
        );
    }

    private Layout getNamedLayout(String name) {
        if (name == null || name.equalsIgnoreCase("default")) {
            return null;
        }
        String path = "layouts." + name;
        if (!plugin.getConfig().isConfigurationSection(path)) {
            return null;
        }
        String title = plugin.getConfig().getString(path + ".title", plugin.getConfig().getString("title", "&6Server"));
        List<String> lines = plugin.getConfig().getStringList(path + ".lines");
        return new Layout(title, lines);
    }

    /**
     * Génère une entrée (fake "nom de joueur") unique et invisible pour chaque ligne,
     * en combinant des codes couleur. Permet d'avoir des lignes vides/dupliquées sans conflit.
     */
    private String uniqueEntry(int index) {
        ChatColor[] colors = ChatColor.values();
        int a = index / colors.length;
        int b = index % colors.length;
        StringBuilder sb = new StringBuilder();
        sb.append(colors[b]);
        if (a > 0) {
            sb.append(colors[a % colors.length]);
        }
        return sb.toString();
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
