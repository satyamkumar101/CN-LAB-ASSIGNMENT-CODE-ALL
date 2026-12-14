import java.io.Serializable;

class User implements Serializable {
    String name;
    String dob;
    String userId;
    String password;

    User(String name, String dob, String userId, String password) {
        this.name = name;
        this.dob = dob;
        this.userId = userId;
        this.password = password;
    }
}

//Conclusion

//In this program, I learned how to implement TCP client-server communication for user registration and login. The client sends user details and login credentials to the server, while the server stores and verifies the information using a HashMap. I also learned how to serialize and deserialize data into a suitable format for communication. This exercise helped me understand the basic concept of user registration, authentication, and data exchange over a network.