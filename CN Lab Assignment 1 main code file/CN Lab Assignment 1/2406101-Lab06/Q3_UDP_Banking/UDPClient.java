import java.net.*;
import java.io.*;
import java.util.*;

public class UDPClient {

    static final int PORT = 5000;

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            DatagramSocket socket =
                    new DatagramSocket();

            InetAddress address =
                    InetAddress.getByName("127.0.0.1");

            Account[] accounts =
                    new Account[5];

            accounts[0] = new Account(
                    1001,
                    "Abhi",
                    "saving",
                    "abhi01",
                    "1234"
            );

            accounts[1] = new Account(
                    1002,
                    "Rahul",
                    "current",
                    "rahul01",
                    "2345"
            );

            accounts[2] = new Account(
                    1003,
                    "Aman",
                    "saving",
                    "aman01",
                    "3456"
            );

            accounts[3] = new Account(
                    1004,
                    "Riya",
                    "current",
                    "riya01",
                    "4567"
            );

            accounts[4] = new Account(
                    1005,
                    "Priya",
                    "saving",
                    "priya01",
                    "5678"
            );

            // Send 5 accounts
            for (int i = 0; i < 5; i++) {

                String message =
                        accounts[i].serialize();

                sendMessage(
                        socket,
                        address,
                        PORT,
                        message
                );

                System.out.println(
                        "Sent Account " +
                        (i + 1) +
                        ": " +
                        message
                );

                String response =
                        receiveMessage(socket);

                System.out.println(
                        "Server: " + response
                );

                System.out.println();
            }

            // Login
            System.out.println("----- LOGIN -----");

            System.out.print("Enter User ID: ");
            String userId = sc.nextLine();

            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            Credentials credentials =
                    new Credentials(userId, password);

            String message =
                    credentials.serialize();

            sendMessage(
                    socket,
                    address,
                    PORT,
                    message
            );

            System.out.println(
                    "Credentials sent: " + message
            );

            String response =
                    receiveMessage(socket);

            System.out.println();
            System.out.println(
                    "Server: " + response
            );

            socket.close();
            sc.close();

        } catch (IOException e) {

            System.out.println(
                    "Client Error: " +
                    e.getMessage()
            );
        }
    }

    static void sendMessage(
            DatagramSocket socket,
            InetAddress address,
            int port,
            String message) throws IOException {

        byte[] data =
                message.getBytes("UTF-8");

        DatagramPacket packet =
                new DatagramPacket(
                        data,
                        data.length,
                        address,
                        port
                );

        socket.send(packet);
    }

    static String receiveMessage(
            DatagramSocket socket) throws IOException {

        byte[] buffer =
                new byte[1024];

        DatagramPacket packet =
                new DatagramPacket(
                        buffer,
                        buffer.length
                );

        socket.receive(packet);

        return new String(
                packet.getData(),
                0,
                packet.getLength(),
                "UTF-8"
        );
    }
}