package alphaflow;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class FileStorage {
    private final String productsFile;
    private final String transactionsFile;
    private final String reportFile;

    public FileStorage(String productsFile, String transactionsFile, String reportFile) {
        this.productsFile = productsFile;
        this.transactionsFile = transactionsFile;
        this.reportFile = reportFile;
    }

    public void loadProducts(InventoryManager manager) {
        File file = new File(productsFile);
        if (!file.exists()) {
            seedDefaultProducts(manager);
            saveProducts(manager);
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length < 7) {
                    continue;
                }
                String type = parts[0].trim();
                String id = parts[1].trim();
                String name = parts[2].trim();
                double cost = Double.parseDouble(parts[3].trim());
                double sell = Double.parseDouble(parts[4].trim());
                int stock = Integer.parseInt(parts[5].trim());
                int threshold = Integer.parseInt(parts[6].trim());

                if ("SEA".equalsIgnoreCase(type)) {
                    double discount = (parts.length >= 8) ? Double.parseDouble(parts[7].trim()) : 0.85;
                    manager.addProduct(new SeasonalProduct(id, name, cost, sell, stock, threshold, discount));
                } else {
                    manager.addProduct(new StandardProduct(id, name, cost, sell, stock, threshold));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("[File Notice] Failed to read " + productsFile + ", loaded default products: " + e.getMessage());
            seedDefaultProducts(manager);
        }
    }

    public boolean saveProducts(InventoryManager manager) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(productsFile))) {
            writer.write("# Format: TYPE(STD/SEA)|ID|NAME|COST_PRICE|SELL_PRICE|STOCK|MIN_THRESHOLD|[DISCOUNT_RATE]");
            writer.newLine();
            int count = manager.getProductCount();
            for (int i = 0; i < count; i++) {
                Product p = manager.getProductAt(i);
                if (p != null) {
                    writer.write(p.toFileString());
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("[Error] Failed to save products file: " + e.getMessage());
            return false;
        }
    }

    public void loadTransactions(InventoryManager manager) {
        File file = new File(transactionsFile);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    String txId = parts[0].trim();
                    String pid = parts[1].trim();
                    String type = parts[2].trim();
                    int qty = Integer.parseInt(parts[3].trim());
                    String note = parts[4].trim();
                    manager.recordTransaction(pid, type, qty, note + " (" + txId + ")");
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("[File Notice] Failed to read transactions file: " + e.getMessage());
        }
    }

    public boolean saveTransactions(InventoryManager manager) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(transactionsFile))) {
            writer.write("# Format: TX_ID|PRODUCT_ID|TYPE(IN/OUT)|QUANTITY|NOTE");
            writer.newLine();
            int count = manager.getTransactionCount();
            for (int i = 0; i < count; i++) {
                Transaction t = manager.getTransactionAt(i);
                if (t != null) {
                    writer.write(t.toFileString());
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("[Error] Failed to save transactions file: " + e.getMessage());
            return false;
        }
    }

    public boolean exportBusinessReport(InventoryManager manager, String aiSummary) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reportFile))) {
            writer.write("=== AlphaFlow Business & Inventory Report ===");
            writer.newLine();
            writer.write("Total Product Types: " + manager.getProductCount());
            writer.newLine();
            writer.write("Total Inventory Cost: " + String.format("%.2f", manager.calculateTotalCostValue()));
            writer.newLine();
            writer.write("Potential Inventory Revenue: " + String.format("%.2f", manager.calculatePotentialRevenue()));
            writer.newLine();
            writer.newLine();
            writer.write("--- Product Details ---");
            writer.newLine();
            for (int i = 0; i < manager.getProductCount(); i++) {
                writer.write(manager.getProductAt(i).toString());
                writer.newLine();
            }
            writer.newLine();
            writer.write("--- AI Business Insights & Recommendations ---");
            writer.newLine();
            writer.write(aiSummary != null ? aiSummary : "No AI analysis available.");
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.out.println("[Error] Failed to export business report: " + e.getMessage());
            return false;
        }
    }

    private void seedDefaultProducts(InventoryManager manager) {
        manager.addProduct(new StandardProduct("P001", "Magnetic Power Bank", 48.0, 89.0, 25, 10));
        manager.addProduct(new StandardProduct("P002", "Portable Desk Stand", 18.5, 39.0, 6, 8));
        manager.addProduct(new SeasonalProduct("P003", "Winter Thermal Gloves", 15.0, 35.0, 4, 10, 0.80));
    }
}
