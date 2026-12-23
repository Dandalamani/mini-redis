import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), 6379);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner keyboard = new Scanner(System.in)) {

            System.out.print("> ");
            while (keyboard.hasNextLine()) {
                String line = keyboard.nextLine();
                out.println(line);
                if (line.trim().equalsIgnoreCase("QUIT")) break;
                System.out.println(in.readLine());
                System.out.print("> ");
            }
        }
    }
}