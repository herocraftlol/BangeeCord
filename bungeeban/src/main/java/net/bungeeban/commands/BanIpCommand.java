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

import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class BanIpCommand extends Command {

    // Détection simple d'une adresse IPv4
    private static final Pattern IP_PATTERN = Pattern.compile("^\\d{1,3}(\\.\\d{1,3}){3}$");

    private final BungeeBan plugin;

    public BanIpCommand(BungeeBan plugin) {
        super("banip", "bungeeban.banip");
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Configuration cfg = plugin.getConfigYml();

        if (!sender.hasPermission("bungeeban.banip")) {
            MessageUtil.send(sender, cfg.getString("messages.no-permission"));
            return;
        }

        if (args.length < 1) {
            MessageUtil.send(sender, cfg.getString("messages.usage-banip"));
            return;
        }

        String target = args[0];
        String ipToBan;
        String displayName;
        ProxiedPlayer online = null;

        if (IP_PATTERN.matcher(target).matches()) {
            // L'utilisateur a directement fourni une IP
            ipToBan = target;
            displayName = target;
        } else {
            // C'est un nom de joueur : on cherche son IP (en ligne ou historique)
            online = ProxyServer.getInstance().getPlayer(target);
            if (online != null) {
                ipToBan = ((InetSocketAddress) online.getSocketAddress()).getAddress().getHostAddress();
                displayName = online.getName();
            } else {
                PlayerDataManager.PlayerRecord record = plugin.getPlayerDataManager().getRecord(target);
                if (record == null || record.lastIp == null) {
                    MessageUtil.send(sender, cfg.getString("messages.player-not-found"));
                    return;
                }
                ipToBan = record.lastIp;
                displayName = record.lastKnownName;
            }
        }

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
            durationMillis = DurationParser.parse(cfg.getString("default-duration", "perm"));
            if (durationMillis == null) durationMillis = -1L;
        }

        String reason = args.length > reasonStartIndex
                ? String.join(" ", Arrays.copyOfRange(args, reasonStartIndex, args.length))
                : "Aucune raison spécifiée";

        long expiry = durationMillis == -1 ? -1 : System.currentTimeMillis() + durationMillis;
        String staffName = sender.getName();

        plugin.getBanManager().banIp(ipToBan, reason, staffName, expiry);

        // Kick tous les joueurs actuellement connectés depuis cette IP
        for (ProxiedPlayer p : ProxyServer.getInstance().getPlayers()) {
            InetSocketAddress addr = (InetSocketAddress) p.getSocketAddress();
            if (addr.getAddress().getHostAddress().equals(ipToBan)) {
                String template = expiry == -1
                        ? cfg.getString("messages.kick-message-perm")
                        : cfg.getString("messages.kick-message-temp");
                String remaining = expiry == -1 ? "Jamais" : DurationParser.formatRemaining(expiry - System.currentTimeMillis());
                String kickMsg = template
                        .replace("%reason%", reason)
                        .replace("%staff%", staffName)
                        .replace("%remaining%", remaining);
                p.disconnect(TextComponent.fromLegacyText(MessageUtil.color(kickMsg)));
            }
        }

        String durationLabel = expiry == -1 ? "Permanent" : DurationParser.formatRemaining(expiry - System.currentTimeMillis());

        MessageUtil.send(sender, MessageUtil.replace(cfg.getString("messages.banip-success"),
                "%player%", displayName + " (" + ipToBan + ")",
                "%duration%", durationLabel,
                "%reason%", reason));
    }
}
