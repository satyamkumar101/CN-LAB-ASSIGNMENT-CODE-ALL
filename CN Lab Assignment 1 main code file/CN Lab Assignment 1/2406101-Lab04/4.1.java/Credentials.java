import java.io.Serializable;

class Credentials implements Serializable {
    String userId;
    String password;

    Credentials(String userId, String password) {
        this.userId = userId;
        this.password = password;
    }
}