package ug.autoxpress.payment;

import java.math.BigDecimal;

/** Customer pays the full amount now. */
public record CashPayment() implements Payment {
    @Override
    public BigDecimal amountReceivedNow(BigDecimal saleTotal) {
        return saleTotal;
    }
}
