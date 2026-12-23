import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExpirationManager {
    private final KeyValueStore store;
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(task -> {
                Thread thread = new Thread(task, "expiry-cleaner");
                thread.setDaemon(true); // won't keep the program running
                return thread;
            });

    public ExpirationManager(KeyValueStore store) {
        this.store = store;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(store::removeExpired, 5, 5, TimeUnit.SECONDS);
    }

    public void stop() {
        scheduler.shutdown();
    }
}