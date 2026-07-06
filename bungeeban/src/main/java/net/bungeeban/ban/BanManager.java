package net.bungeeban.ban;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class BanManager {

    // clé = nom (lowercase) pour les bans "nom", ou adresse IP pour les bans IP
    private final Map<String, BanEntry> nameBans = new ConcurrentHashMap<>();
    private final Map<String, BanEntry> ipBans = new ConcurrentHashMap<>();

    private final File nameBansFile;
    private final File ipBansFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Logger logger;

    public BanManager(File dataFolder, Logger logger) {
        this.logger = logger;
        if (!dataFolder.exists()) dataFolder.mkdirs();
        this.nameBansFile = new File(dataFolder, "bans.json");
        this.ipBansFile = new File(dataFolder, "ip_bans.json");
        load();
    }

    // ---------- Ban par nom ----------

    public void banName(String name, String reason, String bannedBy, long expiry) {
        nameBans.put(name.toLowerCase(), new BanEntry(name.toLowerCase(), reason, bannedBy, System.currentTimeMillis(), expiry, false));
        save();
    }

    public boolean unbanName(String name) {
        boolean removed = nameBans.remove(name.toLowerCase()) != null;
        if (removed) save();
        return removed;
    }

    public BanEntry getNameBan(String name) {
        BanEntry entry = nameBans.get(name.toLowerCase());
        if (entry != null && entry.isExpired()) {
            nameBans.remove(name.toLowerCase());
            save();
            return null;
        }
        return entry;
    }

    public boolean isNameBanned(String name) {
        return getNameBan(name) != null;
    }

    // ---------- Ban par IP ----------

    public void banIp(String ip, String reason, String bannedBy, long expiry) {
        ipBans.put(ip, new BanEntry(ip, reason, bannedBy, System.currentTimeMillis(), expiry, true));
        save();
    }

    public boolean unbanIp(String ip) {
        boolean removed = ipBans.remove(ip) != null;
        if (removed) save();
        return removed;
    }

    public BanEntry getIpBan(String ip) {
        BanEntry entry = ipBans.get(ip);
        if (entry != null && entry.isExpired()) {
            ipBans.remove(ip);
            save();
            return null;
        }
        return entry;
    }

    public boolean isIpBanned(String ip) {
        return getIpBan(ip) != null;
    }

    public Map<String, BanEntry> getAllNameBans() {
        return nameBans;
    }

    public Map<String, BanEntry> getAllIpBans() {
        return ipBans;
    }

    // ---------- Persistance ----------

    private void load() {
        loadMap(nameBansFile, nameBans);
        loadMap(ipBansFile, ipBans);
    }

    private void loadMap(File file, Map<String, BanEntry> target) {
        if (!file.exists()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type type = new TypeToken<HashMap<String, BanEntry>>() {}.getType();
            Map<String, BanEntry> loaded = gson.fromJson(reader, type);
            if (loaded != null) target.putAll(loaded);
        } catch (IOException e) {
            logger.warning("Impossible de charger " + file.getName() + ": " + e.getMessage());
        }
    }

    public synchronized void save() {
        saveMap(nameBansFile, nameBans);
        saveMap(ipBansFile, ipBans);
    }

    private void saveMap(File file, Map<String, BanEntry> source) {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            gson.toJson(source, writer);
        } catch (IOException e) {
            logger.warning("Impossible de sauvegarder " + file.getName() + ": " + e.getMessage());
        }
    }
}
