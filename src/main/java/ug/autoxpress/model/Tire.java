package ug.autoxpress.model;

import java.math.BigDecimal;

/** DAY 2/3 - a Tire IS-A Product (inheritance). */
public class Tire extends Product {

    private final String brand;
    private final String size;          // e.g. "195/65R15"
    private final Condition condition;

    public Tire(String sku, String brand, String size, Condition condition,
                BigDecimal unitPrice, int quantityInStock) {
        super(sku, brand + " " + size, unitPrice, quantityInStock); // call the parent constructor first
        this.brand = brand;
        this.size = size;
        this.condition = condition;
    }

    public String getBrand() { return brand; }
    public String getSize() { return size; }
    public Condition getCondition() { return condition; }

    @Override
    public String describe() {
        return "%s %s tire %s (%s)".formatted(condition, brand, size, getSku());
    }

    @Override
    public String category() {
        return "TIRE";
    }
}
