import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket =
            new ServerSocket(5000);

        System.out.println("Server started...");
        System.out.println("Waiting for client...");

        Socket socket =
            serverSocket.accept();

        System.out.println("Client connected.");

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

        HashMap<String, User> users =
            new HashMap<>();

        // Receive 5 users
        for (int i = 0; i < 5; i++) {

            String message = in.readLine();

            User user =
                NSP.deserializeUser(message);

            users.put(user.userId, user);

            System.out.println(
                "Registered: " + user.userId
            );
        }

        // Receive login credentials
        String message = in.readLine();

        Credentials credentials =
            NSP.deserializeCredentials(message);

        // Search user
        User user =
            users.get(credentials.userId);

        if (user != null &&
            user.password.equals(credentials.password)) {

            out.println("Log In Successful");

        } else {

            out.println("Log In Unsuccessful");
        }

        socket.close();
        serverSocket.close();
    }
}