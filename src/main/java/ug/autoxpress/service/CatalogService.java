package ug.autoxpress.service;

import ug.autoxpress.inventory.Repository;
import ug.autoxpress.model.Product;

import java.util.List;

/**
 * Supports the assignment's product stock book: list, look up, and receive products.
 * Receiving updates aggregate on-hand quantity only; it does not create an import-batch
 * record or capture the batch unit cost and resale price.
 */
public class CatalogService {
    private final Repository<Product, String> products;

    public CatalogService(Repository<Product, String> products) {
        this.products = products;
    }

    public List<Product> listProducts() {
        return products.findAll();
    }

    public Product findProduct(String sku) {
        return products.findById(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));
    }

    public Product receiveStock(String sku, int quantity) {
        Product product = findProduct(sku);
        product.receive(quantity);
        return products.save(product);
    }
}
