import java.io.IOException;

public class Main {
    public static void main(String[] args) throws Exception {
        KeyValueStore store = new KeyValueStore();
        SnapshotManager snapshots = new SnapshotManager(store);
        snapshots.load();

        new ExpirationManager(store).start();

        // Save once more when the server is stopped with Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                snapshots.save();
            } catch (IOException e) {
                System.out.println("Save on shutdown failed: " + e.getMessage());
            }
        }));

        CommandParser parser = new CommandParser(store, snapshots);
        new TcpServer(6379, parser).start();
    }
}