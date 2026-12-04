package ug.autoxpress.payment;

import java.math.BigDecimal;

/**
 * DAY 3 - an interface describes WHAT a type can do, not HOW.
 * Sealed: the compiler knows every possible kind of Payment, which lets
 * a switch over a Payment be checked for completeness (Java 21).
 */
public sealed interface Payment permits CashPayment, DeferredPayment, MobileMoneyPayment {

    /** Amount received today. */
    BigDecimal amountReceivedNow(BigDecimal saleTotal);

    /** Amount still owed after today. */
    default BigDecimal outstanding(BigDecimal saleTotal) {
        return saleTotal.subtract(amountReceivedNow(saleTotal));
    }
}
