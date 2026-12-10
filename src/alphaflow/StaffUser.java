package alphaflow;

import java.util.Scanner;

/**
 * Warehouse / purchaser role. Restricted permissions: stock operations only.
 * Cannot change prices or view profit reports. Overrides showMenu() to
 * demonstrate polymorphism with behaviour different from MerchantUser.
 */
public class StaffUser extends User {

    public StaffUser(String userId, String username, String role) {
        super(userId, username, role);
    }

    @Override
    public void showMenu(InventoryManager manager, FileStorage storage,
                         AIHelper aiHelper, Scanner scanner) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== Staff menu (" + username + ") =====");
            System.out.println("1. View all products");
            System.out.println("2. Search products");
            System.out.println("3. Stock in");
            System.out.println("4. Stock out (sales)");
            System.out.println("5. Low stock alert");
            System.out.println("6. View transaction records");
            System.out.println("0. Save and logout");
            System.out.print("Choose an option: ");

            int choice = readInt(scanner, "");
            if (choice == Integer.MIN_VALUE) {
                continue;
            }

            switch (choice) {
                case 1:
                    printAllProducts(manager);
                    break;
                case 2:
                    System.out.print("Enter keyword: ");
                    String keyword = scanner.nextLine();
                    Product[] found = manager.searchProducts(keyword);
                    if (found.length == 0) {
                        System.out.println("No match found.");
                    } else {
                        for (int i = 0; i < found.length; i++) {
                            System.out.println("- " + found[i]);
                        }
                    }
                    break;
                case 3:
                    stockFlow(manager, storage, scanner, true);
                    break;
                case 4:
                    stockFlow(manager, storage, scanner, false);
                    break;
                case 5:
                    printLowStock(manager);
                    break;
                case 6:
                    printTransactions(manager);
                    break;
                case 0:
                    storage.saveProducts(manager);
                    storage.saveTransactions(manager);
                    System.out.println("Data saved. Goodbye, " + username + ".");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option or no permission.");
            }
        }
    }

    private void stockFlow(InventoryManager manager, FileStorage storage,
                           Scanner scanner, boolean isIn) {
        System.out.print("Product ID: ");
        String id = scanner.nextLine().trim();
        int qty = readInt(scanner, "Quantity: ");
        if (qty == Integer.MIN_VALUE || qty <= 0) {
            System.out.println("Invalid quantity.");
            return;
        }
        System.out.print("Note: ");
        String note = scanner.nextLine().trim();
        boolean ok = isIn
                ? manager.stockIn(id, qty, note)
                : manager.stockOut(id, qty, note);
        if (ok) {
            storage.saveProducts(manager);
            storage.saveTransactions(manager);
            System.out.println("Stock updated and saved.");
        } else {
            System.out.println("Failed: product not found or not enough stock.");
        }
    }

    private void printTransactions(InventoryManager manager) {
        int count = manager.getTransactionCount();
        if (count == 0) {
            System.out.println("No transactions recorded.");
            return;
        }
        System.out.println("---- Recent transactions (" + count + ") ----");
        int start = Math.max(0, count - 20);
        for (int i = start; i < count; i++) {
            System.out.println(manager.getTransactionAt(i));
        }
    }
}
