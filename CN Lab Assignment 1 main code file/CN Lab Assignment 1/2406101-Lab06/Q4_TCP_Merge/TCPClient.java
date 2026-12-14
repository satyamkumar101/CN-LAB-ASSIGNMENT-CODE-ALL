import java.io.*;
import java.net.*;
import java.util.*;

public class TCPClient {

    static final int PORT = 5000;

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            Socket socket =
                    new Socket(
                            "127.0.0.1",
                            PORT
                    );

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

            System.out.print(
                    "Enter size of array: "
            );

            int n = sc.nextInt();

            if (n <= 0) {

                System.out.println(
                        "Invalid array size"
                );

                socket.close();
                return;
            }

            int[] arr = new int[n];

            System.out.println(
                    "Enter " +
                    n +
                    " integers in ascending order:"
            );

            for (int i = 0; i < n; i++) {

                arr[i] = sc.nextInt();
            }

            for (int i = 1; i < n; i++) {

                if (arr[i] < arr[i - 1]) {

                    System.out.println(
                            "Array is not sorted."
                    );

                    socket.close();
                    return;
                }
            }

            ArrayData data =
                    new ArrayData(arr);

            String message =
                    data.serialize();

            out.println(message);
            out.flush();

            System.out.println();
            System.out.println(
                    "Sent to server: " +
                    message
            );

            String acknowledgement =
                    in.readLine();

            System.out.println(
                    "Server: " +
                    acknowledgement
            );

            String result =
                    in.readLine();

            System.out.println(
                    "Merged array received: " +
                    result
            );

            ArrayData merged =
                    ArrayData.deserialize(result);

            System.out.println(
                    "Final sorted array:"
            );

            for (int value : merged.arr) {

                System.out.print(
                        value + " "
                );
            }

            System.out.println();

            socket.close();
            sc.close();

        } catch (IOException e) {

            System.out.println(
                    "Client Error: " +
                    e.getMessage()
            );
        }
    }
}