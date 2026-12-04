package ug.autoxpress.service;

/** What the customer asks for at the counter: a SKU and a quantity. */
public record OrderItem(String sku, int quantity) {
    public OrderItem {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
    }
}
