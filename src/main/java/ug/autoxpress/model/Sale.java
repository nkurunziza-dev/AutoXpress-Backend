package ug.autoxpress.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A sale recorded in what used to be the sales "black book".
 * Composition: a Sale HAS-A customer and HAS-MANY sale lines.
 */
public class Sale implements Identifiable<Long> {

    private final Long id;
    private final Customer customer;
    private final LocalDate date;
    private final PaymentType paymentType;
    private final LocalDate dueDate;            // only for DEFERRED sales, else null
    private final List<SaleLine> lines = new ArrayList<>();
    private BigDecimal amountPaid = BigDecimal.ZERO;

    public Sale(Long id, Customer customer, LocalDate date, PaymentType paymentType, LocalDate dueDate) {
        if (paymentType == PaymentType.DEFERRED && dueDate == null) {
            throw new IllegalArgumentException("a deferred sale needs a due date");
        }
        this.id = id;
        this.customer = customer;
        this.date = date;
        this.paymentType = paymentType;
        this.dueDate = dueDate;
    }

    public void addLine(SaleLine line) {
        lines.add(line);
    }

    public void recordPayment(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("payment must be positive");
        }
        amountPaid = amountPaid.add(amount);
    }

    public BigDecimal total() {
        BigDecimal sum = BigDecimal.ZERO;
        for (SaleLine line : lines) {
            sum = sum.add(line.lineTotal());
        }
        return sum;
    }

    public BigDecimal balance() {
        return total().subtract(amountPaid);
    }

    public boolean isOverdue(LocalDate today) {
        return paymentType == PaymentType.DEFERRED
                && balance().signum() > 0
                && today.isAfter(dueDate);
    }

    @Override public Long id() { return id; }
    public Customer getCustomer() { return customer; }
    public LocalDate getDate() { return date; }
    public PaymentType getPaymentType() { return paymentType; }
    public LocalDate getDueDate() { return dueDate; }
    public BigDecimal getAmountPaid() { return amountPaid; }

    /** Read-only view: callers cannot add lines behind our back. */
    public List<SaleLine> getLines() {
        return Collections.unmodifiableList(lines);
    }
}
