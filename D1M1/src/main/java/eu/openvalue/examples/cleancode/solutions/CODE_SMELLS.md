# Code Smells & Clean Code Violations

This document explains every code smell present in the `eu.openvalue.examples` package, why each one is problematic, and how it was fixed in `eu.openvalue.solutions`.

---

## 1. Magic Numbers

**What it is:** Numeric (or string) literals embedded directly in logic with no explanation of what they mean.

**In the example:**
```java
d = tot * 0.1;          // What does 0.1 represent?
if (tot > 100) { ... }  // Why 100?
tot = tot + 4.99;       // Where does 4.99 come from?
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

**In the example:** `processOrder` is ~70 lines and performs all five of those steps inline.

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
tot += x.p * x.q;                            // OrderProcessor reaches into OrderItem's fields
if (x.t.equals("digital")) { ... }           // same
receipt += x.n + " x" + x.q + " @ " + x.p;  // same
```

**Why it's a problem:** If `OrderItem`'s internal structure changes (e.g. rename `p` to `unitPrice`), every access site in `OrderProcessor` breaks. Encapsulation is the mechanism that lets classes evolve independently.

**Fix:** Make `OrderItem` fields private and expose behaviour, not data.
```java
item.calculateSubtotal()  // behaviour
item.getName()            // accessor only when needed for display
```

---

## 9. Feature Envy

**What it is:** A method that is more interested in the data of another class than its own.

**In the example:**
```java
public double getItemSubtotal(OrderItem item) {
    double subtotal = item.p * item.q;          // OrderItem's data
    if (item.t.equals("digital")) { ... }       // OrderItem's data
    if (item.q > 10) { ... }                    // OrderItem's data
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
