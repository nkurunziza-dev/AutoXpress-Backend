package ug.autoxpress.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Assignment mapping: common product fields for imported tires and spare parts.
 * This phase stores resale price and aggregate stock; it does not yet store import
 * batches or purchase cost, per-batch remaining quantity, or tire vehicle-fit data.
 *
 * Encapsulation: fields are private; other classes change stock only through
 * methods that protect the rules (no negative stock, positive quantities).
 */
public abstract class Product implements Identifiable<String> {

    private final String sku;          // stock keeping unit, e.g. "TYR-0001"
    private final String name;
    private BigDecimal unitPrice;      // UGX
    private int quantityInStock;

    protected Product(String sku, String name, BigDecimal unitPrice, int quantityInStock) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku is required");
        }
        if (unitPrice == null || unitPrice.signum() <= 0) {
            throw new IllegalArgumentException("unitPrice must be positive");
        }
        if (quantityInStock < 0) {
            throw new IllegalArgumentException("quantityInStock cannot be negative");
        }
        this.sku = sku;
        this.name = Objects.requireNonNull(name, "name");
        this.unitPrice = unitPrice;
        this.quantityInStock = quantityInStock;
    }

    /** Each kind of product describes itself differently: polymorphism. */
    public abstract String describe();

    /** Category used in reports, e.g. "TIRE" or "SPARE_PART". */
    public abstract String category();

    @Override
    public String id() {
        return sku;
    }

    public String getSku() { return sku; }
    public String getName() { return name; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantityInStock() { return quantityInStock; }

    public void changePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.signum() <= 0) {
            throw new IllegalArgumentException("price must be positive");
        }
        this.unitPrice = newPrice;
    }

    /** Called when a new import batch arrives. */
    public void receive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        quantityInStock += quantity;
    }

    /** Called when items are sold. Returns false (and changes nothing) if stock is too low. */
    public boolean remove(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        if (quantity > quantityInStock) {
            return false;
        }
        quantityInStock -= quantity;
        return true;
    }

    // Two products are the same product if they have the same SKU.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;   // pattern matching instanceof (Java 16+)
        return sku.equals(other.sku);
    }

    @Override
    public int hashCode() {
        return sku.hashCode();
    }

    @Override
    public String toString() {
        return describe();
    }
}
