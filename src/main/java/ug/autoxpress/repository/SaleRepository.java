package ug.autoxpress.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Statement;
import java.util.List;

@Repository
public class SaleRepository {
    private final JdbcTemplate jdbc;

    public SaleRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public CustomerCredit findCustomerForSale(String customerId) {
        return jdbc.queryForObject("SELECT customer_type, credit_limit FROM customer WHERE customer_id = ?",
                (rs, row) -> new CustomerCredit(rs.getString("customer_type"),
                        rs.getBigDecimal("credit_limit")), customerId);
    }

    /** Lock the batch until the surrounding sale transaction commits or rolls back. */
    public LockedBatch lockBatch(long batchId) {
        return jdbc.queryForObject("""
                SELECT batch_id, resale_price, qty_remaining
                FROM stock_batch WHERE batch_id = ? FOR UPDATE
                """, (rs, row) -> new LockedBatch(rs.getLong("batch_id"),
                rs.getBigDecimal("resale_price"), rs.getInt("qty_remaining")), batchId);
    }

    public BigDecimal findCustomerDebt(String customerId) {
        return jdbc.queryForObject("""
                SELECT COALESCE(SUM(sale_totals.total - sale_totals.paid), 0)
                FROM (
                    SELECT s.sale_id,
                           COALESCE(SUM(si.quantity * si.unit_price), 0) AS total,
                           COALESCE((SELECT SUM(p.amount) FROM payment p WHERE p.sale_id = s.sale_id), 0) AS paid
                    FROM sale s
                    LEFT JOIN sale_item si ON si.sale_id = s.sale_id
                    WHERE s.customer_id = ?
                    GROUP BY s.sale_id
                ) sale_totals
                """, BigDecimal.class, customerId);
    }

    public long insertSale(String customerId, String paymentType, java.time.LocalDate dueDate) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement("""
                    INSERT INTO sale (customer_id, sale_date, payment_type, due_date)
                    VALUES (?, CURRENT_DATE, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, customerId);
            statement.setString(2, paymentType);
            statement.setObject(3, dueDate);
            return statement;
        }, key);
        Number id = key.getKey();
        if (id == null) throw new IllegalStateException("Database did not return the new sale ID");
        return id.longValue();
    }

    public void insertItem(long saleId, int lineNo, long batchId, int quantity, BigDecimal unitPrice) {
        jdbc.update("""
                INSERT INTO sale_item (sale_id, line_no, batch_id, quantity, unit_price)
                VALUES (?, ?, ?, ?, ?)
                """, saleId, lineNo, batchId, quantity, unitPrice);
    }

    public void reduceBatch(long batchId, int quantity) {
        int changed = jdbc.update("""
                UPDATE stock_batch SET qty_remaining = qty_remaining - ?
                WHERE batch_id = ? AND qty_remaining >= ?
                """, quantity, batchId, quantity);
        if (changed != 1) throw new IllegalStateException("Stock changed while saving sale; retry it");
    }

    public void addPayment(long saleId, BigDecimal amount) {
        jdbc.update("INSERT INTO payment (sale_id, amount) VALUES (?, ?)", saleId, amount);
    }

    public List<SaleSummary> findAll() {
        return jdbc.query(summarySql(false), this::mapSummary);
    }

    public List<SaleSummary> findOverdue() {
        return jdbc.query(summarySql(true), this::mapSummary);
    }

    public SaleSummary findById(long saleId) {
        String sql = summarySql(false).replace(" ORDER BY s.sale_id DESC", "") + " WHERE s.sale_id = ?";
        return jdbc.queryForObject(sql, this::mapSummary, saleId);
    }

    public void addPaymentToSale(long saleId, BigDecimal amount) {
        jdbc.update("INSERT INTO payment (sale_id, amount) VALUES (?, ?)", saleId, amount);
    }

    public void lockSale(long saleId) {
        jdbc.queryForObject("SELECT sale_id FROM sale WHERE sale_id = ? FOR UPDATE",
                Long.class, saleId);
    }

    private String summarySql(boolean overdueOnly) {
        String sql = """
                SELECT s.sale_id, s.customer_id, c.display_name, s.sale_date, s.payment_type, s.due_date,
                       COALESCE(items.total, 0) AS total,
                       COALESCE(payments.paid, 0) AS paid
                FROM sale s
                JOIN customer c ON c.customer_id = s.customer_id
                LEFT JOIN (
                    SELECT sale_id, SUM(quantity * unit_price) AS total
                    FROM sale_item GROUP BY sale_id
                ) items ON items.sale_id = s.sale_id
                LEFT JOIN (
                    SELECT sale_id, SUM(amount) AS paid
                    FROM payment GROUP BY sale_id
                ) payments ON payments.sale_id = s.sale_id
                """;
        if (overdueOnly) sql += " WHERE s.payment_type = 'DEFERRED' AND s.due_date < CURRENT_DATE AND COALESCE(items.total, 0) > COALESCE(payments.paid, 0)";
        if (!overdueOnly) sql += " ORDER BY s.sale_id DESC";
        return sql;
    }

    private SaleSummary mapSummary(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
        BigDecimal total = rs.getBigDecimal("total");
        BigDecimal paid = rs.getBigDecimal("paid");
        return new SaleSummary(rs.getLong("sale_id"), rs.getString("customer_id"),
                rs.getString("display_name"), rs.getDate("sale_date").toLocalDate(),
                rs.getString("payment_type"), rs.getDate("due_date") == null ? null : rs.getDate("due_date").toLocalDate(),
                total, paid, total.subtract(paid));
    }

    public record CustomerCredit(String customerType, BigDecimal creditLimit) {}
    public record LockedBatch(long batchId, BigDecimal resalePrice, int quantityRemaining) {}
    public record SaleSummary(long saleId, String customerId, String customerName,
                              java.time.LocalDate saleDate, String paymentType, java.time.LocalDate dueDate,
                              BigDecimal total, BigDecimal paid, BigDecimal balance) {}
}
