package alphaflow;

public class StandardProduct extends Product {
    public StandardProduct(String id, String name, double costPrice, double sellPrice, int stock, int minThreshold) {
        super(id, name, costPrice, sellPrice, stock, minThreshold);
    }

    @Override
    public double calculateSuggestedPrice() {
        return costPrice * 1.35;
    }

    @Override
    public String getCategoryType() {
        return "STD";
    }
}
