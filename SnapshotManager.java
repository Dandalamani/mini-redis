import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class SnapshotManager {
    private final KeyValueStore store;
    private final Path file = Path.of("dump.txt");
    private final Path tempFile = Path.of("dump.tmp");

    public SnapshotManager(KeyValueStore store) {
        this.store = store;
    }

    // synchronized: only one save at a time
    public synchronized void save() throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            for (var item : store.entries().entrySet()) {
                ValueEntry entry = item.getValue();
                if (entry.isExpired()) continue;

                // Tabs are safe: keys and values can't contain spaces or tabs
                out.write(entry.expiryTimeMillis() + "\t" + item.getKey() + "\t" + entry.value());
                out.newLine();
            }
        }
        // Replace the old file only after the new one is fully written
        Files.move(tempFile, file,
                StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    public void load() throws IOException {
        if (!Files.exists(file)) return;

        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String[] parts = line.split("\t");
            if (parts.length != 3) continue;

            ValueEntry entry = new ValueEntry(parts[2], Long.parseLong(parts[0]));
            if (!entry.isExpired()) {
                store.restore(parts[1], entry);
            }
        }
    }
}