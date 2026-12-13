package ug.autoxpress.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.EmptyResultDataAccessException;
import ug.autoxpress.repository.SaleRepository;
import ug.autoxpress.repository.SaleRequest;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** Coordinates the multiple SQL writes that must succeed or fail as one sale. */
@Service
public class DatabaseSaleService {
    private final SaleRepository sales;

    public DatabaseSaleService(SaleRepository sales) {
        this.sales = sales;
    }

    @Transactional
    public SaleRepository.SaleSummary create(SaleRequest request) {
        if (request == null || request.customerId() == null || request.customerId().isBlank())
            throw new IllegalArgumentException("Choose a customer.");
        if (request.items() == null || request.items().isEmpty())
            throw new IllegalArgumentException("A sale must contain at least one item.");
        String type = request.paymentType() == null ? "" : request.paymentType().trim().toUpperCase();
        if (!type.equals("CASH") && !type.equals("DEFERRED"))
            throw new IllegalArgumentException("Payment type must be CASH or DEFERRED.");
        if (type.equals("DEFERRED") && request.dueDate() == null)
            throw new IllegalArgumentException("A deferred sale needs a due date.");
        if (type.equals("CASH") && request.dueDate() != null)
            throw new IllegalArgumentException("A cash sale must not have a due date.");

        Map<Long, Integer> quantityByBatch = new LinkedHashMap<>();
        for (SaleRequest.SaleItemRequest item : request.items()) {
            if (item == null || item.batchId() == null || item.batchId() < 1 || item.quantity() == null || item.quantity() < 1)
                throw new IllegalArgumentException("Each sale item needs a batch and a positive quantity.");
            quantityByBatch.merge(item.batchId(), item.quantity(), Integer::sum);
        }

        SaleRepository.CustomerCredit customer;
        try {
            customer = sales.findCustomerForSale(request.customerId().trim());
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("Customer was not found: " + request.customerId());
        }

        // Lock in a stable order to reduce deadlocks if two sales use several batches.
        Map<Long, SaleRepository.LockedBatch> locked = new LinkedHashMap<>();
        for (Long batchId : new TreeSet<>(quantityByBatch.keySet())) {
            SaleRepository.LockedBatch batch;
            try {
                batch = sales.lockBatch(batchId);
            } catch (EmptyResultDataAccessException e) {
                throw new IllegalArgumentException("Stock batch was not found: " + batchId);
            }
            int wanted = quantityByBatch.get(batchId);
            if (batch.quantityRemaining() < wanted)
                throw new IllegalArgumentException("Batch " + batchId + " has only " + batch.quantityRemaining() + " units remaining.");
            locked.put(batchId, batch);
        }

        BigDecimal total = BigDecimal.ZERO;
        for (SaleRequest.SaleItemRequest item : request.items()) {
            total = total.add(locked.get(item.batchId()).resalePrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        BigDecimal paidNow = type.equals("CASH") ? total :
                (request.initialPayment() == null ? BigDecimal.ZERO : request.initialPayment());
        if (paidNow.signum() < 0 || paidNow.compareTo(total) > 0)
            throw new IllegalArgumentException("Initial payment must be between zero and the sale total.");
        if (type.equals("CASH") && request.initialPayment() != null && request.initialPayment().compareTo(total) != 0)
            throw new IllegalArgumentException("A cash sale must be paid in full.");

        // Preserve the console app's organization credit limit rule.
        if (type.equals("DEFERRED") && "ORGANIZATION".equals(customer.customerType())) {
            BigDecimal debt = sales.findCustomerDebt(request.customerId().trim());
            if (debt.add(total.subtract(paidNow)).compareTo(customer.creditLimit()) > 0)
                throw new IllegalArgumentException("This deferred sale would exceed the customer's credit limit.");
        }

        long saleId = sales.insertSale(request.customerId().trim(), type,
                type.equals("DEFERRED") ? request.dueDate() : null);
        int lineNo = 1;
        for (SaleRequest.SaleItemRequest item : request.items()) {
            SaleRepository.LockedBatch batch = locked.get(item.batchId());
            sales.insertItem(saleId, lineNo++, item.batchId(), item.quantity(), batch.resalePrice());
        }
        quantityByBatch.forEach(sales::reduceBatch);
        if (paidNow.signum() > 0) sales.addPayment(saleId, paidNow);
        return sales.findById(saleId);
    }

    @Transactional
    public SaleRepository.SaleSummary recordPayment(long saleId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0)
            throw new IllegalArgumentException("Payment must be greater than zero.");
        try {
            sales.lockSale(saleId);
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("Sale was not found: " + saleId);
        }
        SaleRepository.SaleSummary sale = sales.findById(saleId);
        if (sale.balance().signum() <= 0) throw new IllegalArgumentException("This sale is already fully paid.");
        if (amount.compareTo(sale.balance()) > 0)
            throw new IllegalArgumentException("Payment cannot exceed the outstanding balance.");
        sales.addPaymentToSale(saleId, amount);
        return sales.findById(saleId);
    }

    public List<SaleRepository.SaleSummary> list() { return sales.findAll(); }
    public List<SaleRepository.SaleSummary> overdue() { return sales.findOverdue(); }
}
