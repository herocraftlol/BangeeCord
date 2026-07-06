package net.bungeeban.util;

import net.md_5.bungee.api.CommandSender;

public final class PermissionUtil {

    public static final String ADMIN_WILDCARD = "bungeeban.admin";

    private PermissionUtil() {}

    /**
     * @return true si le sender a la permission wildcard "bungeeban.admin"
     *         OU la permission spécifique demandée. La console a toujours accès.
     */
    public static boolean has(CommandSender sender, String node) {
        return sender.hasPermission(ADMIN_WILDCARD) || sender.hasPermission(node);
    }
}
