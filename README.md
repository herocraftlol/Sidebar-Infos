# SidebarNetwork

Plugin de sidebar personnalisable pour serveurs Minecraft avec support BungeeCord et PlaceholderAPI.

## Fonctionnalités

- **Sidebar personnalisé** : Affiche des informations en temps réel aux joueurs
- **Support BungeeCord** : Affiche le nombre de joueurs sur tout le réseau
- **PlaceholderAPI** : Compatible avec tous les placeholders PAPI
- **TabList** : Personnalisation du header et footer de la liste des joueurs
- **Zones** : Différents layouts selon la zone du serveur
- **Configuration flexible** : Titre et lignes entièrement personnalisables

## Placeholders disponibles

- `%server_name%` - Nom du serveur
- `%network_players%` - Joueurs sur le réseau BungeeCord
- `%server_address%` - Adresse IP du serveur
- `%online%` - Joueurs en ligne
- `%max_players%` - Slots maximum
- `%player%` - Nom du joueur

Tous les placeholders PlaceholderAPI sont également supportés.

## Installation

1. Téléchargez la dernière version depuis la section [Releases](https://github.com/herocraftlol/Sidebar-Infos/releases)
2. Placez le fichier `.jar` dans le dossier `plugins` de votre serveur
3. Redémarrez le serveur
4. Modifiez la configuration dans `plugins/SidebarNetwork/config.yml`

## Permissions

| Permission | Description | Défaut |
|------------|-------------|--------|
| `sidebar.reload` | Permet de recharger la configuration | op |
| `sidebar.zone` | Permet de créer des zones | op |

## Commandes

- `/sidebar reload` - Recharge la configuration

## Configuration

Le fichier `config.yml` permet de configurer :
- L'intervalle de rafraîchissement
- Le titre et les lignes du sidebar
- Les layouts personnalisés
- Le header/footer de la tablist

## Compatibilité

- **Serveur** : Paper/Spigot 1.21+
- **Java** : 21+
- **Dépendances recommandées** : PlaceholderAPI, BungeeCord/Velocity

## Auteur

Tututte
