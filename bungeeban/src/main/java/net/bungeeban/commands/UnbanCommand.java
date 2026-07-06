package net.bungeeban.commands;

import net.bungeeban.BungeeBan;
import net.bungeeban.util.MessageUtil;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.config.Configuration;

public class UnbanCommand extends Command {

    private final BungeeBan plugin;

    public UnbanCommand(BungeeBan plugin) {
        super("unban", "bungeeban.unban");
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        Configuration cfg = plugin.getConfigYml();

        if (!sender.hasPermission("bungeeban.unban")) {
            MessageUtil.send(sender, cfg.getString("messages.no-permission"));
            return;
        }

        if (args.length < 1) {
            MessageUtil.send(sender, cfg.getString("messages.usage-unban"));
            return;
        }

        String name = args[0];

        if (!plugin.getBanManager().isNameBanned(name)) {
            MessageUtil.send(sender, cfg.getString("messages.not-banned"));
            return;
        }

        plugin.getBanManager().unbanName(name);
        MessageUtil.send(sender, MessageUtil.replace(cfg.getString("messages.unban-success"), "%player%", name));
    }
}
