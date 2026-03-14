package eu.openvalue.examples.cleancode.code;

import java.util.List;

public class OrderProcessor {

    private String lastOrderId;
    private double lastTotal;

    // public double calc(List<OrderItem> items) {
    //     double total = 0;
    //     for (OrderItem i : items) {
    //         total += i.p * i.q;
    //     }
    //     return total;
    // }

    public String processOrder(String custEmail, List<OrderItem> items, String promoCode) {
        // validate
        if (custEmail == null || custEmail.equals("")) {
            return null;
        }
        if (items == null || items.size() == 0) {
            return null;
        }

        // calculate total
        double tot = 0;
        for (OrderItem x : items) {
            tot += x.p * x.q;
        }

        // apply promo code discount
        double d = 0;
        if (promoCode != null) {
            if (promoCode.equals("SAVE10")) {
                d = tot * 0.1;
            } else if (promoCode.equals("SAVE20")) {
                d = tot * 0.2;
            }
        }
        tot = tot - d;

        // free shipping check
        String shipping;
        if (tot > 100) {
            shipping = "FREE";
        } else {
            shipping = "4.99";
        }

        if (!shipping.equals("FREE")) {
            tot = tot + 4.99;
        }

        // digital item discount (separate pass — duplicates discount logic)
        double d2 = 0;
        for (OrderItem x : items) {
            if (x.t.equals("digital")) {
                d2 = tot * 0.05;
                break;
            }
        }
        tot = tot - d2;

        // format receipt
        String receipt = "";
        receipt = receipt + "ORDER RECEIPT\n";
        receipt = receipt + "Customer: " + custEmail + "\n";
        receipt = receipt + "Items:\n";
        for (OrderItem x : items) {
            receipt = receipt + "  - " + x.n + " x" + x.q + " @ " + x.p + "\n";
        }
        receipt = receipt + "Total: " + tot + "\n";
        receipt = receipt + "Shipping: " + shipping + "\n";

        // persist order
        lastOrderId = "ORD-" + System.currentTimeMillis();
        lastTotal = tot;
        System.out.println("Saving order " + lastOrderId + " to database...");

        // notify customer
        System.out.println("Sending confirmation email to " + custEmail);

        return receipt;
    }

    // Feature envy: this method belongs on OrderItem, not here
    public double getItemSubtotal(OrderItem item) {
        double subtotal = item.p * item.q;
        if (item.t.equals("digital")) {
            subtotal = subtotal * 0.95;
        }
        if (item.q > 10) {
            subtotal = subtotal * 0.9;
        }
        return subtotal;
    }

    public String getLastOrderId() {
        return lastOrderId;
    }

    public double getLastTotal() {
        return lastTotal;
    }
}
