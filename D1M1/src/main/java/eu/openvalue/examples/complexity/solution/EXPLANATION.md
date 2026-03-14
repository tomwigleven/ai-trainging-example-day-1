# SubscriptionBillingService — Explained

## What is this example about?

This example shows that **clean code is not the same as simple code**.

Every method in this service has a good name, does one thing, and is easy to read on its own.
But the service as a whole is still hard to understand — because the *business problem* it solves
is genuinely complex. No amount of renaming or refactoring can make that complexity disappear.

This is called **inherent complexity** (also known as essential complexity): complexity that
comes from the problem itself, not from how the code is written.

---

## What does the service do?

Imagine you are paying €20/month for a software subscription (the BASIC plan). Halfway through
the month you decide to upgrade to the PROFESSIONAL plan at €100/month.

You shouldn't pay the full €100 for that month — you already paid for the first half on the
BASIC plan. The service calculates exactly what you owe:

- **Credit** you back for the unused days on your old plan
- **Charges** you for the remaining days on your new plan
- **Applies discounts** if you qualify (e.g. large team)
- **Adds tax** on the net amount
- **Applies any credits** you have built up from previous billing adjustments
- **Saves** all of this to the database and creates an invoice

This process is called **mid-cycle plan change billing** (or proration).

---

## Package structure

```
code/
├── domain/          Business concepts — the "language" of the problem
│   ├── SubscriptionPlan      What a plan is (tier, price, user limits)
│   ├── BillingCycle          The billing period (start date → end date)
│   ├── BillingAdjustment     The result of a plan change (credit, charge, tax, total)
│   ├── PlanChangeRequest     All inputs bundled together
│   ├── SubscriptionStatus    Enum: ACTIVE / SUSPENDED / CANCELLED
│   ├── InvoiceStatus         Enum: PENDING / PAID / VOID
│   └── PlanChangeException   Thrown when something is wrong (inactive customer, unpaid invoice, etc.)
│
├── entity/          Database tables — what gets stored
│   ├── CustomerEntity        A customer row (email, active flag, carry-forward credit)
│   ├── SubscriptionEntity    A subscription row (which plan, billing dates, user count)
│   └── InvoiceEntity         An invoice row (all the money details for one billing event)
│
├── repository/      Database access — how we read and write
│   ├── CustomerRepository
│   ├── SubscriptionRepository
│   └── InvoiceRepository
│
└── service/
    └── SubscriptionBillingService    The orchestrator — ties it all together
```

The **domain** classes describe the problem in business terms.
The **entity** classes describe how data is stored in the database.
The **repository** interfaces are how Spring reads and writes that data for us.
The **service** uses all of the above to handle a plan change end-to-end.

---

## The flow of `processPlanChange` — step by step

This is the only public method you call. It does seven things in order:

```
1. Load & validate customer        → Is this customer real and active?
2. Load & validate subscription    → Do they have an active subscription?
3. Validate no unpaid invoices     → Do they have outstanding bills?
4. Validate the change date        → Is the requested date inside their billing cycle?
5. Calculate the billing           → Work out credit, charge, discount, and tax
6. Apply carry-forward credit      → Reduce the total if they have saved-up credits
7. Persist everything              → Save to customer, invoice, and subscription tables
```

Steps 1–4 are **guards** — if any of them fail, a `PlanChangeException` is thrown and nothing
is changed. Steps 5–7 only run when all guards pass.

---

## The calculation in detail

This is where the inherent complexity lives. Each rule is simple. The combination is not.

### Step 1 — Credit for the old plan

You are refunded for the days you already paid for but won't use.

```
daily rate  = (monthlyPrice + userSurcharge) / totalDaysInCycle
credit      = dailyRate × remainingDays
```

**User surcharge** is added when you have more users than the plan includes.
For example: PROFESSIONAL includes 20 users. If you have 25, you pay for 5 extra users
at the plan's per-user rate.

### Step 2 — Charge for the new plan

The same formula, but using the new plan's prices.

```
charge = newPlan.dailyRate × remainingDays
```

> Notice that `calculateProrationCredit` and `calculateProrationCharge` look almost identical.
> The difference is which plan you pass in. This is easy to miss.

### Step 3 — Volume discount (upgrades only)

If **all three** of these are true, a 10% discount is applied to the charge:

1. The new plan is a **higher tier** than the current plan (it's an upgrade)
2. The new plan **supports** volume discounts (only PROFESSIONAL and ENTERPRISE do)
3. The customer has **50 or more users**

> The discount is applied to the charge **before** subtracting the credit. This matters —
> changing the order gives a different (wrong) result.

### Step 4 — Tax

Tax (21%) is only charged on the **net amount** (charge minus credit), and only if that
number is positive.

- If charge > credit → you owe money → tax is applied
- If credit > charge → you are owed money → no tax

### Step 5 — Carry-forward credit

A carry-forward credit is money the customer has saved up from previous billing adjustments
(e.g. from a previous downgrade where they were owed more than they were charged).

This existing credit is applied to reduce `totalDue`. If the credit is larger than the total,
the leftover stays as a new carry-forward for next time.

The adjustment from step 4 may *also* produce a carry-forward (if credit exceeded charge).
Both carry-forwards are **merged** into a single value at the end.

### Step 6 — Save to the database

Three entities are updated, **in this order**:

1. `CustomerEntity` — carry-forward credit is updated
2. `InvoiceEntity` — a new invoice record is created with the full breakdown
3. `SubscriptionEntity` — the plan details are updated to the new plan

The order matters. If saving the subscription fails, the invoice already exists on record,
which is correct — you want the paper trail even if the plan update needs to be retried.

---

## A concrete example

**Setup:**
- Billing cycle: 1 March – 31 March (30 days)
- Current plan: BASIC — €20/month, 5 included users
- New plan: PROFESSIONAL — €100/month, 20 included users, volume discount eligible
- Users: 60
- Change date: 16 March (15 days remaining)
- Existing carry-forward credit: €5.00

**Credit (BASIC, 60 users):**
```
userSurcharge  = (60 - 5) × €8.00 = €440.00
dailyRate      = (€20 + €440) / 30 = €15.33
credit         = €15.33 × 15 = €230.00
```

**Charge (PROFESSIONAL, 60 users):**
```
userSurcharge  = (60 - 20) × €5.00 = €200.00
dailyRate      = (€100 + €200) / 30 = €10.00
baseCharge     = €10.00 × 15 = €150.00
```

**Volume discount** — upgrade ✓, PROFESSIONAL eligible ✓, 60 users ≥ 50 ✓:
```
discountedCharge = €150.00 × 0.90 = €135.00
```

**Net before tax:**
```
net = €135.00 - €230.00 = -€95.00  (negative — credit exceeds charge)
```

**Tax:** net is negative → €0.00 tax

**Resolve:** net after tax is negative → totalDue = €0.00, carry-forward from this adjustment = €95.00

**Apply existing carry-forward:** totalDue is already 0, so carry-forwards are merged:
```
finalCarryForward = €5.00 (existing) + €95.00 (from this adjustment) = €100.00
```

**Final result:**
```
Credit amount    : €230.00
Charge amount    : €135.00
Tax              : €0.00
Total due        : €0.00
Carry-forward    : €100.00  ← applied to the customer's next invoice
```

---

## Why is this still hard to read, even with clean code?

- Every method is short and well-named — but you need to read **all** of them to understand
  the full picture. There is no shortcut.
- `calculateProrationCredit` and `calculateProrationCharge` look the same — the intent only
  becomes clear from the caller.
- The volume discount, carry-forward merge, and persist ordering all have rules that are
  correct but **not obvious without the business context** explained above.
- The two carry-forward values (from the plan change and from the customer account) are
  independent until they are merged at the end — a reader can easily confuse them.

This is the lesson: **clean code lowers the cost of understanding. It does not eliminate it.**
