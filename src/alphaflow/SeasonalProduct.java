package alphaflow;

public class SeasonalProduct extends Product {
    private final double discountRate;

    public SeasonalProduct(String id, String name, double costPrice, double sellPrice, int stock, int minThreshold, double discountRate) {
        super(id, name, costPrice, sellPrice, stock, minThreshold);
        this.discountRate = discountRate;
    }

    public double getDiscountRate() { return discountRate; }

    @Override
    public double calculateSuggestedPrice() {
        double discounted = sellPrice * discountRate;
        return Math.max(discounted, costPrice * 1.05);
    }

    @Override
    public String getCategoryType() {
        return "SEA";
    }

    @Override
    public String toFileString() {
        return super.toFileString() + "|" + discountRate;
    }
}
