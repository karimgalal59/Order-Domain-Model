public class Checkout {
    private static final long VAT_PERCENT = 14;

    private final PricingPolicy policy;

    public Checkout(PricingPolicy policy) {
        this.policy = policy;
    }

    public long discount(Order order) {
        return policy.discountFor(order);
    }

    // BR-08: VAT = 14% of (subtotal - discount), long arithmetic rounds down
    public long vat(Order order) {
        return (order.subtotal() - discount(order)) * VAT_PERCENT / 100;
    }

    // BR-08: total = subtotal - discount + VAT
    public long total(Order order) {
        return order.subtotal() - discount(order) + vat(order);
    }

    public PricingPolicy getPolicy() {
        return policy;
    }
}
