package net.bungeeban.commands;

import net.bungeeban.BungeeBan;
import net.bungeeban.ban.PlayerDataManager;
import net.bungeeban.util.DurationParser;
import net.bungeeban.util.MessageUtil;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.config.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BanCommand extends Command {

    private final BungeeBan plugin;

    public BanCommand(BungeeBan plugin) {
        super("ban", "bungeeban.ban");
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Configuration cfg = plugin.getConfigYml();

        if (!sender.hasPermission("bungeeban.ban")) {
            MessageUtil.send(sender, cfg.getString("messages.no-permission"));
            return;
        }

        if (args.length < 1) {
            MessageUtil.send(sender, cfg.getString("messages.usage-ban"));
            return;
        }

        String targetName = args[0];

        // Le joueur a-t-il déjà été vu sur le réseau (en ligne ou historique) ?
        ProxiedPlayer online = ProxyServer.getInstance().getPlayer(targetName);
        PlayerDataManager.PlayerRecord record = plugin.getPlayerDataManager().getRecord(targetName);

        if (online == null && record == null) {
            MessageUtil.send(sender, cfg.getString("messages.player-not-found"));
            return;
        }

        // Détermine si args[1] est une durée valide
        Long durationMillis = null;
        int reasonStartIndex = 1;

        if (args.length >= 2) {
            Long parsed = DurationParser.parse(args[1]);
            if (parsed != null) {
                durationMillis = parsed;
                reasonStartIndex = 2;
            }
        }

        if (durationMillis == null) {
            // Pas de durée fournie -> utilise la valeur par défaut du config.yml
            durationMillis = DurationParser.parse(cfg.getString("default-duration", "perm"));
            if (durationMillis == null) durationMillis = -1L;
        }

        String reason = args.length > reasonStartIndex
                ? String.join(" ", java.util.Arrays.copyOfRange(args, reasonStartIndex, args.length))
                : "Aucune raison spécifiée";

        long expiry = durationMillis == -1 ? -1 : System.currentTimeMillis() + durationMillis;
        String realName = online != null ? online.getName() : record.lastKnownName;
        String staffName = sender.getName();

        plugin.getBanManager().banName(realName, reason, staffName, expiry);

        // Si le joueur est en ligne, on le kick immédiatement
        if (online != null) {
            String template = expiry == -1
                    ? cfg.getString("messages.kick-message-perm")
                    : cfg.getString("messages.kick-message-temp");

            String remaining = expiry == -1 ? "Jamais" : DurationParser.formatRemaining(expiry - System.currentTimeMillis());

            String kickMsg = template
                    .replace("%reason%", reason)
                    .replace("%staff%", staffName)
                    .replace("%remaining%", remaining);

            online.disconnect(TextComponent.fromLegacyText(MessageUtil.color(kickMsg)));
        }

        String durationLabel = expiry == -1 ? "Permanent" : DurationParser.formatRemaining(expiry - System.currentTimeMillis());

        MessageUtil.send(sender, MessageUtil.replace(cfg.getString("messages.ban-success"),
                "%player%", realName,
                "%duration%", durationLabel,
                "%reason%", reason));
    }
}
