package ug.autoxpress.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class StockBatchRepository {
    private final JdbcTemplate jdbc;

    public StockBatchRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<StockBatchView> findAvailable() {
        String sql = """
                SELECT b.batch_id, p.sku, p.name,
                       b.resale_price, b.qty_remaining
                FROM stock_batch b
                JOIN product p ON p.sku = b.sku
                WHERE b.qty_remaining > 0
                ORDER BY p.sku, b.import_date
                """;
        return jdbc.query(sql, (rs, row) -> new StockBatchView(
                rs.getLong("batch_id"),
                rs.getString("sku"),
                rs.getString("name"),
                rs.getBigDecimal("resale_price"),
                rs.getInt("qty_remaining")));
    }
}
