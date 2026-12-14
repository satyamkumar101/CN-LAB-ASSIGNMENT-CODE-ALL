import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Server {

    // Store numbers received from the 3 clients
    static int[] numbers = new int[3];

    // Barrier for 3 client threads
    static CyclicBarrier barrier =
            new CyclicBarrier(3);

    // Find GCD
    static int gcd(int a, int b) {

        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }

        return Math.abs(a);
    }

    // Find LCM of two numbers
    static int lcm(int a, int b) {

        return Math.abs(a * b) / gcd(a, b);
    }

    // Find LCM of three numbers
    static int calculateLCM(int a, int b, int c) {

        return lcm(lcm(a, b), c);
    }

    // Thread for each client
    static class ClientHandler extends Thread {

        Socket socket;
        int clientNumber;

        ClientHandler(Socket socket, int clientNumber) {

            this.socket = socket;
            this.clientNumber = clientNumber;
        }

        public void run() {

            try {

                BufferedReader in =
                        new BufferedReader(
                                new InputStreamReader(
                                        socket.getInputStream()
                                )
                        );

                PrintWriter out =
                        new PrintWriter(
                                socket.getOutputStream(),
                                true
                        );

                // Receive integer
                int number =
                        Integer.parseInt(
                                in.readLine()
                        );

                // Store number
                numbers[clientNumber] = number;

                System.out.println(
                        "Client " +
                        (clientNumber + 1) +
                        " sent: " + number
                );

                // Send acknowledgement
                out.println(
                        "Acknowledgement received"
                );

                // Wait for all 3 clients
                barrier.await();

                // Now all 3 numbers are available
                int result =
                        calculateLCM(
                                numbers[0],
                                numbers[1],
                                numbers[2]
                        );

                // Send LCM
                out.println(
                        "LCM = " + result
                );

                socket.close();

            } catch (Exception e) {

                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args)
            throws Exception {

        ServerSocket serverSocket =
                new ServerSocket(5000);

        System.out.println(
                "Server started..."
        );

        System.out.println(
                "Waiting for 3 clients..."
        );

        // Accept exactly 3 clients
        for (int i = 0; i < 3; i++) {

            Socket socket =
                    serverSocket.accept();

            System.out.println(
                    "Client " +
                    (i + 1) +
                    " connected."
            );

            // Create a thread
            new ClientHandler(
                    socket,
                    i
            ).start();
        }

        serverSocket.close();
    }
}

//Conclusion

//In this program, I learned how to handle multiple TCP clients using threads and coordinate their execution using CyclicBarrier. Each client sends an integer to the server, and the server waits until all three clients have provided their numbers. After receiving all values, the server calculates their LCM using GCD and sends the result back to the clients. This exercise helped me understand multithreading, synchronization, client coordination, and parallel network processing.