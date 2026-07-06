package net.bungeeban.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parse des chaînes de durée du style: 30s, 10m, 2h, 7d, 3w, 1mo, 1y
 * ainsi que des combinaisons: 1d12h30m
 * Retourne -1 pour un ban permanent ("perm", "permanent", "-1").
 */
public final class DurationParser {

    private static final Pattern TOKEN = Pattern.compile("(\\d+)(y|mo|w|d|h|m|s)");

    private DurationParser() {}

    /**
     * @return durée en millisecondes à ajouter à now, ou -1 si permanent,
     *         ou 0 si le format est invalide et vide.
     */
    public static Long parse(String input) {
        if (input == null || input.isEmpty()) return null;
        String normalized = input.trim().toLowerCase();

        if (normalized.equals("perm") || normalized.equals("permanent") || normalized.equals("-1")) {
            return -1L;
        }

        Matcher matcher = TOKEN.matcher(normalized);
        long totalMillis = 0;
        boolean found = false;

        while (matcher.find()) {
            found = true;
            long value = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2);
            totalMillis += toMillis(value, unit);
        }

        if (!found) return null; // format invalide
        return totalMillis;
    }

    private static long toMillis(long value, String unit) {
        switch (unit) {
            case "s":  return value * 1000L;
            case "m":  return value * 60L * 1000L;
            case "h":  return value * 60L * 60L * 1000L;
            case "d":  return value * 24L * 60L * 60L * 1000L;
            case "w":  return value * 7L * 24L * 60L * 60L * 1000L;
            case "mo": return value * 30L * 24L * 60L * 60L * 1000L;
            case "y":  return value * 365L * 24L * 60L * 60L * 1000L;
            default:   return 0L;
        }
    }

    /**
     * Formate une durée restante (en ms) en texte lisible, ex: "2j 3h 15m"
     */
    public static String formatRemaining(long millis) {
        if (millis < 0) return "Permanent";
        if (millis == 0) return "Expiré";

        long seconds = millis / 1000;
        long days = seconds / 86400;
        seconds %= 86400;
        long hours = seconds / 3600;
        seconds %= 3600;
        long minutes = seconds / 60;
        seconds %= 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("j ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (days == 0 && hours == 0) sb.append(seconds).append("s");

        return sb.toString().trim();
    }
}
