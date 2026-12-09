package ug.autoxpress.service;

import ug.autoxpress.inventory.Repository;
import ug.autoxpress.model.Sale;

import java.math.BigDecimal;

/**
 * Applies later installments to deferred sales, enforcing positive payments and the
 * no-overpayment rule needed to keep the sales/debt book accurate. Records are in-memory.
 */
public class PaymentService {
    private final Repository<Sale, Long> sales;

    public PaymentService(Repository<Sale, Long> sales) {
        this.sales = sales;
    }

    public Sale recordPayment(long saleId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment must be greater than zero.");
        }
        Sale sale = sales.findById(saleId)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found: " + saleId));
        if (sale.balance().signum() <= 0) {
            throw new IllegalArgumentException("This sale is already fully paid.");
        }
        if (amount.compareTo(sale.balance()) > 0) {
            throw new IllegalArgumentException("Payment cannot exceed the outstanding balance.");
        }
        sale.recordPayment(amount);
        return sales.save(sale);
    }
}
