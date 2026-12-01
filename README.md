# Shahn Store Order Domain

Rule map: each business rule and the class and method that enforces it.

- BR-01: `Product` constructor (validates SKU and unit price; fields are `private final`, getters only)
- BR-02: `Customer` constructor (validates the phone number: 11 digits, starts with 010, 011, 012 or 015)
- BR-03: `OrderLine` constructor (quantity 1 to 10) and `OrderLine.lineTotal()`
- BR-04: `Order` constructor, `Order.addLine()` (at most 5 lines) and `Order.subtotal()`
- BR-05: `Order.addLine()`, `Order.pay()`, `Order.ship()` and `Order.cancel()` (status flow NEW → PAID → SHIPPED, cancel only from NEW or PAID)
- BR-06: `LoyaltyDiscount.discountFor()` (10% of the subtotal, capped at 10_000 piastres)
- BR-07: `BulkDiscount.discountFor()` (5% of the subtotal for 5 units or more)
- BR-08: `Checkout.vat()` and `Checkout.total()` (14% VAT on subtotal minus discount, rounded down)
