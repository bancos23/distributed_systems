import java.net.*;
import java.io.*;

public class MulticastPeer {
    private final static String INET_ADDR = "224.0.0.3";
    private final static int PORT = 8888;
    private static String CLIENT_NAME = "Peer";

    public static void main(String args[]) {
        if (args.length < 1) {
            System.out.println("Usage: java MulticastPeer <clientName>");
            return;
        } else {
            CLIENT_NAME = args[0];
        }

        MulticastSocket socket = null;
        try {
            InetAddress group = InetAddress.getByName(INET_ADDR);
            socket = new MulticastSocket(PORT);
            NetworkInterface netIf = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
            SocketAddress groupAddress = new InetSocketAddress(group, PORT);
            socket.joinGroup(groupAddress, netIf);
            System.out.println(CLIENT_NAME + " joined the group " + INET_ADDR + ":" + PORT);

            startListening(socket);
            startSending(socket, group);;
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void startSending(MulticastSocket multicastSocket, InetAddress group) {
        new Thread(() -> {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in));
            try {
                while (true) {
                    String stringMessage = bufferedReader.readLine();
                    if (stringMessage == null || stringMessage.equalsIgnoreCase("x")) {
                        System.out.println("Leaving group...");
                        multicastSocket.leaveGroup(group);
                        multicastSocket.close();
                        System.exit(0);
                    }
                    String stringMessageAndClientName = CLIENT_NAME + ": " + stringMessage;
                    byte[] message = stringMessageAndClientName.getBytes();
                    DatagramPacket messageOut = new DatagramPacket(message, message.length, group, PORT);
                    multicastSocket.send(messageOut);
                }
            } catch (IOException e) {
                if (!multicastSocket.isClosed()) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private static void startListening(MulticastSocket multicastSocket) {
        new Thread(() -> {
            while (!multicastSocket.isClosed()) {
                try {
                    byte[] buffer = new byte[1000];
                    DatagramPacket messageIn = new DatagramPacket(buffer, buffer.length);
                    multicastSocket.receive(messageIn);
                    String messageInString = new String(messageIn.getData(), 0, messageIn.getLength());

                    if (!messageInString.startsWith(CLIENT_NAME + ":")) {
                        System.out.println(messageInString);
                    }
                } catch (IOException e) {

                    if (!multicastSocket.isClosed()) {
                        System.out.println("Error receiving message: " + e.getMessage());
                    }
                }
            }
        }).start();
    }


}
