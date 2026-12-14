class Credentials {

    String userId;
    String password;

    Credentials() {
    }

    Credentials(String userId, String password) {

        this.userId = userId;
        this.password = password;
    }

    String serialize() {
        return userId + "|" + password;
    }

    static Credentials deserialize(String line) {

        String[] p = line.split("\\|", -1);

        if (p.length != 2) {
            throw new IllegalArgumentException(
                    "Invalid Credentials format"
            );
        }

        Credentials c = new Credentials();

        c.userId = p[0];
        c.password = p[1];

        return c;
    }
}