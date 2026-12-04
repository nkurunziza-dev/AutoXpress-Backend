package ug.autoxpress.service;

/** Thrown when a SKU does not exist. Unchecked: it signals bad input or a bug. */
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String sku) {
        super("No product with SKU " + sku);
    }
}
