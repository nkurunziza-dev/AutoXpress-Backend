package ug.autoxpress.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Customer pays a deposit now and the rest by the due date. */
public record DeferredPayment(BigDecimal deposit, LocalDate dueDate) implements Payment {

    public DeferredPayment {
        if (deposit.signum() < 0) {
            throw new IllegalArgumentException("deposit cannot be negative");
        }
    }

    @Override
    public BigDecimal amountReceivedNow(BigDecimal saleTotal) {
        return deposit.min(saleTotal);   // never receive more than the total
    }
}
