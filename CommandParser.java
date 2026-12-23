import java.util.Locale;

public class CommandParser {
    private final KeyValueStore store;
    private final SnapshotManager snapshots;

    public CommandParser(KeyValueStore store, SnapshotManager snapshots) {
        this.store = store;
        this.snapshots = snapshots;
    }

    public String execute(String line) {
        String[] parts = line.trim().split("\\s+");
        String command = parts[0].toUpperCase(Locale.ROOT);

        switch (command) {
            case "SET":
                return set(parts);
            case "GET":
                if (parts.length != 2) return "ERR usage: GET key";
                String value = store.get(parts[1]);
                return value == null ? "(nil)" : value;
            case "DEL":
                if (parts.length != 2) return "ERR usage: DEL key";
                return store.delete(parts[1]) ? "1" : "0";
            case "EXISTS":
                if (parts.length != 2) return "ERR usage: EXISTS key";
                return store.exists(parts[1]) ? "1" : "0";
            case "TTL":
                if (parts.length != 2) return "ERR usage: TTL key";
                return String.valueOf(store.ttl(parts[1]));
            case "DBSIZE":
                return String.valueOf(store.size());
            case "SAVE":
                try {
                    snapshots.save();
                    return "OK";
                } catch (java.io.IOException e) {
                    return "ERR save failed";
                }
            default:
                return "ERR unknown command";
        }
    }

    private String set(String[] parts) {
        String usage = "ERR usage: SET key value [EX seconds]";

        if (parts.length == 3) {
            store.set(parts[1], parts[2], -1);
            return "OK";
        }
        if (parts.length != 5 || !parts[3].equalsIgnoreCase("EX")) {
            return usage;
        }
        try {
            long seconds = Long.parseLong(parts[4]);
            if (seconds <= 0 || seconds > 31_536_000) { // max 1 year
                return "ERR invalid expire time";
            }
            store.set(parts[1], parts[2], seconds);
            return "OK";
        } catch (NumberFormatException e) {
            return "ERR seconds must be a number";
        }
    }
}