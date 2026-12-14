import java.io.*;
import java.net.*;
import java.util.*;

public class Client {

    public static void main(String[] args)
        throws Exception {

        Socket socket =
            new Socket("localhost", 5000);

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

        // Create 5 users
        User[] users = {

            new User(
                "Aditya",
                "01-01-2005",
                "aditya01",
                "1234"
            ),

            new User(
                "Rahul",
                "05-02-2005",
                "rahul02",
                "2345"
            ),

            new User(
                "Aman",
                "10-03-2005",
                "aman03",
                "3456"
            ),

            new User(
                "Rohit",
                "15-04-2005",
                "rohit04",
                "4567"
            ),

            new User(
                "Karan",
                "20-05-2005",
                "karan05",
                "5678"
            )
        };

        // Send users one at a time
        for (User user : users) {

            String message =
                NSP.serialize(user);

            out.println(message);
        }

        System.out.println(
            "5 users registered."
        );

        // Login
        Scanner sc =
            new Scanner(System.in);

        System.out.print("Enter UserId: ");
        String userId =
            sc.nextLine();

        System.out.print("Enter Password: ");
        String password =
            sc.nextLine();

        Credentials credentials =
            new Credentials(
                userId,
                password
            );

        // Serialize credentials
        String message =
            NSP.serialize(credentials);

        // Send to server
        out.println(message);

        // Receive reply
        String reply =
            in.readLine();

        System.out.println(
            "Server: " + reply
        );

        socket.close();
        sc.close();
    }
}