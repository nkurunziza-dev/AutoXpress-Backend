package ug.autoxpress.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/** Reads and creates the parent records referenced by stock batches and sales. */
@Repository
public class MasterDataRepository {
    private final JdbcTemplate jdbc;

    public MasterDataRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<ProductOption> findProducts() {
        return jdbc.query("SELECT sku, product_type, name FROM product ORDER BY sku",
                (rs, row) -> new ProductOption(rs.getString("sku"), rs.getString("product_type"), rs.getString("name")));
    }

    public boolean productExists(String sku) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM product WHERE sku = ?", Integer.class, sku);
        return count != null && count > 0;
    }

    public void insertProduct(ProductRequest p) {
        jdbc.update("""
                INSERT INTO product (sku, product_type, name, brand, tire_size, tire_condition,
                                     vehicle_fit, part_number, compatible_make)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, p.sku(), p.productType(), p.name(), blankToNull(p.brand()), blankToNull(p.tireSize()),
                blankToNull(p.tireCondition()), blankToNull(p.vehicleFit()), blankToNull(p.partNumber()),
                blankToNull(p.compatibleMake()));
    }

    public List<CustomerOption> findCustomers() {
        return jdbc.query("SELECT customer_id, customer_type, display_name FROM customer ORDER BY display_name",
                (rs, row) -> new CustomerOption(rs.getString("customer_id"),
                        rs.getString("customer_type"), rs.getString("display_name")));
    }

    public boolean customerExists(String id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM customer WHERE customer_id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    public void insertCustomer(CustomerRequest c) {
        BigDecimal creditLimit = c.creditLimit() == null ? BigDecimal.ZERO : c.creditLimit();
        jdbc.update("""
                INSERT INTO customer (customer_id, customer_type, display_name, phone, tin, credit_limit)
                VALUES (?, ?, ?, ?, ?, ?)
                """, c.customerId(), c.customerType(), c.displayName(), blankToNull(c.phone()),
                blankToNull(c.tin()), creditLimit);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record ProductRequest(String sku, String productType, String name, String brand,
                                 String tireSize, String tireCondition, String vehicleFit,
                                 String partNumber, String compatibleMake) {}
    public record ProductOption(String sku, String productType, String name) {}
    public record CustomerRequest(String customerId, String customerType, String displayName,
                                  String phone, String tin, BigDecimal creditLimit) {}
    public record CustomerOption(String customerId, String customerType, String displayName) {}
}
