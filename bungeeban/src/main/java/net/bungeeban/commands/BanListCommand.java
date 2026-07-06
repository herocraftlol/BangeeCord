package net.bungeeban.commands;

import net.bungeeban.BungeeBan;
import net.bungeeban.ban.BanEntry;
import net.bungeeban.util.DurationParser;
import net.bungeeban.util.MessageUtil;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.config.Configuration;

import java.util.Map;

public class BanListCommand extends Command {

    private final BungeeBan plugin;

    public BanListCommand(BungeeBan plugin) {
        super("banlist", "bungeeban.banlist");
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Configuration cfg = plugin.getConfigYml();

        if (!sender.hasPermission("bungeeban.banlist")) {
            MessageUtil.send(sender, cfg.getString("messages.no-permission"));
            return;
        }

        boolean showIp = args.length > 0 && args[0].equalsIgnoreCase("ip");
        Map<String, BanEntry> bans = showIp ? plugin.getBanManager().getAllIpBans() : plugin.getBanManager().getAllNameBans();

        MessageUtil.send(sender, MessageUtil.replace(cfg.getString("messages.banlist-header"), "%count%", String.valueOf(bans.size())));

        for (BanEntry entry : bans.values()) {
            if (entry.isExpired()) continue;
            String expiry = entry.isPermanent() ? "Permanent" : DurationParser.formatRemaining(entry.getRemainingMillis());
            MessageUtil.send(sender, MessageUtil.replace(cfg.getString("messages.banlist-entry"),
                    "%name%", entry.getTarget(),
                    "%reason%", entry.getReason(),
                    "%expiry%", expiry));
        }
    }
}
