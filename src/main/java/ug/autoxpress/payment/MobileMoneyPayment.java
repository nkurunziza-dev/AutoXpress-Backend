package ug.autoxpress.payment;

import java.math.BigDecimal;

/** Customer pays the full amount now by mobile money; we keep the transaction reference. */
public record MobileMoneyPayment(String network, String transactionRef) implements Payment {
    @Override
    public BigDecimal amountReceivedNow(BigDecimal saleTotal) {
        return saleTotal;
    }
}
