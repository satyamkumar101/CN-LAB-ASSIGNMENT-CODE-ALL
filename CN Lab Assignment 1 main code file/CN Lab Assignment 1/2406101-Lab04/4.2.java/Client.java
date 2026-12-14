import java.io.*;
import java.net.*;
import java.util.*;

public class Client {

    public static void main(String[] args)
            throws Exception {

        Socket socket =
                new Socket(
                        "localhost",
                        5000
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

        Scanner sc =
                new Scanner(System.in);

        // Enter integer
        System.out.print(
                "Enter an integer: "
        );

        int number =
                sc.nextInt();

        // Send integer to server
        out.println(number);

        // Receive acknowledgement
        String acknowledgement =
                in.readLine();

        System.out.println(
                "Server: " +
                acknowledgement
        );

        // Wait for LCM
        String result =
                in.readLine();

        System.out.println(
                "Server: " +
                result
        );

        socket.close();
        sc.close();
    }
}