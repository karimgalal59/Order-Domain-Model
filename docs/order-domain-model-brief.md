SPRINT PROJECT · SPRINT 1 · TEAM

# Order Domain Model

| | |
|---|---|
| **Track** | Software Engineering |
| **Sprint · week** | Sprint 1 · team project (Weeks 1–2) |
| **Module** | Module 1: Java Fundamentals and Module 2: Java OOP |
| **Builds on** | Expert Session 3: classes, encapsulation, inheritance · Expert Session 4: polymorphism, abstract classes and interfaces, composition and SOLID |
| **Estimated time** | About 2.5 hours per learner, in teams of four to five |
| **Deadline** | Monday 30 November 2026, 4:00 PM (Cairo), before the demo in Coach Workshop 1 of Week 3. Late work loses 5% a day. |
| **Submit** | One ZIP per team on the LMS, then a demo in Coach Workshop 1 of Week 3 |
| **Expert · coach** | Mohamed Fayez (expert) · Hossam Eldin Mohamed (coach) |

## 1. Objective

Show, as a team, that you can turn business rules into objects that protect themselves: classes with private fields and validation, an order that only moves through allowed statuses, two pricing policies behind one interface, and a checkout that processes a mixed set of orders in one loop without asking which policy it holds.

## 2. Before you start

**You need:**

- Session 3: classes and objects, constructors and `this(...)`, encapsulation, `static final` constants, inheritance, overloading and overriding
- Session 4: polymorphism, abstract classes and interfaces, composition and SOLID (constructor injection)
- Week 1: methods, arrays, `long` money in piastres and String phone numbers

| Tool | Version | Where to get it | Cost |
|------|---------|-----------------|------|
| JDK | 21 or newer | adoptium.net (Temurin) | Free |
| IntelliJ IDEA Community | Latest | jetbrains.com/idea | Free |
| or a terminal | any | javac and java from the JDK | Free |

## 3. Practice: Shahn Store order domain

Shahn Store keeps money as a `long` in piastres (45_000 means EGP 450.00) and phone numbers as Strings. Build the domain with these business rules. Put one class in each file, keep every field `private`, and add no setters.

**Business rules**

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

**Test data for Main**

| Order | Customer | Lines | Policy | Then |
|-------|----------|-------|--------|------|
| O-1001 | Aya, 01012345678, loyalty member | 1 × EAR-BT Bluetooth Earbuds (120_000) · 2 × CBL-1M USB-C Cable (15_000) | Loyalty | pay |
| O-1002 | Omar, 01198765432, not a member | 3 × CHG-20W USB-C Charger (45_000) · 2 × CBL-1M USB-C Cable (15_000) | Bulk | pay, ship |
| O-1003 | Omar | 1 × PWR-10K Power Bank (80_000) | Loyalty | cancel |
| O-1004 | Aya | 2 × PWR-10K Power Bank (80_000) · 1 × CHG-20W USB-C Charger (45_000) | Bulk | pay |

**Starter: create a project called shahn-store with these files (OrderStatus is given)**

```java
// OrderStatus.java: an enum is a fixed list of named constants
public enum OrderStatus { NEW, PAID, SHIPPED, CANCELLED }

// You write: Product.java, Customer.java, OrderLine.java, Order.java,
//            PricingPolicy.java, LoyaltyDiscount.java, BulkDiscount.java,
//            Checkout.java, Main.java and README.md
// Compare a status with ==, for example: if (status == OrderStatus.NEW) { ... }
```

### Step 1: Products and customers that are always valid

Write `Product` (BR-01) and `Customer` (BR-02) with `private final` fields, getters and validation in the constructor: throw `IllegalArgumentException` with a clear message for a blank SKU, a price of 0 or less, or a bad phone number. Give `Product` a second constructor that chains to the first with `this(...)`.

> **EXPECTED RESULT**
>
> `new Product("CBL-1M", "USB-C Cable", 0)` throws an exception; a valid product prints its SKU and price through getters only.

### Step 2: Order lines and an order that protects its status

Write `OrderLine` (BR-03) with `lineTotal()`. Write `Order` (BR-04, BR-05) with a private `OrderLine[]` of size 5, a line counter and a status that starts as NEW. Add the business actions `addLine(Product p, int quantity)`, `pay()`, `ship()` and `cancel()`, plus `subtotal()` and `totalUnits()`. A wrong move throws `IllegalStateException("cannot <action> order <number> in status <status>")`.

> **EXPECTED RESULT**
>
> Calling `ship()` on a NEW order throws "cannot ship order O-1003 in status NEW". There is no `setStatus` and no public array.

### Step 3: Two pricing policies behind one interface

Write `interface PricingPolicy { long discountFor(Order order); }` and two classes that implement it: `LoyaltyDiscount` (BR-06) and `BulkDiscount` (BR-07). Use `static final` constants for the 10%, the 10_000 cap, the 5% and the 5 units.

> **EXPECTED RESULT**
>
> LoyaltyDiscount gives order O-1001 a discount of 10_000 (the cap); BulkDiscount gives order O-1004 a discount of 0 (only 3 units).

### Step 4: A checkout that receives its policy

Write `Checkout` with a constructor that receives a `PricingPolicy` (constructor injection) and the methods `discount(Order)`, `vat(Order)` and `total(Order)` for BR-08. Checkout must never use `new LoyaltyDiscount()`, `instanceof` or a cast.

> **EXPECTED RESULT**
>
> For order O-1002 with the bulk policy: discount 8_250, VAT 21_945 and total 178_695 piastres.

### Step 5: Process the orders in one loop

In `Main`, build the four orders from the test data and move each one as the table says. Keep the orders in an `Order[]` and their checkouts in a `Checkout[]` with the same index. In one `for` loop, print one line per order, then a summary line. Show the policy name with `getClass().getSimpleName()` on the policy, and money with an `egp(long)` helper ("EGP %d.%02d").

```
O-1001 | PAID | LoyaltyDiscount | subtotal EGP 1500.00 | discount EGP 100.00 | VAT EGP 196.00 | total EGP 1596.00
O-1002 | SHIPPED | BulkDiscount | subtotal EGP 1650.00 | discount EGP 82.50 | VAT EGP 219.45 | total EGP 1786.95
O-1003 | CANCELLED | LoyaltyDiscount | subtotal EGP 800.00 | discount EGP 0.00 | VAT EGP 112.00 | total EGP 912.00
O-1004 | PAID | BulkDiscount | subtotal EGP 2050.00 | discount EGP 0.00 | VAT EGP 287.00 | total EGP 2337.00
Paid or shipped: 3 | Cancelled: 1 | Revenue: EGP 5719.95 | Discounts: EGP 182.50
```

> **EXPECTED RESULT**
>
> Your output matches the block above, line for line. Revenue and discounts count only PAID and SHIPPED orders.

### Step 6: Prove the rules and write the README

After the loop, try three things that the rules forbid and catch each exception: add a line to O-1001 (PAID), cancel O-1002 (SHIPPED), and add a line with quantity 12 to a new order. Print "Rejected: " + the exception message for each. Then write `README.md` that lists BR-01 to BR-08 and, for each rule, the class and method that enforces it.

> **EXPECTED RESULT**
>
> Three "Rejected: …" lines, and a README with one line per rule naming its class and method.

## 4. Done when

- ☐ Every field is private, there are no setters, and invalid products, customers and lines are rejected in constructors or actions
- ☐ Order moves only NEW → PAID → SHIPPED and cancels only from NEW or PAID
- ☐ Two PricingPolicy implementations; Checkout receives its policy and never uses instanceof or casts
- ☐ The loop output matches the expected block exactly, with money only in long piastres
- ☐ Three rule violations are rejected, and the README maps each rule to its class and method
- ☐ Every team member can explain any class in the demo

## 5. What to submit

- One ZIP per team named `Sprint1_Project_<TeamName>.zip` with the shahn-store project: all .java files and README.md. One member uploads it.
- The demo in Coach Workshop 1 of Week 3 (Monday 30 November): run the program and the rule checks, and every member explains one class.

> **DEADLINE**
>
> **Monday 30 November 2026, 4:00 PM (Cairo), before the demo in Coach Workshop 1 of Week 3**, on the LMS: Sprint 1 › Sprint Project. Late work loses 5% a day.

## 6. How it is graded

| Scope: what you deliver | Weight |
|-------------------------|--------|
| Product, Customer and OrderLine with validation | 20% |
| Order: lines, status flow and business actions | 25% |
| PricingPolicy, two implementations and Checkout with an injected policy | 25% |
| Main: one loop and the summary line | 15% |
| Rule checks, README rule map and the team demo | 15% |

| Quality: how well you deliver it | Weight |
|----------------------------------|--------|
| Encapsulation: private fields, no setters, rules enforced inside the objects | 35% |
| Polymorphism and SOLID: no instanceof or casts, the policy is injected | 35% |
| Right types and clean code: long piastres, String phone numbers, clear names | 30% |

## 7. Troubleshooting

| Symptom | Likely cause | Fix |
|---------|--------------|-----|
| Total is off by 1 piastre | VAT was rounded up, or calculated with double | Use long arithmetic: (subtotal − discount) × 14 / 100 rounds down |
| ArrayIndexOutOfBoundsException in addLine | A sixth line was added to the array of 5 | Check the line counter first and throw a clear exception |
| The loyalty discount is 15_000 for O-1001 | The cap was not applied | Use Math.min(10% of the subtotal, 10_000) |
| Revenue includes the cancelled order | The summary adds every order | Add only orders whose status is PAID or SHIPPED |
| cannot find symbol: OrderStatus | OrderStatus.java is missing or in another folder | Create OrderStatus.java from the starter in the same folder as your classes |

## 8. Stretch goals (optional)

- Add a third policy, RamadanDiscount (EGP 50 off orders above EGP 1,000), without changing Checkout or the loop
- Make Order refuse a second line with the same SKU and increase the quantity of the existing line instead

## 9. References

- Session 3 slides: Sprint 1 › Week 2 › Session 3 › Slides (PDF), chapters 1 to 3
- Session 4 slides: Sprint 1 › Week 2 › Session 4 › Slides (PDF), chapters 4 to 6
- Java tutorial, enum types: docs.oracle.com/javase/tutorial/java/javaOO/enum.html
