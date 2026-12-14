import java.io.*;
import java.net.*;

public class UDPServer {
    private DatagramSocket socket;
    private boolean running;
    private byte[] buffer = new byte[256];

    public UDPServer(int port) throws SocketException, UnknownHostException {
        // IMPORTANT: Binding to localhost (127.0.0.1) for security and learning purposes.
        // This means the server will only accept connections from the local machine.
        // For production use or to accept connections from other machines, you would use:
        // socket = new DatagramSocket(port); // This binds to all available interfaces (0.0.0.0).
        // or
        // socket = new DatagramSocket(port, InetAddress.getByName("your pucblc.ip"));

        // For learning and experimentation, localhost is recomended as it:
        // 1. Doesn't require firewall configuration.
        // 2. Is more secure (not exposed to the network).
        // 3. Works even without internet connection.
        
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        socket = new DatagramSocket(port, localhost);

        System.out.println("UDP server started on " + localhost.getHostAddress() + ":" + port);
        System.out.println("NOTE: Server is bound to localhost only. Connections from other machines will be refused.");

    }
    public void run() {
        running  = true;

        while (running) {
            try {
                // Create a Datagram Packet to receive data.
                DatagramPacket packet = new DatagramPacket(buffer,buffer.length);

                // Receive a packet (this method blocks until a packet arrives).
                socket.receive(packet);

                // Extract information from the recived packet.
                InetAddress clientAddress = packet.getAddress();
                int clientPort = packet.getPort();
                String received = new String(packet.getData(), 0, packet.getLength());

                System.out.println("Received from " + clientAddress + ":" + clientPort + "-" + received);

                // Prepare response.
                String response = "Echo: " + received;
                byte[] responseData = response.getBytes();

                // Create a packet with the response data, client address, and port.
                DatagramPacket responsePacket = new DatagramPacket(
                    responseData,
                    responseData.length,
                    clientAddress,
                    clientPort
                );

                // Send the reponse back to the client.
                socket.send(responsePacket);

                // Clear the buffer for the next message.
                buffer = new byte[256];

                } catch (IOException e) {
                    System.out.println("Error in server: " + e.getMessage());
            }
        }

    } public void stop() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    public static void main(String[] args) {
        int port = 5000; // Default port
        
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number. Using default port 5000.");
            }
        }

        try {
            UDPServer server = new UDPServer(port);

            System.out.println("\n=== UDP Echo Server ===");
            System.out.println("Server is running on localhost only for security.");
            System.out.println("Client must connect to 127.0.0.1:" + port);
            System.out.println("Press Ctrl+C to stop the server.\n");

            server.run();
        }catch (SocketException e) {
            System.out.println("Could not start server: " + e.getMessage());
        } catch (UnknownHostException e) {
            System.out.println("Could not bind to localhost: " + e.getMessage());
        }
    }
}

// Conclusion

//  From this program, I learned how to create a UDP server in Java using DatagramSocket and DatagramPacket.
// I learned how the server receives data from a client and identifies the client's IP address and port number.
// I understood how to send a response back to the client using UDP packets.
// The server works as an Echo Server, which sends the received message back with "Echo: " added.
// Overall, I learned the basic concept of connectionless communication using UDP and how client-server communication works.



UDP server started on 127.0.0.1:5000

=== UDP Echo Server ===
Server is running on localhost only for security.
Client must connect to 127.0.0.1:5000
Press Ctrl+C to stop the server.

Received from /127.0.0.1:xxxxx - Hello Server