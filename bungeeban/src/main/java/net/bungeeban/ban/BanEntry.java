package net.bungeeban.ban;

/**
 * Représente une sanction (ban nom ou ban IP).
 * expiry == -1 signifie un ban permanent.
 */
public class BanEntry {

    private final String target;      // nom de joueur (lowercase) OU adresse IP
    private final String reason;
    private final String bannedBy;
    private final long createdAt;
    private final long expiry;        // timestamp millis, -1 = permanent
    private final boolean ipBan;

    public BanEntry(String target, String reason, String bannedBy, long createdAt, long expiry, boolean ipBan) {
        this.target = target;
        this.reason = reason;
        this.bannedBy = bannedBy;
        this.createdAt = createdAt;
        this.expiry = expiry;
        this.ipBan = ipBan;
    }

    public String getTarget() {
        return target;
    }

    public String getReason() {
        return reason;
    }

    public String getBannedBy() {
        return bannedBy;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getExpiry() {
        return expiry;
    }

    public boolean isIpBan() {
        return ipBan;
    }

    public boolean isPermanent() {
        return expiry == -1;
    }

    public boolean isExpired() {
        return !isPermanent() && System.currentTimeMillis() >= expiry;
    }

    public long getRemainingMillis() {
        if (isPermanent()) return -1;
        return Math.max(0, expiry - System.currentTimeMillis());
    }
}
