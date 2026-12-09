package ug.autoxpress.payment;

import java.math.BigDecimal;
import java.util.List;
import ug.autoxpress.model.Sale;
import ug.autoxpress.model.SaleLine;

/**
 * DAY 3 - polymorphism in action.
 * The same call p.amountReceivedNow(total) runs different code depending on
 * the REAL type of the object (dynamic dispatch).
 */
public class ReceiptPrinter {

    /** Prints the just-saved sale as a cashier-friendly receipt in the console. */
    public static void print(Sale sale) {
        String border = "=".repeat(64);
        System.out.println();
        System.out.println(border);
        System.out.println("                      AUTOXPRESS UGANDA");
        System.out.println("                         SALE RECEIPT");
        System.out.println(border);
        System.out.printf("Receipt: #%d%nDate:    %s%nCustomer: %s (%s)%n",
                sale.id(), sale.getDate(), sale.getCustomer().displayName(), sale.getCustomer().id());
        System.out.println("-".repeat(64));
        System.out.printf("%-34s %5s %12s %14s%n", "ITEM", "QTY", "UNIT (UGX)", "LINE (UGX)");
        System.out.println("-".repeat(64));
        for (SaleLine item : sale.getLines()) {
            System.out.printf("%-34.34s %5d %12s %14s%n",
                    item.product().getName(), item.quantity(), item.unitPrice().toPlainString(),
                    item.lineTotal().toPlainString());
            System.out.printf("  SKU: %s%n", item.product().getSku());
        }
        System.out.println("-".repeat(64));
        System.out.printf("Payment:       %s%n", sale.getPaymentType());
        if (sale.getDueDate() != null) {
            System.out.printf("Due date:      %s%n", sale.getDueDate());
        }
        System.out.printf("TOTAL:         UGX %s%n", sale.total().toPlainString());
        System.out.printf("PAID:          UGX %s%n", sale.getAmountPaid().toPlainString());
        System.out.printf("BALANCE:       UGX %s%n", sale.balance().toPlainString());
        System.out.println(border);
        System.out.printf("Sale #%d saved. Total UGX %s; paid UGX %s; balance UGX %s.%n",
                sale.id(), sale.total().toPlainString(), sale.getAmountPaid().toPlainString(),
                sale.balance().toPlainString());
        System.out.println(border);
    }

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
