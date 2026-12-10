package alphaflow;

import java.util.Scanner;

/**
 * Authentication service with built-in test accounts (no users.txt needed).
 * Handles login and role switching. Uses a plain String array for storage.
 */
public class AuthService {

    private static final String[] ACCOUNTS = {
            "U001|owner|pass123|MERCHANT",
            "U002|staff|pass123|STAFF"
    };

    /**
     * Prompts for username and password, then returns the matching User object.
     * Returns null when the user chooses to exit or fails too many times.
     */
    public User login(Scanner scanner) {
        int attempts = 0;
        while (attempts < 3) {
            System.out.println();
            System.out.println("===== AlphaFlow login =====");
            System.out.print("Username (owner / staff, or 'q' to quit): ");
            String username = scanner.nextLine().trim();
            if ("q".equalsIgnoreCase(username) || "quit".equalsIgnoreCase(username)) {
                return null;
            }
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();

            User user = authenticate(username, password);
            if (user != null) {
                System.out.println("Login success. Welcome, " + user.getUsername()
                        + " (" + user.getRole() + ").");
                return user;
            }
            attempts++;
            System.out.println("Invalid username or password. Attempts left: "
                    + (3 - attempts));
        }
        System.out.println("Too many failed attempts. Exiting.");
        return null;
    }

    /** Finds an account in the built-in array and builds the correct User subclass. */
    private User authenticate(String username, String password) {
        for (int i = 0; i < ACCOUNTS.length; i++) {
            String[] parts = ACCOUNTS[i].split("\\|");
            if (parts.length < 4) {
                continue;
            }
            if (parts[1].equalsIgnoreCase(username) && parts[2].equals(password)) {
                return createUser(parts[0], parts[1], parts[3]);
            }
        }
        return null;
    }

    /** Factory method: returns a role-specific User (polymorphic creation). */
    private User createUser(String id, String name, String role) {
        if ("STAFF".equalsIgnoreCase(role)) {
            return new StaffUser(id, name, role);
        }
        return new MerchantUser(id, name, role);
    }
}
