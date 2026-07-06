package net.bungeeban.ban;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Conserve un historique nom(lowercase) -> {uuid, dernière IP connue}
 * afin de pouvoir bannir/ban-ip un joueur même s'il n'a jamais été vu
 * en ligne depuis le démarrage du proxy, et pour retrouver l'IP d'un
 * joueur hors-ligne au moment du /banip.
 */
public class PlayerDataManager {

    public static class PlayerRecord {
        public String uuid;
        public String lastIp;
        public String lastKnownName; // casse d'origine

        public PlayerRecord(String uuid, String lastIp, String lastKnownName) {
            this.uuid = uuid;
            this.lastIp = lastIp;
            this.lastKnownName = lastKnownName;
        }
    }

    private final Map<String, PlayerRecord> records = new ConcurrentHashMap<>();
    private final File file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Logger logger;

    public PlayerDataManager(File dataFolder, Logger logger) {
        this.logger = logger;
        this.file = new File(dataFolder, "players.json");
        load();
    }

    public void updateRecord(String name, String uuid, String ip) {
        records.put(name.toLowerCase(), new PlayerRecord(uuid, ip, name));
        save();
    }

    public PlayerRecord getRecord(String name) {
        return records.get(name.toLowerCase());
    }

    public boolean hasSeen(String name) {
        return records.containsKey(name.toLowerCase());
    }

    private void load() {
        if (!file.exists()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type type = new TypeToken<HashMap<String, PlayerRecord>>() {}.getType();
            Map<String, PlayerRecord> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                records.putAll(loaded);
            }
        } catch (IOException e) {
            logger.warning("Impossible de charger players.json: " + e.getMessage());
        }
    }

    public synchronized void save() {
        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                gson.toJson(records, writer);
            }
        } catch (IOException e) {
            logger.warning("Impossible de sauvegarder players.json: " + e.getMessage());
        }
    }
}
