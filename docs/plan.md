# Team Plan: Shahn Store Order Domain (7 people, everyone participates)

> **How to use this file:** Each person (A to G: Ziad, Mohraeel, Shahd, Haidy, Roqaya, Karim, Sherif) does **only their own section**, in their own files, and can run Claude Code on it. Do not skip any part of your section. Everyone first agrees on the **Shared Contract** below, so all seven can work at the same time. When everyone is done, the **Integration** section is run by the whole team.
>
> **Note:** The brief says teams of four to five. Check with your coach that seven is allowed.

## Global rules (everyone follows these)

- Project folder: `shahn-store`. Java 21 or newer. One class per file, all in the same folder (default package).
- Use the exact class, method and file names in the Shared Contract.
- Every field is `private`. **No setters.** No public arrays.
- Money is `long` in piastres (45_000 = EGP 450.00). Never `double` or `float` for money. Phone numbers are `String`.
- Compare statuses with `==`.
- No `instanceof`, no casts and no `new LoyaltyDiscount()` in `Checkout`.
- Use only the test data in this file. No real client, customer or personal data.
- Check your own work with a throwaway test or stub in a **scratch folder**, not inside `shahn-store`, so it does not end up in the ZIP.

## Business rules (reference)

| Rule | What it says |
|------|--------------|
| BR-01 | A product has a SKU (not blank), a name and a unit price above 0 piastres. It never changes after it is created. |
| BR-02 | A customer has an ID, a name, a valid phone number (11 digits, starts with 010, 011, 012 or 015) and a loyalty flag. |
| BR-03 | An order line holds one product and a quantity from 1 to 10. Line total = unit price × quantity. |
| BR-04 | An order has an order number, one customer, at most 5 lines and a status. A new order starts as NEW. Subtotal = the sum of its line totals. |
| BR-05 | Lines can be added only while the order is NEW. The status moves NEW → PAID → SHIPPED. An order can be cancelled only while it is NEW or PAID. |
| BR-06 | Loyalty discount: 10% of the subtotal for loyalty members, at most 10_000 piastres; 0 for everyone else. |
| BR-07 | Bulk discount: 5% of the subtotal when the order has 5 units or more in total; otherwise 0. |
| BR-08 | VAT = 14% of (subtotal − discount), rounded down to whole piastres. Total = subtotal − discount + VAT. |

## Test data (reference)

| Order | Customer | Lines | Policy | Then |
|-------|----------|-------|--------|------|
| O-1001 | Aya, 01012345678, loyalty member | 1 × EAR-BT Bluetooth Earbuds (120_000) · 2 × CBL-1M USB-C Cable (15_000) | Loyalty | pay |
| O-1002 | Omar, 01198765432, not a member | 3 × CHG-20W USB-C Charger (45_000) · 2 × CBL-1M USB-C Cable (15_000) | Bulk | pay, ship |
| O-1003 | Omar | 1 × PWR-10K Power Bank (80_000) | Loyalty | cancel |
| O-1004 | Aya | 2 × PWR-10K Power Bank (80_000) · 1 × CHG-20W USB-C Charger (45_000) | Bulk | pay |

---

## Shared Contract (agree on this together first, about 30 minutes)

Nobody changes a signature below without telling the whole team.

```java
// OrderStatus.java (given)
public enum OrderStatus { NEW, PAID, SHIPPED, CANCELLED }

// Product.java
Product(String sku, String name, long unitPrice)   // main constructor, validates
Product(String sku, long unitPrice)                // second constructor, uses this(sku, sku, unitPrice)
String getSku();  String getName();  long getUnitPrice();

// Customer.java
Customer(String id, String name, String phone, boolean loyaltyMember)
String getId();  String getName();  String getPhone();  boolean isLoyaltyMember();

// OrderLine.java
OrderLine(Product product, int quantity)
Product getProduct();  int getQuantity();  long lineTotal();

// Order.java
Order(String orderNumber, Customer customer)       // status starts NEW
void addLine(Product p, int quantity);
void pay();  void ship();  void cancel();
long subtotal();  int totalUnits();
String getOrderNumber();  Customer getCustomer();  OrderStatus getStatus();

// PricingPolicy.java
interface PricingPolicy { long discountFor(Order order); }

// LoyaltyDiscount.java / BulkDiscount.java
class LoyaltyDiscount implements PricingPolicy
class BulkDiscount implements PricingPolicy

// Checkout.java
Checkout(PricingPolicy policy)
long discount(Order order);  long vat(Order order);  long total(Order order);
PricingPolicy getPolicy();
```

**Exception rules everyone follows:**
- Bad input in a constructor → `IllegalArgumentException` with a clear message.
- A wrong status move → `IllegalStateException("cannot <action> order <number> in status <status>")`, for example `cannot ship order O-1003 in status NEW`.

**If your class needs a class that is not written yet:** write a small temporary stub in your scratch folder that follows the contract, test against it, then replace it with the real one in Integration.

---

## Person A, Ziad: Product and Customer (Step 1, BR-01, BR-02)

**Files:** `Product.java`, `Customer.java`

- [ ] `Product`: private final fields SKU, name, unit price (`long`).
- [ ] Main constructor throws `IllegalArgumentException` (clear message) for a blank or null SKU and for a price of 0 or less.
- [ ] Second constructor `Product(String sku, long unitPrice)` chains to the first with `this(...)`.
- [ ] Getters only. No setters.
- [ ] `Customer`: private final fields ID, name, phone (`String`), loyalty flag.
- [ ] Constructor throws `IllegalArgumentException` for a bad phone: exactly 11 digits, starting with 010, 011, 012 or 015.
- [ ] Getters only.

**Verify:**
- [ ] `new Product("CBL-1M", "USB-C Cable", 0)` throws.
- [ ] A blank SKU throws.
- [ ] A valid product prints its SKU and price through getters only.
- [ ] Phones `01012345678` and `01198765432` are accepted; a 10-digit number, a number with a letter and a number starting 013 are rejected.

---

## Person B, Mohraeel: OrderLine and Order core (Step 2, BR-03, BR-04)

**Files:** `OrderLine.java`, `Order.java` (Mohraeel creates `Order.java` first and shares it with Shahd right away)

- [ ] `OrderLine`: private final fields product and quantity.
- [ ] Constructor throws `IllegalArgumentException` if the product is null or the quantity is not 1 to 10.
- [ ] `lineTotal()` returns `long`: unit price × quantity. Getters only.
- [ ] `Order`: private fields order number, customer, a **private `OrderLine[]` of size 5**, a line counter, and a status starting as `OrderStatus.NEW`.
- [ ] `addLine(Product p, int quantity)`: check the line counter first and throw a clear exception for a 6th line (never an `ArrayIndexOutOfBoundsException`). The "only while NEW" check is added by Shahd (Person C) using the shared exception format.
- [ ] `subtotal()` returns the sum of line totals (`long`). `totalUnits()` returns the sum of quantities (`int`).
- [ ] Getters: `getOrderNumber()`, `getCustomer()`, `getStatus()`. **No `setStatus`. No public array and no getter that exposes it.**

**Verify:**
- [ ] Quantity 0 and quantity 11 on a line throw.
- [ ] A 6th line throws a clear exception.
- [ ] O-1001's lines give subtotal 150_000; O-1002's lines give subtotal 165_000 and 5 total units.

---

## Person C, Shahd: Order status flow (Step 2, BR-05)

**File:** `Order.java` (add to Mohraeel's file; also confirm `OrderStatus.java` exists from the starter)

- [ ] `pay()`: NEW → PAID only.
- [ ] `ship()`: PAID → SHIPPED only.
- [ ] `cancel()`: allowed only from NEW or PAID.
- [ ] `addLine(...)`: allowed only while NEW (add this check at the top of Mohraeel's method).
- [ ] Every wrong move throws `IllegalStateException` with exactly `"cannot <action> order <number> in status <status>"`. Use the same format for add line (action text such as `add line to`), pay, ship and cancel.
- [ ] Compare statuses with `==`. No setter for status.

**Verify:**
- [ ] `ship()` on a NEW order O-1003 throws `cannot ship order O-1003 in status NEW`.
- [ ] `pay()` twice throws. `cancel()` after SHIPPED throws. `addLine` after `pay()` throws.
- [ ] NEW → PAID → SHIPPED works. NEW → CANCELLED and PAID → CANCELLED work.
- [ ] Search the code: no `setStatus`.

---

## Person D, Haidy: PricingPolicy and LoyaltyDiscount (Step 3, BR-06)

**Files:** `PricingPolicy.java`, `LoyaltyDiscount.java`

- [ ] `interface PricingPolicy { long discountFor(Order order); }`
- [ ] `LoyaltyDiscount implements PricingPolicy`: 10% of the subtotal for loyalty members, capped at 10_000 piastres (`Math.min`); 0 for non-members.
- [ ] `static final` constants for the 10% and the 10_000 cap. `long` arithmetic only.

**Verify:**
- [ ] Order O-1001 (Aya, loyalty member, subtotal 150_000) gives a discount of **10_000** (the cap, not 15_000).
- [ ] A non-member such as Omar gets 0.
- [ ] A small loyalty order under the cap gives exactly 10% (for example O-1003 if Omar were a member: 8_000).

---

## Person E, Roqaya: BulkDiscount (Step 3, BR-07) and stretch

**File:** `BulkDiscount.java`

- [ ] `BulkDiscount implements PricingPolicy`: 5% of the subtotal when `totalUnits()` is 5 or more; otherwise 0.
- [ ] `static final` constants for the 5% and the 5 units. `long` arithmetic only.

**Verify:**
- [ ] Order O-1004 (3 units) gives a discount of **0**.
- [ ] Order O-1002 (5 units, subtotal 165_000) gives **8_250**.

**Stretch (optional, only after everything else is merged and passing):**
- [ ] `RamadanDiscount implements PricingPolicy`: 5_000 piastres (EGP 50) off orders above 100_000 piastres (EGP 1,000). `Checkout` and the loop stay unchanged.
- [ ] Make `Order` refuse a second line with the same SKU and increase the quantity of the existing line instead (agree this change with Mohraeel and Shahd).

---

## Person F, Karim: Checkout (Step 4, BR-08) and README (Step 6)

**Files:** `Checkout.java`, `README.md`

- [ ] `Checkout` constructor receives a `PricingPolicy` (constructor injection), stored in a private final field.
- [ ] `discount(Order)` delegates to the policy.
- [ ] `vat(Order)` = `(subtotal − discount) * 14 / 100` with `long` arithmetic, so it rounds down.
- [ ] `total(Order)` = `subtotal − discount + vat`.
- [ ] `getPolicy()` returns the policy so `Main` can print `getClass().getSimpleName()`.
- [ ] **Never** `new LoyaltyDiscount()`, `instanceof` or a cast in `Checkout`.
- [ ] `README.md`: one line for each of BR-01 to BR-08, each naming the class and method that enforces it. Use the real names from the code, for example: BR-01 `Product` constructor · BR-02 `Customer` constructor · BR-03 `OrderLine` constructor and `lineTotal()` · BR-04 `Order` (`addLine()`, `subtotal()`) · BR-05 `Order.addLine()`, `pay()`, `ship()`, `cancel()` · BR-06 `LoyaltyDiscount.discountFor()` · BR-07 `BulkDiscount.discountFor()` · BR-08 `Checkout.vat()` and `Checkout.total()`.

**Verify:**
- [ ] Order O-1002 with the bulk policy: discount **8_250**, VAT **21_945**, total **178_695** piastres.
- [ ] Search `Checkout.java`: no `instanceof`, no cast, no `new LoyaltyDiscount` or `new BulkDiscount`.
- [ ] README has exactly eight rule lines, and every class and method named in it exists.

---

## Person G, Sherif: Main (Step 5) and rule checks (Step 6)

**File:** `Main.java`

- [ ] Build the four orders O-1001 to O-1004 with their customers (Aya, Omar) and products from the test data.
- [ ] Apply the actions: O-1001 pay · O-1002 pay then ship · O-1003 cancel · O-1004 pay.
- [ ] Keep orders in an `Order[]` and checkouts in a `Checkout[]` with the **same index**. Policies: O-1001 Loyalty, O-1002 Bulk, O-1003 Loyalty, O-1004 Bulk.
- [ ] In **one `for` loop**, print one line per order, then print a summary line after the loop.
- [ ] Show the policy name with `getClass().getSimpleName()` on the policy.
- [ ] Helper `egp(long)` formatting piastres as `"EGP %d.%02d"`.
- [ ] Revenue and discounts count **only PAID and SHIPPED** orders.
- [ ] After the loop, try these three forbidden actions, catch each exception, and print `"Rejected: " + e.getMessage()`:
  - [ ] add a line to O-1001 (PAID)
  - [ ] cancel O-1002 (SHIPPED)
  - [ ] add a line with quantity 12 to a new order

**Required output (first five lines must match exactly):**

```
O-1001 | PAID | LoyaltyDiscount | subtotal EGP 1500.00 | discount EGP 100.00 | VAT EGP 196.00 | total EGP 1596.00
O-1002 | SHIPPED | BulkDiscount | subtotal EGP 1650.00 | discount EGP 82.50 | VAT EGP 219.45 | total EGP 1786.95
O-1003 | CANCELLED | LoyaltyDiscount | subtotal EGP 800.00 | discount EGP 0.00 | VAT EGP 112.00 | total EGP 912.00
O-1004 | PAID | BulkDiscount | subtotal EGP 2050.00 | discount EGP 0.00 | VAT EGP 287.00 | total EGP 2337.00
Paid or shipped: 3 | Cancelled: 1 | Revenue: EGP 5719.95 | Discounts: EGP 182.50
```

Followed by three `Rejected: …` lines.

**Verify:** Until the other classes arrive, test with stubs. After Integration, run it for real and diff the output.

---

## Integration (whole team, after Ziad, Mohraeel, Shahd, Haidy, Roqaya, Karim and Sherif are done)

1. [ ] Put all real files into one `shahn-store` folder and remove any stubs.
2. [ ] Compile: `cd shahn-store && javac *.java` with no errors.
3. [ ] Run: `java Main`. Compare the first five lines with the required output above, line for line. Fix any difference (common causes: VAT rounded wrong, discount cap missing, cancelled order counted in revenue).
4. [ ] Confirm exactly three `Rejected: …` lines follow.
5. [ ] Run the **Before you submit** checklist:
   - [ ] Every field is private, there are no setters, and invalid products, customers and lines are rejected in constructors or actions.
   - [ ] Order moves only NEW → PAID → SHIPPED and cancels only from NEW or PAID.
   - [ ] Two `PricingPolicy` implementations; `Checkout` receives its policy and never uses `instanceof` or casts.
   - [ ] The loop output matches the expected block exactly, with money only in `long` piastres.
   - [ ] Three rule violations are rejected, and the README maps each rule to its class and method.
6. [ ] Delete all `.class` files. The folder must contain exactly: `OrderStatus.java`, `Product.java`, `Customer.java`, `OrderLine.java`, `Order.java`, `PricingPolicy.java`, `LoyaltyDiscount.java`, `BulkDiscount.java`, `Checkout.java`, `Main.java`, `README.md`.
7. [ ] Zip as `Sprint1_Project_<TeamName>.zip` (replace `<TeamName>` with your real team name). One member uploads it.
8. [ ] **Demo preparation:** every member reads all the classes once, because any member may be asked to explain any class. Each member also prepares to explain their own section out loud.

## Timeline (2 days)

- **Day 1 morning:** Agree on the Shared Contract (30 minutes). Everyone starts their own section.
- **Day 1 evening:** All seven sections written and individually verified.
- **Day 2 morning:** Integration steps 1 to 6. Fix differences together.
- **Day 2 afternoon:** Zip, demo rehearsal, submit before the deadline.
