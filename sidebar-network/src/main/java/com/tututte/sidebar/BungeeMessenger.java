package com.tututte.sidebar;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Gère la communication avec le proxy BungeeCord via le canal plugin "BungeeCord"
 * pour récupérer le nombre total de joueurs connectés sur le réseau.
 *
 * Cela nécessite qu'au moins un joueur soit en ligne pour envoyer la requête
 * (limitation du système de plugin messaging côté serveur).
 */
public class BungeeMessenger implements PluginMessageListener {

    private final SidebarPlugin plugin;
    private volatile int networkPlayers = 0;

    public BungeeMessenger(SidebarPlugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, "BungeeCord");
        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, "BungeeCord", this);
    }

    public void unregister() {
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(plugin);
        Bukkit.getMessenger().unregisterIncomingPluginChannel(plugin);
    }

    public int getNetworkPlayers() {
        return networkPlayers;
    }

    /**
     * Envoie une requête "PlayerCount" / "ALL" au proxy BungeeCord pour connaître
     * le nombre de joueurs connectés sur tout le réseau. La réponse arrive de
     * façon asynchrone via onPluginMessageReceived.
     */
    public void requestNetworkPlayerCount() {
        Player any = Bukkit.getOnlinePlayers().stream().findAny().orElse(null);
        if (any == null) {
            return;
        }

        ByteArrayOutputStream byteArray = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(byteArray);
        try {
            out.writeUTF("PlayerCount");
            out.writeUTF("ALL");
            any.sendPluginMessage(plugin, "BungeeCord", byteArray.toByteArray());
        } catch (IOException e) {
            plugin.getLogger().warning("Impossible d'envoyer la requête BungeeCord PlayerCount : " + e.getMessage());
        }
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!channel.equals("BungeeCord")) {
            return;
        }

        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(message))) {
            String subChannel = in.readUTF();
            if (subChannel.equals("PlayerCount")) {
                in.readUTF(); // nom du serveur concerné, ou "ALL" ici
                int count = in.readInt();
                this.networkPlayers = count;
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Erreur lors de la lecture du message BungeeCord : " + e.getMessage());
        }
    }
}
