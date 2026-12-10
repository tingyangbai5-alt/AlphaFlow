package alphaflow;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Abstract base class for all system users.
 * Demonstrates inheritance and polymorphism: each concrete user implements
 * its own showMenu() with role-specific permissions and behaviour.
 */
public abstract class User {

    protected String userId;
    protected String username;
    protected String role;

    public User(String userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    /**
     * Polymorphic menu hook. Each subclass provides a different implementation:
     * MerchantUser gets full + AI permissions, StaffUser gets stock-only actions.
     */
    public abstract void showMenu(InventoryManager manager, FileStorage storage,
                                  AIHelper aiHelper, Scanner scanner);

    /** Safe integer read - returns Integer.MIN_VALUE on invalid input, never crashes. */
    protected int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        try {
            int value = scanner.nextInt();
            scanner.nextLine();
            return value;
        } catch (InputMismatchException e) {
            scanner.nextLine();
            System.out.println("[Input] Invalid number. Please try again.");
            return Integer.MIN_VALUE;
        }
    }

    /** Safe double read - returns Double.NaN on invalid input, never crashes. */
    protected double readDouble(Scanner scanner, String prompt) {
        System.out.print(prompt);
        try {
            double value = scanner.nextDouble();
            scanner.nextLine();
            return value;
        } catch (InputMismatchException e) {
            scanner.nextLine();
            System.out.println("[Input] Invalid number. Please try again.");
            return Double.NaN;
        }
    }

    /** Prints every product in a compact list using a plain for loop. */
    protected void printAllProducts(InventoryManager manager) {
        int count = manager.getProductCount();
        if (count == 0) {
            System.out.println("No products in inventory.");
            return;
        }
        System.out.println("---- Product list (" + count + ") ----");
        for (int i = 0; i < count; i++) {
            System.out.println((i + 1) + ". " + manager.getProductAt(i));
        }
    }

    /** Prints all low-stock products found by the manager. */
    protected void printLowStock(InventoryManager manager) {
        Product[] low = manager.getLowStockProducts();
        if (low.length == 0) {
            System.out.println("No low-stock products at the moment.");
            return;
        }
        System.out.println("---- Low stock alert (" + low.length + ") ----");
        for (int i = 0; i < low.length; i++) {
            System.out.println("- " + low[i].getId() + " | " + low[i].getName()
                    + " | Stock " + low[i].getStock()
                    + " / Threshold " + low[i].getMinThreshold());
        }
    }
}
