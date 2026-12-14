class Account {
    int accountNo;
    String name;
    String type;
    String userId;
    String password;

    Account() {
    }

    Account(int accountNo, String name, String type,
            String userId, String password) {

        this.accountNo = accountNo;
        this.name = name;
        this.type = type;
        this.userId = userId;
        this.password = password;
    }

    String serialize() {
        return accountNo + "|" + name + "|" + type + "|" +
               userId + "|" + password;
    }

    static Account deserialize(String line) {

        String[] p = line.split("\\|", -1);

        if (p.length != 5) {
            throw new IllegalArgumentException("Invalid Account format");
        }

        Account a = new Account();

        a.accountNo = Integer.parseInt(p[0]);
        a.name = p[1];
        a.type = p[2];
        a.userId = p[3];
        a.password = p[4];

        return a;
    }
}