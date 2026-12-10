package alphaflow;

public class InventoryManager {
    private final Product[] products;
    private int productCount;

    private final Transaction[] transactions;
    private int txCount;

    public InventoryManager(int maxProducts, int maxTransactions) {
        this.products = new Product[maxProducts];
        this.productCount = 0;
        this.transactions = new Transaction[maxTransactions];
        this.txCount = 0;
    }

    public int getProductCount() {
        return productCount;
    }

    public Product getProductAt(int index) {
        if (index < 0 || index >= productCount) {
            return null;
        }
        return products[index];
    }

    public int getTransactionCount() {
        return txCount;
    }

    public Transaction getTransactionAt(int index) {
        if (index < 0 || index >= txCount) {
            return null;
        }
        return transactions[index];
    }

    public boolean addProduct(Product p) {
        if (p == null || productCount >= products.length) {
            return false;
        }
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().equalsIgnoreCase(p.getId())) {
                return false;
            }
        }
        products[productCount] = p;
        productCount++;
        return true;
    }

    public int findProductIndexById(String id) {
        if (id == null) {
            return -1;
        }
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().equalsIgnoreCase(id.trim())) {
                return i;
            }
        }
        return -1;
    }

    public Product[] searchProducts(String keyword) {
        String key = (keyword == null) ? "" : keyword.trim().toLowerCase();
        int matchCount = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().toLowerCase().contains(key)
                    || products[i].getName().toLowerCase().contains(key)) {
                matchCount++;
            }
        }
        Product[] results = new Product[matchCount];
        int idx = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].getId().toLowerCase().contains(key)
                    || products[i].getName().toLowerCase().contains(key)) {
                results[idx] = products[i];
                idx++;
            }
        }
        return results;
    }

    public boolean deleteProductById(String id) {
        int idx = findProductIndexById(id);
        if (idx == -1) {
            return false;
        }
        for (int i = idx; i < productCount - 1; i++) {
            products[i] = products[i + 1];
        }
        products[productCount - 1] = null;
        productCount--;
        return true;
    }

    public boolean stockIn(String productId, int qty, String note) {
        if (qty <= 0) {
            return false;
        }
        int idx = findProductIndexById(productId);
        if (idx == -1) {
            return false;
        }
        Product p = products[idx];
        p.setStock(p.getStock() + qty);
        recordTransaction(p.getId(), "IN", qty, note);
        return true;
    }

    public boolean stockOut(String productId, int qty, String note) {
        if (qty <= 0) {
            return false;
        }
        int idx = findProductIndexById(productId);
        if (idx == -1) {
            return false;
        }
        Product p = products[idx];
        if (p.getStock() < qty) {
            return false;
        }
        p.setStock(p.getStock() - qty);
        recordTransaction(p.getId(), "OUT", qty, note);
        return true;
    }

    public boolean updateSellPrice(String productId, double newPrice) {
        if (newPrice <= 0) {
            return false;
        }
        int idx = findProductIndexById(productId);
        if (idx == -1) {
            return false;
        }
        products[idx].setSellPrice(newPrice);
        return true;
    }

    public void recordTransaction(String productId, String type, int quantity, String note) {
        if (txCount >= transactions.length) {
            return;
        }
        String txId = "TX" + String.format("%04d", txCount + 1);
        transactions[txCount] = new Transaction(txId, productId, type, quantity, note);
        txCount++;
    }

    public Product[] getLowStockProducts() {
        int count = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].isLowStock()) {
                count++;
            }
        }
        Product[] lowList = new Product[count];
        int idx = 0;
        for (int i = 0; i < productCount; i++) {
            if (products[i].isLowStock()) {
                lowList[idx] = products[i];
                idx++;
            }
        }
        return lowList;
    }

    public double calculateTotalCostValue() {
        double total = 0.0;
        for (int i = 0; i < productCount; i++) {
            total += products[i].getCostPrice() * products[i].getStock();
        }
        return total;
    }

    public double calculatePotentialRevenue() {
        double total = 0.0;
        for (int i = 0; i < productCount; i++) {
            total += products[i].getSellPrice() * products[i].getStock();
        }
        return total;
    }

    public String buildBusinessSummaryForAI() {
        StringBuilder sb = new StringBuilder();
        sb.append("Total Products: ").append(productCount)
          .append(", Total Inventory Cost: ").append(String.format("%.2f", calculateTotalCostValue()))
          .append(", Potential Revenue: ").append(String.format("%.2f", calculatePotentialRevenue()))
          .append(", Transactions: ").append(txCount).append("\n");
        for (int i = 0; i < productCount; i++) {
            Product p = products[i];
            sb.append("- ").append(p.getId()).append(" ").append(p.getName())
              .append(" [").append(p.getCategoryType()).append("]")
              .append(" Cost: ").append(p.getCostPrice())
              .append(" Price: ").append(p.getSellPrice())
              .append(" Suggested: ").append(String.format("%.2f", p.calculateSuggestedPrice()))
              .append(" Stock: ").append(p.getStock())
              .append(" Threshold: ").append(p.getMinThreshold()).append("\n");
        }
        return sb.toString();
    }
}
