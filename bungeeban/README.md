# BungeeBan v1.1.0

Plugin BungeeCord permettant de bannir un joueur **par nom** (`/ban`) ou **par IP** (`/banip`),
qu'il soit **en ligne ou hors-ligne**, avec des durées personnalisées ou des bans permanents.

## Compilation

Prérequis : Java 17+ et Maven.

```bash
cd bungeeban
mvn clean package
```

Le jar final se trouve dans `target/BungeeBan.jar`. Place-le dans le dossier `plugins/` de ton
proxy BungeeCord (ou Waterfall), puis redémarre le proxy.

> Le pom.xml compile contre `waterfall-api:1.21-R0.1-SNAPSHOT`. Compatible avec les clients Minecraft
> 1.21+.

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
