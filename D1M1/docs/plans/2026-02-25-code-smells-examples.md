# Code Smells Training Examples — Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Create two Java packages — `examples` (intentionally smelly code) and `solutions` (clean code + explanation document) — for use in an AI integration training session.

**Architecture:** Two sibling packages under `eu.openvalue`. The `examples` package contains `OrderItem` and `OrderProcessor` with 10 deliberate code smells layered for mixed-level audiences. The `solutions` package contains the same two classes cleaned up, plus a `CODE_SMELLS.md` explaining every smell.

**Tech Stack:** Java 21, Maven. No new dependencies needed.

---

### Task 1: Create `eu.openvalue.examples.cleancode.code.OrderItem`

**Files:**
- Create: `src/main/java/eu/openvalue/examples/OrderItem.java`

**Step 1: Create the file with intentional smells**

Smells included:
- Public fields (no encapsulation)
- Single-letter / abbreviated field names (`n`, `p`, `q`, `t`)
- Primitive obsession: `String` for item type instead of an enum

```java
package eu.openvalue.examples;

public class OrderItem {

    public String n;  // name
    public double p;  // price
    public int q;     // quantity
    public String t;  // type: "physical" or "digital"

    public OrderItem(String n, double p, int q, String t) {
        this.n = n;
        this.p = p;
        this.q = q;
        this.t = t;
    }
}
```

**Step 2: Verify it compiles**

```bash
mvn clean compile
```
Expected: BUILD SUCCESS

---

### Task 2: Create `eu.openvalue.examples.cleancode.code.OrderProcessor`

**Files:**
- Create: `src/main/java/eu/openvalue/examples/OrderProcessor.java`

**Step 1: Create the file with intentional smells**

Smells included:
- Returning `null` instead of `Optional`
- Magic numbers (`0.1`, `0.2`, `100`, `4.99`, `0.05`)
- Long method (`processOrder` does validation, calculation, formatting, persistence, and notification)
- God class (all responsibilities in one class)
- Duplicate code (discount applied twice via `d` and `d2`)
- Primitive obsession (`String` for order status / shipping)
- Inappropriate intimacy (direct access to `item.p`, `item.q`, `item.t`, `item.n`)
- Feature envy (`getItemSubtotal` is wholly about `OrderItem` data)
- Dead / commented-out code
- Shared mutable state (`lastOrderId`, `lastTotal`) used as implicit output channel

```java
package eu.openvalue.examples;

import eu.openvalue.examples.cleancode.code.OrderItem;

import java.util.List;

public class OrderProcessor {

    private String lastOrderId;
    private double lastTotal;

    // Old calculation method — kept just in case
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
```

**Step 2: Verify it compiles**

```bash
mvn clean compile
```
Expected: BUILD SUCCESS

---

### Task 3: Create `eu.openvalue.examples.cleancode.solutions.OrderItem`

**Files:**
- Create: `src/main/java/eu/openvalue/solutions/OrderItem.java`

**Step 1: Create the clean version**

Fixes applied:
- Private final fields with descriptive names
- Inner `Type` enum instead of raw `String`
- `calculateSubtotal()` method on the item itself (eliminates feature envy in processor)
- Named constants for magic numbers

```java
package eu.openvalue.solutions;

public class OrderItem {

    public enum Type { PHYSICAL, DIGITAL }

    private static final double DIGITAL_DISCOUNT_RATE = 0.95;
    private static final double BULK_DISCOUNT_RATE    = 0.90;
    private static final int    BULK_QUANTITY_THRESHOLD = 10;

    private final String name;
    private final double price;
    private final int    quantity;
    private final Type   type;

    public OrderItem(String name, double price, int quantity, Type type) {
        this.name     = name;
        this.price    = price;
        this.quantity = quantity;
        this.type     = type;
    }

    public double calculateSubtotal() {
        double subtotal = price * quantity;
        if (type == Type.DIGITAL) {
            subtotal *= DIGITAL_DISCOUNT_RATE;
        }
        if (quantity > BULK_QUANTITY_THRESHOLD) {
            subtotal *= BULK_DISCOUNT_RATE;
        }
        return subtotal;
    }

    public String getName()    { return name; }
    public double getPrice()   { return price; }
    public int    getQuantity(){ return quantity; }
    public Type   getType()    { return type; }
}
```

**Step 2: Verify it compiles**

```bash
mvn clean compile
```
Expected: BUILD SUCCESS

---

### Task 4: Create `eu.openvalue.examples.cleancode.solutions.OrderProcessor`

**Files:**
- Create: `src/main/java/eu/openvalue/solutions/OrderProcessor.java`

**Step 1: Create the clean version**

Fixes applied:
- `Optional<String>` return instead of `null`
- Named constants for all magic numbers
- Long method broken into `isValidOrder`, `calculateSubtotal`, `applyPromoCode`, `applyShipping`, `formatReceipt`, `saveOrder`, `sendConfirmationEmail`
- SRP: each private method has one job
- No duplicate discount logic
- No shared mutable state
- No direct field access on `OrderItem` — delegates to `item.calculateSubtotal()` and getters
- String formatting for currency output

```java
package eu.openvalue.solutions;

import eu.openvalue.examples.cleancode.solutions.OrderItem;

import java.util.List;
import java.util.Optional;

public class OrderProcessor {

    private static final double FREE_SHIPPING_THRESHOLD = 100.0;
    private static final double SHIPPING_COST = 4.99;
    private static final double PROMO_SAVE10_RATE = 0.10;
    private static final double PROMO_SAVE20_RATE = 0.20;

    public Optional<String> processOrder(String customerEmail, List<OrderItem> items, String promoCode) {
        if (!isValidOrder(customerEmail, items)) {
            return Optional.empty();
        }

        double subtotal = calculateSubtotal(items);
        double afterPromo = applyPromoCode(subtotal, promoCode);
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

    private double applyPromoCode(double total, String promoCode) {
        if (promoCode == null) return total;
        return switch (promoCode) {
            case "SAVE10" -> total * (1 - PROMO_SAVE10_RATE);
            case "SAVE20" -> total * (1 - PROMO_SAVE20_RATE);
            default -> total;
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
```

**Step 2: Verify it compiles**

```bash
mvn clean compile
```
Expected: BUILD SUCCESS

---

### Task 5: Create `CODE_SMELLS.md` in solutions package resource directory

**Files:**
- Create: `src/main/java/eu/openvalue/solutions/CODE_SMELLS.md`

**Step 1: Create the explanation document**

Document each of the 10 smells with: what it is, why it's a problem, and the exact fix applied. See full content in the plan below.

```markdown
# Code Smells & Clean Code Violations

This document explains every code smell present in the `eu.openvalue.examples` package, why each one is problematic, and how it was fixed in `eu.openvalue.solutions`.

---

## 1. Magic Numbers

**What it is:** Numeric (or string) literals embedded directly in logic with no explanation of what they mean.

**In the example:**
```java
d = tot * 0.1;       // What does 0.1 represent?
if (tot > 100) { ... }  // Why 100?
tot = tot + 4.99;    // Where does 4.99 come from?
```

**Why it's a problem:** Readers must guess the intent. Change the value in one place and forget another and the code is silently inconsistent.

**Fix:** Extract to named constants.
```java
private static final double PROMO_SAVE10_RATE       = 0.10;
private static final double FREE_SHIPPING_THRESHOLD = 100.0;
private static final double SHIPPING_COST           = 4.99;
```

---

## 2. Returning `null`

**What it is:** A method returns `null` to signal "no result" or failure.

**In the example:**
```java
public String processOrder(...) {
    if (custEmail == null) return null;
    ...
}
```

**Why it's a problem:** The caller has no way to know from the signature that `null` is possible. Forgotten null checks cause `NullPointerException` at runtime. Tony Hoare called it his "billion-dollar mistake".

**Fix:** Return `Optional<String>` so the absence of a value is explicit in the type system.
```java
public Optional<String> processOrder(...) {
    if (!isValidOrder(...)) return Optional.empty();
    ...
}
```

---

## 3. Long Method (Does Too Much)

**What it is:** A single method that handles multiple distinct concerns — validation, calculation, formatting, persistence, and notification.

**In the example:** `processOrder` is ~50 lines and performs all five of those steps inline.

**Why it's a problem:** Hard to read, test, and change in isolation. Every edit risks breaking unrelated logic within the same method.

**Fix:** Extract each concern into a focused private method with a name that describes its purpose.
```java
boolean isValidOrder(...)
double calculateSubtotal(...)
double applyPromoCode(...)
double applyShipping(...)
String formatReceipt(...)
void saveOrder(...)
void sendConfirmationEmail(...)
```

---

## 4. God Class

**What it is:** A class that takes on far more responsibility than it should, centralising logic that belongs elsewhere.

**In the example:** `OrderProcessor` validates input, calculates totals, applies discounts, formats output, persists orders, and sends emails.

**Why it's a problem:** Violates the Single Responsibility Principle (SRP). Any change to email logic, persistence, or formatting forces changes to — and re-testing of — the entire class.

**Fix:** Each private method now has a single job. In a production codebase, persistence and notification would be injected as separate collaborators (e.g. `OrderRepository`, `NotificationService`).

---

## 5. Duplicate Code

**What it is:** The same logic implemented more than once, creating two places to update when behaviour changes.

**In the example:** Discount logic appears twice — once via `d` (promo code) and again via `d2` (digital item discount) — using separate loops and separate variables in the same method.

**Why it's a problem:** A business rule change requires finding and updating every copy. One missed copy introduces a subtle bug.

**Fix:** Move item-level discount logic into `OrderItem.calculateSubtotal()`. A single `calculateSubtotal(items)` call in the processor eliminates the duplication.

---

## 6. Primitive Obsession

**What it is:** Using primitive types (or raw `String`) to represent concepts that deserve their own type.

**In the example:**
```java
public String t;  // "physical" or "digital" — what other values are valid?
String shipping;  // "FREE" or "4.99" — mixing a flag with a numeric value
```

**Why it's a problem:** Nothing prevents invalid values like `"DIGITAL"` or `""`. Comparisons are fragile string matches. The compiler cannot help you catch mistakes.

**Fix:** Use an enum.
```java
public enum Type { PHYSICAL, DIGITAL }
```
Now `item.type == Type.DIGITAL` is type-safe and the compiler enforces valid values.

---

## 7. Poor / Meaningless Names

**What it is:** Variable, field, or parameter names that obscure intent.

**In the example:**
```java
public String n;   // name?
public double p;   // price? percentage?
public int q;      // quantity? quality?
public String t;   // type? tag? time?
double tot;        // total — abbreviated
double d, d2;      // discount — opaque
OrderItem x;       // loop variable with no meaning
```

**Why it's a problem:** Every reader must reverse-engineer meaning from context. This accumulates cognitive load and makes bugs easier to introduce.

**Fix:** Use full, descriptive names: `name`, `price`, `quantity`, `type`, `subtotal`, `discountAmount`, `item`.

---

## 8. Inappropriate Intimacy

**What it is:** A class directly accesses the internal fields of another class, creating tight coupling.

**In the example:**
```java
tot += x.p * x.q;          // OrderProcessor reaches into OrderItem's fields
if (x.t.equals("digital"))  // same
receipt += x.n + " x" + x.q + " @ " + x.p;  // same
```

**Why it's a problem:** If `OrderItem`'s internal structure changes (e.g. rename `p` to `unitPrice`), every access site in `OrderProcessor` breaks. Encapsulation is the mechanism that lets classes evolve independently.

**Fix:** Make `OrderItem` fields private and expose behaviour, not data.
```java
item.calculateSubtotal()   // behaviour
item.getName()             // accessor only when needed for display
```

---

## 9. Feature Envy

**What it is:** A method that is more interested in the data of another class than its own.

**In the example:**
```java
public double getItemSubtotal(OrderItem item) {
    double subtotal = item.p * item.q;           // OrderItem's data
    if (item.t.equals("digital")) { ... }        // OrderItem's data
    if (item.q > 10) { ... }                     // OrderItem's data
    return subtotal;
}
```
This method lives in `OrderProcessor` but touches nothing from `OrderProcessor` — only `OrderItem`.

**Why it's a problem:** The logic that governs an `OrderItem`'s value is scattered outside the class. It can't be reused from other contexts without going through `OrderProcessor`.

**Fix:** Move the method to `OrderItem` as `calculateSubtotal()`.

---

## 10. Dead Code

**What it is:** Code that is never executed — typically commented-out old implementations left "just in case".

**In the example:**
```java
// Old calculation method — kept just in case
// public double calc(List<OrderItem> items) {
//     double total = 0;
//     for (OrderItem i : items) {
//         total += i.p * i.q;
//     }
//     return total;
// }
```

**Why it's a problem:** Commented-out code clutters the file, confuses readers ("is this intentionally disabled or a bug?"), and is almost never restored — that's what version control is for.

**Fix:** Delete it. Git history preserves it if you ever need it back.
```

**Step 2: Verify the project still compiles cleanly**

```bash
mvn clean compile
```
Expected: BUILD SUCCESS

---
```
