package fuelwise;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** In-memory account store backing the sign-up screen. */
public final class AccountStore {
    /** Admin accounts are identified by the email they sign up or log in with. */
    public static final String ADMIN_EMAIL = "admin@fuelwise.ph";

    public static final class Account {
        private final String name;
        private final String email;
        private final String password;
        private final boolean admin;

        Account(String name, String email, String password, boolean admin) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.admin = admin;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public boolean isAdmin() {
            return admin;
        }
    }

    private static final Map<String, Account> ACCOUNTS = new LinkedHashMap<>();
    private static Account current;

    static {
        ACCOUNTS.put("demo@fuelwise.ph",
                new Account("Demo Driver", "demo@fuelwise.ph", "fuelwise123", false));
        ACCOUNTS.put(ADMIN_EMAIL,
                new Account("Station Admin", ADMIN_EMAIL, "fuelwise123", true));
    }

    private AccountStore() {
    }

    /** True when the email is an assigned admin identifier rather than a guest one. */
    public static boolean isAdminEmail(String email) {
        String key = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        return key.equals(ADMIN_EMAIL) || key.startsWith("admin@") || key.startsWith("admin.");
    }

    public static Account signUp(String name, String email, String password) {
        String key = email.trim().toLowerCase(Locale.ROOT);
        if (ACCOUNTS.containsKey(key)) {
            throw new IllegalArgumentException("That email is already registered. Try logging in.");
        }
        Account account = new Account(name.trim(), key, password, isAdminEmail(key));
        ACCOUNTS.put(key, account);
        current = account;
        return account;
    }

    public static Account login(String email, String password) {
        String key = email.trim().toLowerCase(Locale.ROOT);
        Account account = ACCOUNTS.get(key);
        if (account == null) {
            throw new IllegalArgumentException("No account found for that email.");
        }
        if (!account.password.equals(password)) {
            throw new IllegalArgumentException("Incorrect password. Please try again.");
        }
        current = account;
        return account;
    }

    public static String currentName() {
        return current == null ? "Driver" : current.getName();
    }

    public static String currentEmail() {
        return current == null ? "" : current.getEmail();
    }

    public static boolean currentIsAdmin() {
        return current != null && current.isAdmin();
    }

    public static String initials() {
        String name = currentName().trim();
        if (name.isEmpty()) {
            return "FW";
        }
        String[] parts = name.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                .toUpperCase(Locale.ROOT);
    }
}
