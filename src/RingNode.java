import java.io.*;
import java.net.*;

public class RingNode {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Usage: java RingNode <listenPort> <nextHost> <nextPort> [message]");
            return;
        }

        int listenPort = Integer.parseInt(args[0]);
        String nextHost = args[1];
        int nextPort = Integer.parseInt(args[2]);
        String initialMessage = args.length >= 4 ? args[3] : null;

        try (ServerSocket server = new ServerSocket(listenPort)) {
            System.out.println("Listening on port " + listenPort + " -> next " + nextHost + ":" + nextPort);

            if (initialMessage != null) {
                sendWithRetry(nextHost, nextPort, initialMessage);
            }

            while (true) {
                try (Socket fromPrev = server.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(fromPrev.getInputStream()))) {

                    String msg = in.readLine();
                    if (msg == null) continue;
                    System.out.println("Received: " + msg);

                    sendWithRetry(nextHost, nextPort, msg);
                } catch (IOException e) {
                    System.out.println("Receive error" + e);
                }
            }
        } catch (IOException e) {
            System.out.println("Fatal error" + e);
        }
    }

    private static void sendWithRetry(String host, int port, String msg) {
        while (true) {
            try (Socket s = new Socket(host, port);
                 PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
                out.println(msg);
                System.out.println("Sent: " + msg + " -> " + host + ":" + port);
                return;
            } catch (IOException e) {
                System.out.println("Next node not ready (" + host + ":" + port + "), retrying in 1s...");
                sleep(1000);
            }
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {

        }
    }
}
