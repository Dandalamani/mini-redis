import java.util.concurrent.ConcurrentHashMap;

public class KeyValueStore {
    private final ConcurrentHashMap<String, ValueEntry> map = new ConcurrentHashMap<>();

    // ttlSeconds = -1 means the key never expires
    public void set(String key, String value, long ttlSeconds) {
        long expiry = (ttlSeconds == -1)
                ? -1
                : System.currentTimeMillis() + ttlSeconds * 1000;
        map.put(key, new ValueEntry(value, expiry));
    }

    public String get(String key) {
        ValueEntry entry = map.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            map.remove(key, entry); // remove only if it's still the same entry
            return null;
        }
        return entry.value();
    }

    public boolean delete(String key) {
        ValueEntry removed = map.remove(key);
        return removed != null && !removed.isExpired();
    }

    public boolean exists(String key) {
        return get(key) != null;
    }

    // -2 = key not found, -1 = no expiry, otherwise seconds left
    public long ttl(String key) {
        ValueEntry entry = map.get(key);
        if (entry == null) return -2;
        if (entry.expiryTimeMillis() == -1) return -1;

        long remaining = entry.expiryTimeMillis() - System.currentTimeMillis();
        if (remaining <= 0) {
            map.remove(key, entry);
            return -2;
        }
        return (remaining + 999) / 1000; // round up
    }

    public void removeExpired() {
        map.forEach((key, entry) -> {
            if (entry.isExpired()) {
                map.remove(key, entry);
            }
        });
    }

    public int size() {
        return map.size();
    }

    public java.util.Map<String, ValueEntry> entries() {
        return java.util.Collections.unmodifiableMap(map);
    }

    public void restore(String key, ValueEntry entry) {
        map.put(key, entry);
    }
}