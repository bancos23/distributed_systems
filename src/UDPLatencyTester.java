import java.io.*;
import java.net.*;

public class UDPLatencyTester {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage as server: java UDPLatencyTester -s <port>");
            System.out.println("Usage as client: java UDPLatencyTester -c <serverIp> <port>");
            return;
        }

        try {
            if (args[0].equals("-s")) { // Server
                int port = Integer.parseInt(args[1]);
                runServer(port);
            } else if (args[0].equals("-c")) { // Client
                String serverIp = args[1];
                int port = Integer.parseInt(args[2]);
                runClient(serverIp, port);
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            throw new Error(e);
        }
    }

    private static void runServer(int port) throws IOException {
        DatagramSocket socket = new DatagramSocket(port);
        System.out.println("UDP Server listening on port " + port);

        while (true) {
            byte[] buffer = new byte[2048];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            // First receive the packet
            socket.receive(packet);

            // Then print information about it
            System.out.println("Server received packet of size " + packet.getLength() +
                    " bytes from " + packet.getAddress() + ":" + packet.getPort());
            System.out.println("Server sending response back...");

            InetAddress clientAddress = packet.getAddress();
            int clientPort = packet.getPort();
            DatagramPacket response = new DatagramPacket(
                    packet.getData(),
                    packet.getLength(),
                    clientAddress,
                    clientPort
            );
            socket.send(response);
        }
    }

    private static void runClient(String serverIP, int port) throws IOException {
        DatagramSocket socket = new DatagramSocket();
        InetAddress serverAddress = InetAddress.getByName(serverIP);

        // Set a timeout in case the server doesn't respond. 5 seconds.
        socket.setSoTimeout(5 * 1000);

        int[] packetSize = {128, 256, 512, 1024, 2048};

        for (int size : packetSize) {
            byte[] data = new byte[size];
            for (int i = 0; i < size; i++)
                data[i] = (byte) i;

            System.out.println("Client sent packet of size " + data.length +
                    " bytes to " + serverAddress + ":" + port);

            DatagramPacket packet = new DatagramPacket(data, data.length, serverAddress, port);

            long startTime = System.nanoTime();

            socket.send(packet);

            byte[] buffer = new byte[size];
            DatagramPacket response = new DatagramPacket(buffer, buffer.length);

            socket.setSoTimeout(10 * 1000);

            socket.receive(response);

            long endTime = System.nanoTime();
            double durationMs = (endTime - startTime) / 1_000_000.0;

            System.out.printf("Packet Size: %4d bytes, RTT: %.3f ms%n", size, durationMs);
        }

        socket.close();
    }
}
