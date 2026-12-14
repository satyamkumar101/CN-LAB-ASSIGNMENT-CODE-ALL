import java.io.*;
import java.net.*;

public class TCPServer {
    private ServerSocket serverSocket;
    private boolean running;
    
    public TCPServer(int port) throws IOException {
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        serverSocket = new ServerSocket(port, 50, localhost);
        System.out.println("TCP server started on port " + localhost.getHostAddress() + ":" + port);
        System.out.println("NOTE: Server is bound to localhost only. Connections from other machines will be refused.");
    }

    public void run() {
        running = true;
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                Thread handlerThread = new Thread(clientHandler);
                handlerThread.start();
            } catch (IOException e) {
                if (running) {
                    System.out.println("Error accepting client connection: " + e.getMessage());
                }
            }
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            String clientInfo = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
            System.out.println("Client connected: " + clientInfo);

            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("Received from " + clientInfo + "-" + line);
                    out.println("Echo: " + line);
                }
            } catch (IOException e) {
                System.out.println("Connection error with " + clientInfo + ": " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    System.out.println("Error closing client socket: " + e.getMessage());
                }
                System.out.println("Client disconnected: " + clientInfo);
            }
        }
    }
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing server socket: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        int port = 6000; // Default port
        
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number. Using default port 6000.");
            }
        }

        try {
            TCPServer server = new TCPServer(port);
            System.out.println("\n=== TCP Echo Server ===");
            System.out.println("Server is running on localhost only for security.");
            System.out.println("Client must connect to 127.0.0.1:" + port);
            System.out.println("Press Ctrl+C to stop the server.\n");
            server.run();
        } catch (IOException e) {
            System.err.println("Could not start server: " + e.getMessage());
            System.err.println("TIP: Make sure port " + port + " is not already in use.");
        }
    }
}

// Conclusion

// On Day 3, On Lab 3, I learned how to implement TCP client-server communication in Java using Socket and ServerSocket.
// I learned how the client connects to the server and sends messages through a TCP connection.
// I understood how the server uses threads to handle connected clients and send responses.
// I also learned about BufferedReader and PrintWriter for receiving and sending data.
// Overall, I learned the basic working of reliable, connection-oriented TCP communication between a client and server


// TCP server started on port 127.0.0.1:6000

// === TCP Echo Server ===
// Server is running on localhost only for security.
// Client must connect to 127.0.0.1:6000

// Client connected: 127.0.0.1:xxxxx
// Received from 127.0.0.1:xxxxx - Hello Server
// Received from 127.0.0.1:xxxxx - How are you?