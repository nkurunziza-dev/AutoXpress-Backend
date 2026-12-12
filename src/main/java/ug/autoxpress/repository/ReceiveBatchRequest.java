package ug.autoxpress.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceiveBatchRequest(
        String sku, LocalDate importDate, String originCountry,
        int quantity, BigDecimal unitCost, BigDecimal resalePrice) {}
