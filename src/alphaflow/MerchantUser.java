package alphaflow;

import java.util.Scanner;

/**
 * Merchant / store owner role. Full permissions: pricing, reports, AI tools,
 * and product management. Demonstrates polymorphism by overriding showMenu().
 */
public class MerchantUser extends User {

    public MerchantUser(String userId, String username, String role) {
        super(userId, username, role);
    }

    @Override
    public void showMenu(InventoryManager manager, FileStorage storage,
                         AIHelper aiHelper, Scanner scanner) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== Merchant menu (" + username + ") =====");
            System.out.println("1. View all products");
            System.out.println("2. Search products");
            System.out.println("3. Add product");
            System.out.println("4. Update sell price");
            System.out.println("5. Delete product");
            System.out.println("6. Stock in / stock out");
            System.out.println("7. Low stock alert");
            System.out.println("8. AI: generate selling points");
            System.out.println("9. AI: restock & clearance advice");
            System.out.println("10. AI: daily business report");
            System.out.println("11. Export business report (.txt)");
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
                    addProductFlow(manager, storage, scanner);
                    break;
                case 4:
                    updatePriceFlow(manager, storage, scanner);
                    break;
                case 5:
                    deleteProductFlow(manager, storage, scanner);
                    break;
                case 6:
                    stockFlow(manager, storage, scanner);
                    break;
                case 7:
                    printLowStock(manager);
                    break;
                case 8:
                    aiSellingPoints(manager, aiHelper, scanner);
                    break;
                case 9:
                    aiRestockAdvice(manager, aiHelper);
                    break;
                case 10:
                    aiDailyReport(manager, storage, aiHelper);
                    break;
                case 11:
                    boolean ok = storage.exportBusinessReport(
                            manager, "Report exported manually by " + username + ".");
                    System.out.println(ok ? "Report exported."
                            : "Export failed. Check file permissions.");
                    break;
                case 0:
                    storage.saveProducts(manager);
                    storage.saveTransactions(manager);
                    System.out.println("Data saved. Goodbye, " + username + ".");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    /** Adds a product, choosing the concrete subclass at runtime (polymorphism). */
    private void addProductFlow(InventoryManager manager, FileStorage storage, Scanner scanner) {
        System.out.print("Product ID (e.g. P004): ");
        String id = scanner.nextLine().trim();
        System.out.print("Product name: ");
        String name = scanner.nextLine().trim();
        double cost = readDouble(scanner, "Cost price: ");
        double sell = readDouble(scanner, "Sell price: ");
        int stock = readInt(scanner, "Stock quantity: ");
        int threshold = readInt(scanner, "Low-stock threshold: ");

        if (cost == Double.NaN || sell == Double.NaN
                || stock == Integer.MIN_VALUE || threshold == Integer.MIN_VALUE
                || cost < 0 || sell < 0 || stock < 0 || threshold < 0) {
            System.out.println("Invalid values. Product not added.");
            return;
        }

        System.out.print("Type (STD = standard / SEA = seasonal): ");
        String type = scanner.nextLine().trim().toUpperCase();
        boolean added;
        if ("SEA".equals(type)) {
            double discount = readDouble(scanner, "Discount rate (e.g. 0.80): ");
            if (discount == Double.NaN || discount <= 0 || discount > 1) {
                System.out.println("Invalid discount. Product not added.");
                return;
            }
            added = manager.addProduct(
                    new SeasonalProduct(id, name, cost, sell, stock, threshold, discount));
        } else {
            added = manager.addProduct(
                    new StandardProduct(id, name, cost, sell, stock, threshold));
        }
        if (added) {
            storage.saveProducts(manager);
            System.out.println("Product added and saved.");
        } else {
            System.out.println("Failed: duplicate ID or inventory full.");
        }
    }

    private void updatePriceFlow(InventoryManager manager, FileStorage storage, Scanner scanner) {
        System.out.print("Product ID to update: ");
        String id = scanner.nextLine().trim();
        double newPrice = readDouble(scanner, "New sell price: ");
        if (newPrice == Double.NaN || newPrice <= 0) {
            System.out.println("Invalid price.");
            return;
        }
        if (manager.updateSellPrice(id, newPrice)) {
            storage.saveProducts(manager);
            System.out.println("Price updated and saved.");
        } else {
            System.out.println("Product not found or invalid price.");
        }
    }

    private void deleteProductFlow(InventoryManager manager, FileStorage storage, Scanner scanner) {
        System.out.print("Product ID to delete: ");
        String id = scanner.nextLine().trim();
        if (manager.deleteProductById(id)) {
            storage.saveProducts(manager);
            System.out.println("Product deleted and saved.");
        } else {
            System.out.println("Product not found.");
        }
    }

    private void stockFlow(InventoryManager manager, FileStorage storage, Scanner scanner) {
        System.out.print("Product ID: ");
        String id = scanner.nextLine().trim();
        int qty = readInt(scanner, "Quantity: ");
        if (qty == Integer.MIN_VALUE || qty <= 0) {
            System.out.println("Invalid quantity.");
            return;
        }
        System.out.print("Type (IN / OUT): ");
        String type = scanner.nextLine().trim().toUpperCase();
        System.out.print("Note: ");
        String note = scanner.nextLine().trim();
        boolean ok;
        if ("IN".equals(type)) {
            ok = manager.stockIn(id, qty, note);
        } else if ("OUT".equals(type)) {
            ok = manager.stockOut(id, qty, note);
        } else {
            System.out.println("Invalid type.");
            return;
        }
        if (ok) {
            storage.saveProducts(manager);
            storage.saveTransactions(manager);
            System.out.println("Stock updated and saved.");
        } else {
            System.out.println("Failed: product not found or not enough stock.");
        }
    }

    /** AI feature 1: generate 3 selling points for one product, with fallback. */
    private void aiSellingPoints(InventoryManager manager, AIHelper aiHelper, Scanner scanner) {
        System.out.print("Product ID for AI selling points: ");
        String id = scanner.nextLine().trim();
        int idx = manager.findProductIndexById(id);
        if (idx < 0) {
            System.out.println("Product not found.");
            return;
        }
        Product p = manager.getProductAt(idx);
        String prompt = "You are an e-commerce copywriter. Write 3 short high-conversion "
                + "selling points for this product. Product: " + p.getName()
                + ", cost " + String.format("%.2f", p.getCostPrice())
                + ", current price " + String.format("%.2f", p.getSellPrice())
                + ", suggested price " + String.format("%.2f", p.calculateSuggestedPrice())
                + ". Answer with 3 numbered lines only.";

        try {
            System.out.println("--- AI selling points ---");
            System.out.println(aiHelper.ask(prompt));
        } catch (AIServiceException e) {
            System.out.println("[AI service offline, switched to local rules engine]");
            System.out.println("1. " + p.getName() + " - value for money at "
                    + String.format("%.2f", p.getSellPrice()) + ".");
            System.out.println("2. Suggested price " + String.format("%.2f", p.calculateSuggestedPrice())
                    + " based on " + p.getCategoryType() + " pricing rule.");
            if (p.isLowStock()) {
                System.out.println("3. Limited stock - only " + p.getStock() + " left, order soon.");
            } else {
                System.out.println("3. In stock now - " + p.getStock() + " units available.");
            }
        }
    }

    /** AI feature 2: restock & clearance advice built from low-stock data. */
    private void aiRestockAdvice(InventoryManager manager, AIHelper aiHelper) {
        Product[] low = manager.getLowStockProducts();
        StringBuilder sb = new StringBuilder();
        sb.append("You are a retail operations advisor. Based on the data below, ")
          .append("give 1) restock priority order and 2) clearance suggestions. Be concise.\n");
        sb.append(manager.buildBusinessSummaryForAI());
        sb.append("Low stock items:\n");
        for (int i = 0; i < low.length; i++) {
            sb.append("- ").append(low[i].getId()).append(" ").append(low[i].getName())
              .append(" stock ").append(low[i].getStock())
              .append(" threshold ").append(low[i].getMinThreshold()).append("\n");
        }
        if (low.length == 0) {
            sb.append("(none)\n");
        }

        try {
            System.out.println("--- AI restock & clearance advice ---");
            System.out.println(aiHelper.ask(sb.toString()));
        } catch (AIServiceException e) {
            System.out.println("[AI service offline, switched to local rules engine]");
            System.out.println("Restock priority by threshold gap:");
            if (low.length == 0) {
                System.out.println("- No low-stock items. Keep current levels.");
            } else {
                for (int i = 0; i < low.length; i++) {
                    Product p = low[i];
                    int gap = p.getMinThreshold() - p.getStock() + 1;
                    System.out.println("- " + p.getId() + " " + p.getName()
                            + ": restock at least " + gap + " units.");
                }
            }
            double potential = manager.calculatePotentialRevenue();
            if (potential > manager.calculateTotalCostValue() * 1.5) {
                System.out.println("Clearance: healthy margin, no heavy discount needed.");
            } else {
                System.out.println("Clearance: consider a small bundle discount to speed up sales.");
            }
        }
    }

    /** AI feature 3: one-click daily business report, also exported to .txt. */
    private void aiDailyReport(InventoryManager manager, FileStorage storage, AIHelper aiHelper) {
        String prompt = "Write a short daily business review (3-4 sentences) for a small "
                + "e-commerce seller. Cover inventory value, margin space and one actionable "
                + "suggestion. Data:\n" + manager.buildBusinessSummaryForAI();

        String aiText;
        try {
            aiText = aiHelper.ask(prompt);
        } catch (AIServiceException e) {
            System.out.println("[AI service offline, switched to local rules engine]");
            double cost = manager.calculateTotalCostValue();
            double revenue = manager.calculatePotentialRevenue();
            if (revenue > cost * 1.5) {
                aiText = "Inventory value " + String.format("%.2f", cost)
                        + ", potential revenue " + String.format("%.2f", revenue)
                        + ". Margin is healthy; keep monitoring stock levels.";
            } else {
                aiText = "Inventory value " + String.format("%.2f", cost)
                        + ", potential revenue " + String.format("%.2f", revenue)
                        + ". Margin is thin; review pricing and consider promotions.";
            }
        }

        System.out.println("--- Daily business report ---");
        System.out.println(aiText);
        boolean ok = storage.exportBusinessReport(manager, aiText);
        System.out.println(ok ? "Report saved to business_report.txt."
                : "Failed to save report file.");
    }
}
