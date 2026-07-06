package net.bungeeban.commands;

import net.bungeeban.BungeeBan;
import net.bungeeban.util.MessageUtil;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Point d'entrée unique: /bungeeban <ban|banip|unban|unbanip|banlist|help> ...
 * Alias court: /bb
 *
 * On évite volontairement /ban et /banip comme noms de commande racine
 * car "ban" existe déjà côté serveur vanilla/Bukkit et peut entrer en
 * conflit ou prêter à confusion. Tout passe désormais par /bungeeban.
 */
public class BungeeBanCommand extends Command implements TabExecutor {

    private final BungeeBan plugin;

    private final BanCommand banCommand;
    private final BanIpCommand banIpCommand;
    private final UnbanCommand unbanCommand;
    private final UnbanIpCommand unbanIpCommand;
    private final BanListCommand banListCommand;

    private static final List<String> SUBCOMMANDS = List.of("ban", "banip", "unban", "unbanip", "banlist", "help");

    public BungeeBanCommand(BungeeBan plugin) {
        // Pas de permission au niveau racine: chaque sous-commande vérifie la sienne,
        // ce qui permet d'afficher un message d'aide même à ceux qui n'ont accès qu'à
        // une partie des sous-commandes.
        super("bungeeban", "", "bb");
        this.plugin = plugin;
        this.banCommand = new BanCommand(plugin);
        this.banIpCommand = new BanIpCommand(plugin);
        this.unbanCommand = new UnbanCommand(plugin);
        this.unbanIpCommand = new UnbanIpCommand(plugin);
        this.banListCommand = new BanListCommand(plugin);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 1) {
            sendHelp(sender);
            return;
        }

        String sub = args[0].toLowerCase();
        String[] rest = Arrays.copyOfRange(args, 1, args.length);

        switch (sub) {
            case "ban":
                banCommand.handle(sender, rest);
                break;
            case "banip":
                banIpCommand.handle(sender, rest);
                break;
            case "unban":
                unbanCommand.handle(sender, rest);
                break;
            case "unbanip":
                unbanIpCommand.handle(sender, rest);
                break;
            case "banlist":
                banListCommand.handle(sender, rest);
                break;
            case "help":
                sendHelp(sender);
                break;
            default:
                sendHelp(sender);
                break;
        }
    }

    private void sendHelp(CommandSender sender) {
        MessageUtil.send(sender, "&6=== BungeeBan ===");
        MessageUtil.send(sender, "&e/bungeeban ban <joueur> [durée] [raison] &7- Bannit un joueur par nom");
        MessageUtil.send(sender, "&e/bungeeban banip <joueur|ip> [durée] [raison] &7- Bannit par IP");
        MessageUtil.send(sender, "&e/bungeeban unban <joueur> &7- Retire un ban par nom");
        MessageUtil.send(sender, "&e/bungeeban unbanip <joueur|ip> &7- Retire un ban IP");
        MessageUtil.send(sender, "&e/bungeeban banlist [ip] &7- Liste les bans actifs");
        MessageUtil.send(sender, "&7Durées: 30m, 2h, 7d, 1d12h, perm...");
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            return SUBCOMMANDS.stream()
                    .filter(s -> s.startsWith(partial))
                    .collect(Collectors.toList());
        }

        if (args.length >= 2) {
            String sub = args[0].toLowerCase();
            String[] rest = Arrays.copyOfRange(args, 1, args.length);

            switch (sub) {
                case "ban":
                    return banCommand.tabComplete(sender, rest);
                case "banip":
                    return banIpCommand.tabComplete(sender, rest);
                case "banlist":
                    return args.length == 2 ? List.of("ip") : List.of();
                default:
                    return List.of();
            }
        }

        return new ArrayList<>();
    }
}
