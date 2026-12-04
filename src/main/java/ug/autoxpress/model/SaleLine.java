package ug.autoxpress.model;

import java.math.BigDecimal;

/** One line on a sales receipt: which product, how many, at what price. */
public record SaleLine(Product product, int quantity, BigDecimal unitPrice) {

    public SaleLine {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
    }

    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
