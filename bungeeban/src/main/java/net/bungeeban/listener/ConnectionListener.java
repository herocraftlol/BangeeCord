package net.bungeeban.listener;

import net.bungeeban.BungeeBan;
import net.bungeeban.ban.BanEntry;
import net.bungeeban.util.DurationParser;
import net.bungeeban.util.MessageUtil;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.event.EventHandler;

import java.net.InetSocketAddress;

public class ConnectionListener implements Listener {

    private final BungeeBan plugin;

    public ConnectionListener(BungeeBan plugin) {
        this.plugin = plugin;
    }

    /**
     * Se déclenche avant que le joueur ne rejoigne complètement le proxy.
     * On y vérifie à la fois le ban par nom et le ban par IP.
     */
    @EventHandler
    public void onLogin(LoginEvent event) {
        PendingConnection connection = event.getConnection();
        String name = connection.getName();
        String ip = ((InetSocketAddress) connection.getSocketAddress()).getAddress().getHostAddress();

        Configuration cfg = plugin.getConfigYml();

        BanEntry nameBan = plugin.getBanManager().getNameBan(name);
        if (nameBan != null) {
            event.setCancelled(true);
            event.setCancelReason(TextComponent.fromLegacyText(MessageUtil.color(buildKickMessage(cfg, nameBan))));
            return;
        }

        BanEntry ipBan = plugin.getBanManager().getIpBan(ip);
        if (ipBan != null) {
            event.setCancelled(true);
            event.setCancelReason(TextComponent.fromLegacyText(MessageUtil.color(buildKickMessage(cfg, ipBan))));
        }
    }

    /**
     * Enregistre / met à jour le nom, l'UUID et la dernière IP connue du joueur
     * afin de pouvoir le bannir plus tard même s'il est hors-ligne.
     */
    @EventHandler
    public void onPostLogin(PostLoginEvent event) {
        String name = event.getPlayer().getName();
        String uuid = event.getPlayer().getUniqueId().toString();
        String ip = event.getPlayer().getSocketAddress() instanceof InetSocketAddress
                ? ((InetSocketAddress) event.getPlayer().getSocketAddress()).getAddress().getHostAddress()
                : "unknown";

        plugin.getPlayerDataManager().updateRecord(name, uuid, ip);
    }

    private String buildKickMessage(Configuration cfg, BanEntry entry) {
        String template = entry.isPermanent()
                ? cfg.getString("messages.kick-message-perm")
                : cfg.getString("messages.kick-message-temp");

        String remaining = entry.isPermanent() ? "Jamais" : DurationParser.formatRemaining(entry.getRemainingMillis());

        return template
                .replace("%reason%", entry.getReason())
                .replace("%staff%", entry.getBannedBy())
                .replace("%remaining%", remaining);
    }
}
