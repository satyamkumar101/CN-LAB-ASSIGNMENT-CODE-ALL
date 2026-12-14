import java.io.*;
import java.net.*;
import java.util.*;

public class UDPServer {

    static final int PORT = 5000;

    public static void main(String[] args) {

        HashMap<String, Account> accounts = new HashMap<>();

        try {

            DatagramSocket socket = new DatagramSocket(PORT);

            System.out.println("UDP Server started");
            System.out.println("Server listening on port: " + PORT);

            byte[] buffer = new byte[1024];

            // Receive 5 accounts
            for (int i = 0; i < 5; i++) {

                DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                socket.receive(packet);

                String message = new String(
                        packet.getData(),
                        0,
                        packet.getLength(),
                        "UTF-8"
                );

                try {

                    Account account =
                            Account.deserialize(message);

                    accounts.put(account.userId, account);

                    System.out.println("Account received:");
                    System.out.println(
                            "Account No: " + account.accountNo
                    );
                    System.out.println(
                            "Name: " + account.name
                    );
                    System.out.println(
                            "Type: " + account.type
                    );
                    System.out.println(
                            "User ID: " + account.userId
                    );
                    System.out.println();

                    sendMessage(
                            socket,
                            packet.getAddress(),
                            packet.getPort(),
                            "Account Registered Successfully"
                    );

                } catch (Exception e) {

                    sendMessage(
                            socket,
                            packet.getAddress(),
                            packet.getPort(),
                            "Invalid Account"
                    );
                }
            }

            // Receive login credentials
            DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            String message = new String(
                    packet.getData(),
                    0,
                    packet.getLength(),
                    "UTF-8"
            );

            try {

                Credentials credentials =
                        Credentials.deserialize(message);

                Account account =
                        accounts.get(credentials.userId);

                String response;

                if (account != null &&
                        account.password.equals(credentials.password)) {

                    response =
                            "Log In Successful and now you can transfer";

                } else {

                    response = "Log In Unsuccessful";
                }

                sendMessage(
                        socket,
                        packet.getAddress(),
                        packet.getPort(),
                        response
                );

                System.out.println("Login request received");
                System.out.println(
                        "User ID: " + credentials.userId
                );
                System.out.println(
                        "Response: " + response
                );

            } catch (Exception e) {

                sendMessage(
                        socket,
                        packet.getAddress(),
                        packet.getPort(),
                        "Log In Unsuccessful"
                );
            }

            socket.close();

        } catch (IOException e) {

            System.out.println(
                    "Server Error: " + e.getMessage()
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
}

//Conclusion

//In this question, I learned how to implement banking account registration and login using UDP communication. The client sends account details and login credentials to the server, where the data is serialized, stored, and verified. This helped me understand UDP-based data transfer along with basic authentication and data handling.