package ug.autoxpress.payment;

import java.math.BigDecimal;
import java.util.List;

/**
 * DAY 3 - polymorphism in action.
 * The same call p.amountReceivedNow(total) runs different code depending on
 * the REAL type of the object (dynamic dispatch).
 */
public class ReceiptPrinter {

    /** Pattern matching for switch (Java 21). No default needed: Payment is sealed. */
    static String paymentNote(Payment p) {
        return switch (p) {
            case CashPayment c -> "Paid in cash";
            case MobileMoneyPayment m -> "Paid by " + m.network() + ", ref " + m.transactionRef();
            case DeferredPayment d -> "Deposit received, balance due by " + d.dueDate();
        };
    }

    public static void main(String[] args) {
        BigDecimal total = new BigDecimal("1400000");
        List<Payment> payments = List.of(
                new CashPayment(),
                new MobileMoneyPayment("MTN MoMo", "MP2611290001"),
                new DeferredPayment(new BigDecimal("400000"), java.time.LocalDate.of(2026, 12, 31)));

        for (Payment p : payments) {       // one loop, many behaviours
            System.out.printf("%-45s received now: %,d  outstanding: %,d%n",
                    paymentNote(p),
                    p.amountReceivedNow(total).longValue(),
                    p.outstanding(total).longValue());
        }
    }
}
