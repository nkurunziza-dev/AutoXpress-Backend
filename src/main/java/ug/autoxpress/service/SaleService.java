package ug.autoxpress.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ug.autoxpress.inventory.Repository;
import ug.autoxpress.model.Customer;
import ug.autoxpress.model.OrganizationCustomer;
import ug.autoxpress.model.PaymentType;
import ug.autoxpress.model.Product;
import ug.autoxpress.model.Sale;
import ug.autoxpress.model.SaleLine;
import ug.autoxpress.payment.DeferredPayment;
import ug.autoxpress.payment.Payment;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * DAY 6 - the class we unit-test with JUnit 5 and Mockito.
 *
 * All collaborators arrive through the constructor (dependency injection), so a test
 * can pass mocks instead of real repositories. Even the clock is injected, so tests
 * control "today".
 *
 * On Day 8 this same shape becomes a Spring @Service.
 */
public class SaleService {

    private static final Logger log = LoggerFactory.getLogger(SaleService.class);

    private final Repository<Product, String> products;
    private final Repository<Sale, Long> sales;
    private final Clock clock;
    private final AtomicLong nextId = new AtomicLong(1000);

    public SaleService(Repository<Product, String> products, Repository<Sale, Long> sales, Clock clock) {
        this.products = products;
        this.sales = sales;
        this.clock = clock;
    }

    /**
     * Sells the requested items.
     * Rules:
 *  1. Every SKU must exist                        -> ProductNotFoundException
 *  2. There must be enough stock for every item   -> InsufficientStockException (nothing is changed)
 *  3. Individuals and organizations may use deferred terms; organization credit
 *     remains bounded by its configured limit     -> CreditNotAllowedException
     */
    public Sale sell(Customer customer, List<OrderItem> items, Payment payment) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("a sale needs at least one item");
        }

        // Pass 1: look up and check everything BEFORE changing any stock.
        // Combine repeated SKUs first: separate lines must not each pass a stock
        // check when their combined quantity is greater than the available stock.
        Map<String, Integer> quantityBySku = items.stream()
                .collect(Collectors.toMap(OrderItem::sku, OrderItem::quantity, Integer::sum));
        List<Product> found = items.stream()
                .map(item -> products.findById(item.sku())
                        .orElseThrow(() -> new ProductNotFoundException(item.sku())))
                .toList();

        for (var entry : quantityBySku.entrySet()) {
            Product p = products.findById(entry.getKey())
                    .orElseThrow(() -> new ProductNotFoundException(entry.getKey()));
            int wanted = entry.getValue();
            if (p.getQuantityInStock() < wanted) {
                throw new InsufficientStockException(p.getSku(), wanted, p.getQuantityInStock());
            }
        }

        LocalDate today = LocalDate.now(clock);
        PaymentType type = (payment instanceof DeferredPayment) ? PaymentType.DEFERRED : PaymentType.CASH;
        LocalDate due = (payment instanceof DeferredPayment d) ? d.dueDate() : null;

        Sale sale = new Sale(nextId.getAndIncrement(), customer, today, type, due);
        for (int i = 0; i < items.size(); i++) {
            Product p = found.get(i);
            sale.addLine(new SaleLine(p, items.get(i).quantity(), p.getUnitPrice()));
        }

        BigDecimal total = sale.total();
        if (type == PaymentType.DEFERRED) {
            checkCredit(customer, payment.outstanding(total));
        }

        // Pass 2: everything is valid - now change state.
        for (int i = 0; i < items.size(); i++) {
            found.get(i).remove(items.get(i).quantity());
            products.save(found.get(i));
        }
        BigDecimal paidNow = payment.amountReceivedNow(total);
        if (paidNow.signum() > 0) {
            sale.recordPayment(paidNow);
        }

        Sale saved = sales.save(sale);
        log.info("Sale {} for {}: total {} {}, balance {}", saved.id(), customer.id(), total, type, saved.balance());
        return saved;
    }

    private void checkCredit(Customer customer, BigDecimal newDebt) {
        // The assignment allows deferred sales to both customer types. The supplied
        // facilitator model defines a credit limit only for organizations, so apply
        // that extra cap to organizations while leaving individual sales eligible.
        if (!(customer instanceof OrganizationCustomer org)) {
            return;
        }
        if (!org.mayBuyOnCredit()) {
            throw new CreditNotAllowedException(org.displayName() + " has no organization credit limit");
        }
        BigDecimal existingDebt = sales.findAll().stream()
                .filter(s -> s.getCustomer().id().equals(customer.id()))
                .map(Sale::balance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDebt = existingDebt.add(newDebt);
        if (totalDebt.compareTo(org.creditLimit()) > 0) {
            throw new CreditNotAllowedException(
                    "Credit limit exceeded for %s: would owe %s, limit %s"
                            .formatted(org.name(), totalDebt, org.creditLimit()));
        }
    }
}
