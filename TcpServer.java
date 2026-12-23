import java.io.IOException;
import java.net.*;
import java.util.concurrent.*;

public class TcpServer {
    private final int port;
    private final CommandParser parser;
    // Up to 10 clients at once; others wait for a free thread
    private final ExecutorService pool = Executors.newFixedThreadPool(10);

    public TcpServer(int port, CommandParser parser) {
        this.port = port;
        this.parser = parser;
    }

    public void start() throws IOException {
        // Accept connections from this computer only, since there's no password
        try (ServerSocket server = new ServerSocket(port, 50, InetAddress.getLoopbackAddress())) {
            System.out.println("Mini Redis listening on port " + port);
            while (true) {
                Socket socket = server.accept();
                pool.execute(new ClientHandler(socket, parser));
            }
        } finally {
            pool.shutdown();
        }
    }
}