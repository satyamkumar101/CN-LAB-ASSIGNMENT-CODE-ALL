import java.io.*;
import java.net.*;

public class TCPServer {

    static final int PORT = 5000;

    static int[] array1;
    static int[] array2;

    static int clients = 0;

    public static void main(String[] args) {

        try {

            ServerSocket serverSocket =
                    new ServerSocket(PORT);

            System.out.println("TCP Server started");
            System.out.println(
                    "Server listening on port: " + PORT
            );

            while (clients < 2) {

                Socket socket =
                        serverSocket.accept();

                clients++;

                int clientNumber = clients;

                System.out.println(
                        "Client " +
                        clientNumber +
                        " connected"
                );

                Thread thread =
                        new Thread(() -> {

                            handleClient(
                                    socket,
                                    clientNumber
                            );

                        });

                thread.start();
            }

            synchronized (TCPServer.class) {

                while (clients < 2 ||
                       array1 == null ||
                       array2 == null) {

                    try {
                        TCPServer.class.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }

            int[] merged =
                    mergeArrays(array1, array2);

            String result =
                    new ArrayData(merged).serialize();

            System.out.println();
            System.out.println(
                    "Merged array: " + result
            );

            synchronized (TCPServer.class) {

                TCPServer.class.notifyAll();
            }

            serverSocket.close();

        } catch (IOException e) {

            System.out.println(
                    "Server Error: " +
                    e.getMessage()
            );
        }
    }

    static void handleClient(
            Socket socket,
            int clientNumber) {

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

            String line =
                    in.readLine();

            ArrayData data =
                    ArrayData.deserialize(line);

            if (clientNumber == 1) {

                array1 = data.arr;

            } else {

                array2 = data.arr;
            }

            System.out.println(
                    "Client " +
                    clientNumber +
                    " sent: " +
                    line
            );

            out.println("Array received");

            synchronized (TCPServer.class) {

                TCPServer.class.notifyAll();
            }

            synchronized (TCPServer.class) {

                while (array1 == null ||
                       array2 == null) {

                    try {
                        TCPServer.class.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }

            int[] merged =
                    mergeArrays(array1, array2);

            String result =
                    new ArrayData(merged).serialize();

            out.println(result);
            out.flush();

            socket.close();

        } catch (Exception e) {

            System.out.println(
                    "Client " +
                    clientNumber +
                    " Error: " +
                    e.getMessage()
            );
        }
    }

    static int[] mergeArrays(
            int[] a,
            int[] b) {

        int[] result =
                new int[a.length + b.length];

        int i = 0;
        int j = 0;
        int k = 0;

        while (i < a.length &&
               j < b.length) {

            if (a[i] <= b[j]) {

                result[k] = a[i];
                i++;

            } else {

                result[k] = b[j];
                j++;
            }

            k++;
        }

        while (i < a.length) {

            result[k] = a[i];

            i++;
            k++;
        }

        while (j < b.length) {

            result[k] = b[j];

            j++;
            k++;
        }

        return result;
    }
}

//Conclusion

//In this question, I learned how to use TCP communication with multiple clients to merge two sorted arrays. Each client sends a sorted array to the server, and the server uses threads and synchronization to wait for both arrays before merging them. This exercise helped me understand multithreading, synchronization, TCP communication, serialization, and efficient array merging.