package net.bungeeban.commands;

import net.bungeeban.BungeeBan;
import net.bungeeban.ban.PlayerDataManager;
import net.bungeeban.util.MessageUtil;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.config.Configuration;

import java.util.regex.Pattern;

public class UnbanIpCommand extends Command {

    private static final Pattern IP_PATTERN = Pattern.compile("^\\d{1,3}(\\.\\d{1,3}){3}$");

    private final BungeeBan plugin;

    public UnbanIpCommand(BungeeBan plugin) {
        super("unbanip", "bungeeban.unbanip");
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Configuration cfg = plugin.getConfigYml();

        if (!sender.hasPermission("bungeeban.unbanip")) {
            MessageUtil.send(sender, cfg.getString("messages.no-permission"));
            return;
        }

        if (args.length < 1) {
            MessageUtil.send(sender, cfg.getString("messages.usage-unbanip"));
            return;
        }

        String target = args[0];
        String ip;

        if (IP_PATTERN.matcher(target).matches()) {
            ip = target;
        } else {
            PlayerDataManager.PlayerRecord record = plugin.getPlayerDataManager().getRecord(target);
            if (record == null || record.lastIp == null) {
                MessageUtil.send(sender, cfg.getString("messages.player-not-found"));
                return;
            }
            ip = record.lastIp;
        }

        if (!plugin.getBanManager().isIpBanned(ip)) {
            MessageUtil.send(sender, cfg.getString("messages.not-banned"));
            return;
        }

        plugin.getBanManager().unbanIp(ip);
        MessageUtil.send(sender, MessageUtil.replace(cfg.getString("messages.unbanip-success"), "%player%", target + " (" + ip + ")"));
    }
}
