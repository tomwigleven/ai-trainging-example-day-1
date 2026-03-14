package eu.openvalue.examples.cleancode.solved;

public class OrderItem {

    public enum ItemType { PHYSICAL, DIGITAL }

    private static final double DIGITAL_DISCOUNT_RATE   = 0.95;
    private static final double BULK_DISCOUNT_RATE      = 0.90;
    private static final int    BULK_QUANTITY_THRESHOLD = 10;

    private final String   name;
    private final double   price;
    private final int      quantity;
    private final ItemType type;

    public OrderItem(String name, double price, int quantity, ItemType type) {
        this.name     = name;
        this.price    = price;
        this.quantity = quantity;
        this.type     = type;
    }

    public double calculateSubtotal() {
        double subtotal = price * quantity;
        if (type == ItemType.DIGITAL) {
            subtotal *= DIGITAL_DISCOUNT_RATE;
        }
        if (quantity > BULK_QUANTITY_THRESHOLD) {
            subtotal *= BULK_DISCOUNT_RATE;
        }
        return subtotal;
    }

    public String   getName()     { return name; }
    public double   getPrice()    { return price; }
    public int      getQuantity() { return quantity; }
    public ItemType getType()     { return type; }
}
