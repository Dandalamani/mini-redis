public final class ValueEntry {
    private final String value;
    private final long expiryTimeMillis; // -1 means never expires

    public ValueEntry(String value, long expiryTimeMillis) {
        this.value = value;
        this.expiryTimeMillis = expiryTimeMillis;
    }

    public String value() {
        return value;
    }

    public long expiryTimeMillis() {
        return expiryTimeMillis;
    }

    public boolean isExpired() {
        return expiryTimeMillis != -1
                && System.currentTimeMillis() >= expiryTimeMillis;
    }
}