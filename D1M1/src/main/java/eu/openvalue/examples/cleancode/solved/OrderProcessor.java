package eu.openvalue.examples.cleancode.solved;

import java.util.List;
import java.util.Optional;

public class OrderProcessor {

    private static final double FREE_SHIPPING_THRESHOLD = 100.0;
    private static final double SHIPPING_COST           = 4.99;
    private static final double PROMO_SAVE10_RATE       = 0.10;
    private static final double PROMO_SAVE20_RATE       = 0.20;

    public Optional<String> processOrder(String customerEmail, List<OrderItem> items, String promoCode) {
        if (!isValidOrder(customerEmail, items)) {
            return Optional.empty();
        }

        double subtotal  = calculateSubtotal(items);
        double afterPromo = applyPromoDiscount(subtotal, promoCode);
        double finalTotal = applyShipping(afterPromo);

        saveOrder(customerEmail, finalTotal);
        sendConfirmationEmail(customerEmail);

        return Optional.of(formatReceipt(customerEmail, items, afterPromo, finalTotal));
    }

    private boolean isValidOrder(String customerEmail, List<OrderItem> items) {
        return customerEmail != null && !customerEmail.isBlank()
            && items != null && !items.isEmpty();
    }

    private double calculateSubtotal(List<OrderItem> items) {
        return items.stream()
                    .mapToDouble(OrderItem::calculateSubtotal)
                    .sum();
    }

    private double applyPromoDiscount(double total, String promoCode) {
        if (promoCode == null) return total;
        return switch (promoCode) {
            case "SAVE10" -> total * (1 - PROMO_SAVE10_RATE);
            case "SAVE20" -> total * (1 - PROMO_SAVE20_RATE);
            default       -> total;
        };
    }

    private double applyShipping(double total) {
        return total > FREE_SHIPPING_THRESHOLD ? total : total + SHIPPING_COST;
    }

    private String formatReceipt(String customerEmail, List<OrderItem> items,
                                  double subtotal, double finalTotal) {
        boolean freeShipping = subtotal > FREE_SHIPPING_THRESHOLD;
        StringBuilder receipt = new StringBuilder();
        receipt.append("ORDER RECEIPT\n");
        receipt.append("Customer: ").append(customerEmail).append("\n");
        receipt.append("Items:\n");
        for (OrderItem item : items) {
            receipt.append("  - ")
                   .append(item.getName())
                   .append(" x").append(item.getQuantity())
                   .append(" @ ").append(String.format("%.2f", item.getPrice()))
                   .append("\n");
        }
        receipt.append("Subtotal: ").append(String.format("%.2f", subtotal)).append("\n");
        receipt.append("Shipping: ").append(freeShipping ? "FREE" : String.format("%.2f", SHIPPING_COST)).append("\n");
        receipt.append("Total:    ").append(String.format("%.2f", finalTotal)).append("\n");
        return receipt.toString();
    }

    private void saveOrder(String customerEmail, double total) {
        String orderId = "ORD-" + System.currentTimeMillis();
        System.out.println("Saving order " + orderId + " to database...");
    }

    private void sendConfirmationEmail(String customerEmail) {
        System.out.println("Sending confirmation email to " + customerEmail);
    }
}
