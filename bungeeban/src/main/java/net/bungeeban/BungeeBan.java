package net.bungeeban;

import net.bungeeban.ban.BanManager;
import net.bungeeban.ban.PlayerDataManager;
import net.bungeeban.commands.*;
import net.bungeeban.listener.ConnectionListener;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class BungeeBan extends Plugin {

    private static BungeeBan instance;

    private BanManager banManager;
    private PlayerDataManager playerDataManager;
    private Configuration config;

    @Override
    public void onEnable() {
        instance = this;

        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        saveDefaultConfig();
        loadConfig();

        this.banManager = new BanManager(getDataFolder(), getLogger());
        this.playerDataManager = new PlayerDataManager(getDataFolder(), getLogger());

        getProxy().getPluginManager().registerListener(this, new ConnectionListener(this));

        getProxy().getPluginManager().registerCommand(this, new BanCommand(this));
        getProxy().getPluginManager().registerCommand(this, new BanIpCommand(this));
        getProxy().getPluginManager().registerCommand(this, new UnbanCommand(this));
        getProxy().getPluginManager().registerCommand(this, new UnbanIpCommand(this));
        getProxy().getPluginManager().registerCommand(this, new BanListCommand(this));

        getLogger().info("BungeeBan activé avec succès.");
    }

    @Override
    public void onDisable() {
        if (banManager != null) banManager.save();
        if (playerDataManager != null) playerDataManager.save();
    }

    private void saveDefaultConfig() {
        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            try (InputStream in = getResourceAsStream("config.yml")) {
                java.nio.file.Files.copy(in, configFile.toPath());
            } catch (IOException e) {
                getLogger().severe("Impossible de créer config.yml: " + e.getMessage());
            }
        }
    }

    public void loadConfig() {
        try {
            this.config = ConfigurationProvider.getProvider(YamlConfiguration.class)
                    .load(new File(getDataFolder(), "config.yml"));
        } catch (IOException e) {
            getLogger().severe("Impossible de charger config.yml: " + e.getMessage());
        }
    }

    public Configuration getConfigYml() {
        return config;
    }

    public BanManager getBanManager() {
        return banManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public static BungeeBan getInstance() {
        return instance;
    }
}
