# Code Review: solved vs solutions

## Differences between `solved` and `solutions`

### OrderItem — one difference

| | `solved` | `solutions` |
|---|---|---|
| Enum name | `ItemType` | `Type` |

**Personal preference.** Both are valid.
- `Type` is more concise; at the call site it reads `OrderItem.Type.DIGITAL`, which is unambiguous in context.
- `ItemType` is more self-descriptive in isolation, but slightly redundant at the call site: `OrderItem.ItemType.DIGITAL` has "Item" twice.

The solutions package leans toward DRY — the outer class name already provides the context.

---

### OrderProcessor — one difference

| | `solved` | `solutions` |
|---|---|---|
| Method name | `applyPromoDiscount` | `applyPromoCode` |

**Personal preference.** Both communicate intent clearly.
- `applyPromoCode` names the input (what you're applying).
- `applyPromoDiscount` names the effect (what happens as a result).

`applyPromoCode` is arguably more accurate — the method receives a code and decides whether/how to discount.

---

## Remaining improvements (apply to both versions)

These are genuine issues neither version addresses.

### 1. `double` for monetary arithmetic

Both solutions use `double` throughout. Floating-point arithmetic is imprecise for money —
`0.1 + 0.2 != 0.3` in IEEE 754. The correct type is `BigDecimal`. This is a real bug risk in
production code.

### 2. Unused parameter in `saveOrder`

```java
private void saveOrder(String customerEmail, double total) {
    String orderId = "ORD-" + System.currentTimeMillis();
    System.out.println("Saving order " + orderId + " to database...");
}
```

`customerEmail` is passed in but never used — the compiler will warn about this. As a stub it is
understandable, but it is still a code smell. Either use it or remove it from the signature.

### 3. No validation in `OrderItem` constructor

Both solutions accept negative prices, zero/negative quantities, and null names without complaint.
For an immutable value object, constructor guards make sense:

```java
if (price < 0)    throw new IllegalArgumentException("Price cannot be negative");
if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
```

### 4. `promoCode` is still a String (mild primitive obsession)

The promo code is a raw `String` all the way through. A `PromoCode` enum or value object would
make invalid codes impossible at compile time rather than silently falling through the `default`
switch case. This is a judgment call — promo codes often come from user input, so `String` is
pragmatic — but worth noting.

### 5. Misleading parameter name in `formatReceipt`

```java
private String formatReceipt(String customerEmail, List<OrderItem> items,
                              double subtotal, double finalTotal) {
    boolean freeShipping = subtotal > FREE_SHIPPING_THRESHOLD;
```

The parameter called `subtotal` is actually the **after-promo total** — the promo discount has
already been applied. The receipt labels it `"Subtotal:"`, but it is not a raw subtotal. This is a
subtle naming inconsistency that could confuse future readers.

---

## Verdict

The two solutions are essentially equivalent — both successfully fix all original code smells.
The only real differences are naming choices that come down to personal style. The remaining
improvement opportunities (`BigDecimal`, constructor validation, unused parameter) apply equally
to both and represent the next level of polish beyond the scope of this refactor.
