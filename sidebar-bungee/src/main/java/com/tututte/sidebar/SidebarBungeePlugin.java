package com.tututte.sidebar;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.LegacyChannelIdentifier;
import com.velocitypowered.api.proxy.messages.ChannelMessageSource;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Plugin proxy (BungeeCord/Velocity) pour supporter SidebarNetwork sur les serveurs Paper.
 * Gère les requêtes de nombre de joueurs réseau via le canal BungeeCord.
 */
@Plugin(
    id = "sidebar-bungee",
    name = "SidebarBungee",
    version = "1.0.1",
    description = "Plugin proxy pour supporter SidebarNetwork sur les serveurs Paper. Gère les requêtes de nombre de joueurs réseau.",
    authors = {"Tututte"}
)
public class SidebarBungeePlugin {

    private static final String CHANNEL = "BungeeCord";
    private final ProxyServer server;
    private final Path dataDirectory;
    private ChannelIdentifier channelId;

    @Inject
    public SidebarBungeePlugin(ProxyServer server, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        this.channelId = new LegacyChannelIdentifier("BungeeCord");
        this.server.getChannelRegistrar().register(channelId);
        this.server.getEventManager().register(this, new PluginMessageListener(this));
        System.out.println("[SidebarBungee] Plugin enabled!");
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        this.server.getChannelRegistrar().unregister(channelId);
        System.out.println("[SidebarBungee] Plugin disabled!");
    }

    public ProxyServer getServer() {
        return server;
    }

    public ChannelIdentifier getChannelId() {
        return channelId;
    }

    static class PluginMessageListener {
        private final SidebarBungeePlugin plugin;

        PluginMessageListener(SidebarBungeePlugin plugin) {
            this.plugin = plugin;
        }

        @Subscribe
        public void onPluginMessage(com.velocitypowered.api.event.connection.PluginMessageEvent event) {
            if (!event.getIdentifier().getId().equals("BungeeCord")) {
                return;
            }

            try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(event.getData()))) {
                String subChannel = in.readUTF();

                if (subChannel.equals("PlayerCount")) {
                    String serverName = in.readUTF();
                    int playerCount = 0;

                    if ("ALL".equalsIgnoreCase(serverName)) {
                        playerCount = (int) plugin.getServer().getPlayerCount();
                    }

                    // Envoyer la réponse au joueur via le source (qui est le serveur d'origine)
                    ChannelMessageSource source = event.getSource();
                    if (source instanceof Player) {
                        Player player = (Player) source;
                        player.sendPluginMessage(plugin.getChannelId(), createResponse("PlayerCount", serverName, playerCount));
                    }
                }
            } catch (IOException e) {
                System.out.println("[SidebarBungee] Error processing plugin message: " + e.getMessage());
            }
        }

        private byte[] createResponse(String subChannel, String server, int playerCount) {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(baos)) {
                out.writeUTF(subChannel);
                out.writeUTF(server);
                out.writeInt(playerCount);
            } catch (IOException e) {
                System.out.println("[SidebarBungee] Error creating response: " + e.getMessage());
            }
            return baos.toByteArray();
        }
    }
}
