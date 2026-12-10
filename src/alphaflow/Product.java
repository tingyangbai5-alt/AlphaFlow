package alphaflow;

public abstract class Product {
    protected String id;
    protected String name;
    protected double costPrice;
    protected double sellPrice;
    protected int stock;
    protected int minThreshold;

    public Product(String id, String name, double costPrice, double sellPrice, int stock, int minThreshold) {
        this.id = id;
        this.name = name;
        this.costPrice = costPrice;
        this.sellPrice = sellPrice;
        this.stock = stock;
        this.minThreshold = minThreshold;
    }

    public abstract double calculateSuggestedPrice();
    public abstract String getCategoryType();

    public String getId() { return id; }
    public String getName() { return name; }
    public double getCostPrice() { return costPrice; }
    public double getSellPrice() { return sellPrice; }
    public void setSellPrice(double sellPrice) { this.sellPrice = sellPrice; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getMinThreshold() { return minThreshold; }

    public boolean isLowStock() {
        return stock <= minThreshold;
    }

    public String toFileString() {
        return getCategoryType() + "|" + id + "|" + name + "|" + costPrice + "|" + sellPrice + "|" + stock + "|" + minThreshold;
    }

    @Override
    public String toString() {
        String alert = isLowStock() ? " [LOW STOCK ALERT]" : "";
        return String.format("[%s] %s (%s) | Cost: %.2f | Price: %.2f | Suggested: %.2f | Stock: %d%s",
                id, name, getCategoryType(), costPrice, sellPrice, calculateSuggestedPrice(), stock, alert);
    }
}
