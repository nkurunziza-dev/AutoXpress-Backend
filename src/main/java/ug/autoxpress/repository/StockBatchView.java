package ug.autoxpress.repository;

import java.math.BigDecimal;

public record StockBatchView(Long batchId, String sku, String name,
                             BigDecimal resalePrice, int quantityRemaining) {
}
