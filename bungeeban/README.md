# BungeeBan v1.1.0

**Plugin de gestion de bans pour BungeeCord et Waterfall**

BungeeBan te permet de bannir les joueurs de ton réseau Minecraft de manière simple et efficace. Que le joueur soit en ligne ou hors-ligne, tu peux le bannir par son pseudo ou par son adresse IP, avec des durées personnalisées ou indéfiniment.

## Fonctionnalités principales

- **Ban par pseudo** — Utilise `/ban` pour bannir un joueur directement
- **Ban par IP** — Utilise `/banip` pour bannir une adresse IP ou un joueur par son IP
- **Bans temporaires ou permanents** — Définis la durée du ban (secondes, minutes, heures, jours, semaines, mois, années) ou utilise `perm` pour un ban définitif
- **Historique des joueurs** — Le plugin mémorise les joueurs qui se sont déjà connectés, permettant de bannir même ceux qui sont hors-ligne
- **Kick automatique** — Les joueurs en ligne sont automatiquement kickés lors du ban
- **Gestion des multi-comptes** — Kick tous les joueurs partageant la même adresse IP

## Téléchargement

📥 **Version actuelle :** [BungeeBan-1.1.0.jar](https://github.com/herocraftlol/BangeeCord/releases/download/v1.1.0/BungeeBan-1.1.0.jar)

## Installation

1. Télécharge le fichier `BungeeBan-1.1.0.jar`
2. Place-le dans le dossier `plugins/` de ton proxy BungeeCord ou Waterfall
3. Redémarre le proxy

## Compilation depuis les sources

Prérequis : Java 17+ et Maven.

```bash
cd bungeeban
mvn clean package
```

Le fichier `BungeeBan.jar` sera généré dans `target/`.

## Commandes

| Commande                                   | Permission           | Description                                              |
|---------------------------------------------|-----------------------|-----------------------------------------------------------|
| `/ban <joueur> [durée] [raison]`           | `bungeeban.ban`       | Bannit un joueur par son nom.                             |
| `/banip <joueur\|ip> [durée] [raison]`      | `bungeeban.banip`     | Bannit un joueur (ou une IP directement) par IP.          |
| `/unban <joueur>`                          | `bungeeban.unban`     | Retire un ban par nom.                                    |
| `/unbanip <joueur\|ip>`                     | `bungeeban.unbanip`   | Retire un ban IP.                                         |
| `/banlist [ip]`                            | `bungeeban.banlist`   | Liste les bans par nom (ou par IP avec l'argument `ip`).  |

### Format des durées

Combine librement les unités suivantes : `s` (secondes), `m` (minutes), `h` (heures),
`d` (jours), `w` (semaines), `mo` (mois ~30j), `y` (années).

Exemples :
- `/ban Steve 1d Spam` → ban de 1 jour
- `/ban Steve 1d12h30m Triche` → ban de 1 jour, 12 heures et 30 minutes
- `/ban Steve perm Cheat évident` → ban permanent
- `/ban Steve` (sans durée) → utilise `default-duration` dans `config.yml` (par défaut `perm`)

### Bannir un joueur hors-ligne

Le plugin retient automatiquement (dans `players.json`) le dernier pseudo, UUID et IP connue
de chaque joueur qui s'est déjà connecté au moins une fois. Cela permet de faire
`/ban` ou `/banip` sur un joueur **hors-ligne**, tant qu'il s'est déjà connecté au moins une
fois depuis l'installation du plugin. Si le joueur n'a jamais été vu, la commande refusera avec
un message d'erreur (il n'existe alors aucune IP connue à bannir).

### Ban IP direct

Tu peux aussi bannir une adresse IP directement sans passer par un nom de joueur :

```
/banip 123.45.67.89 7d Multi-compte de triche
```

## Fichiers de données (dans `plugins/BungeeBan/`)

- `config.yml` — messages et durée par défaut.
- `bans.json` — bans par nom de joueur.
- `ip_bans.json` — bans par IP.
- `players.json` — historique nom → UUID/IP, utilisé pour les bans hors-ligne.

## Permissions

BungeeCord ne fournit pas de système de permissions par défaut pour les joueurs (contrairement
à Bukkit). Il te faut soit :
- un plugin de permissions compatible BungeeCord (LuckPerms, par exemple), soit
- accorder les permissions manuellement via `permissions.yml` du proxy.

La console a toujours accès à toutes les commandes.
