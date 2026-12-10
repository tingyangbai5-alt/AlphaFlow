package alphaflow;

public class Transaction {
    private final String txId;
    private final String productId;
    private final String type;
    private final int quantity;
    private final String note;

    public Transaction(String txId, String productId, String type, int quantity, String note) {
        this.txId = txId;
        this.productId = productId;
        this.type = type;
        this.quantity = quantity;
        this.note = note;
    }

    public String toFileString() {
        return txId + "|" + productId + "|" + type + "|" + quantity + "|" + note;
    }

    @Override
    public String toString() {
        return String.format("[%s] Product: %s | Type: %s | Qty: %d | Note: %s", txId, productId, type, quantity, note);
    }
}
