package alphaflow;

import java.util.Scanner;

/**
 * AlphaFlow - main entry point.
 * Team: AlphaFlow | Track: Business & Productivity
 * Scenario: small-seller / e-commerce operations inventory & pricing assistant.
 *
 * This class wires together authentication, role-specific menus (polymorphism),
 * persistence, and the AI helper with fallback. The previous test main() has
 * been replaced by this real menu-driven entry point.
 */
public class AlphaFlow {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        InventoryManager manager = new InventoryManager(100, 200);
        FileStorage storage = new FileStorage(
                "products.txt", "transactions.txt", "business_report.txt");
        AIHelper aiHelper = new AIHelper("config.txt", "ai_log.txt");
        AuthService auth = new AuthService();

        storage.loadProducts(manager);
        storage.loadTransactions(manager);

        System.out.println("==============================================");
        System.out.println(" AlphaFlow - Inventory & Pricing Assistant");
        System.out.println("==============================================");
        if (!aiHelper.isConfigured()) {
            System.out.println("[Notice] AI not configured. AI features will use "
                    + "local rule engine until config.txt is filled in.");
        }

        User currentUser = auth.login(scanner);
        while (currentUser != null) {
            currentUser.showMenu(manager, storage, aiHelper, scanner);
            System.out.print("Switch user? (y = yes, any other key = exit): ");
            String answer = scanner.nextLine().trim();
            if (!"y".equalsIgnoreCase(answer)) {
                break;
            }
            currentUser = auth.login(scanner);
        }

        storage.saveProducts(manager);
        storage.saveTransactions(manager);
        System.out.println("Session ended. All data saved. Goodbye.");
        scanner.close();
    }
}
