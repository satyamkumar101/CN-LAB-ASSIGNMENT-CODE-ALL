class NSP {

    // User -> NSP
    static String serialize(User u) {
        return u.name + "|" + u.dob + "|" +
               u.userId + "|" + u.password;
    }

    // NSP -> User
    static User deserializeUser(String s) {
        String[] p = s.split("\\|", -1);

        return new User(
            p[0],
            p[1],
            p[2],
            p[3]
        );
    }

    // Credentials -> NSP
    static String serialize(Credentials c) {
        return c.userId + "|" + c.password;
    }

    // NSP -> Credentials
    static Credentials deserializeCredentials(String s) {
        String[] p = s.split("\\|", -1);

        return new Credentials(
            p[0],
            p[1]
        );
    }
}