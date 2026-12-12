package ug.autoxpress.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** JSON body used by POST /api/sales. Prices come from stock_batch, not from the browser. */
public record SaleRequest(
        String customerId,
        String paymentType,
        LocalDate dueDate,
        BigDecimal initialPayment,
        List<SaleItemRequest> items) {
    public record SaleItemRequest(Long batchId, Integer quantity) {}
}
