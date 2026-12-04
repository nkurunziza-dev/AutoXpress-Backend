package ug.autoxpress.reports;

import ug.autoxpress.model.Customer;
import ug.autoxpress.model.PaymentType;
import ug.autoxpress.model.Product;
import ug.autoxpress.model.Sale;
import ug.autoxpress.model.SaleLine;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * DAY 4 - lambdas and the Stream API answering real business questions.
 * Read each method as a sentence: "from the sales, keep..., turn each into..., collect...".
 */
public class SalesReport {

    private final List<Sale> sales;

    public SalesReport(List<Sale> sales) {
        this.sales = List.copyOf(sales);
    }

    /** Q1. What is our total revenue (value of all sales)? map + reduce */
    public BigDecimal totalRevenue() {
        return sales.stream()
                .map(Sale::total)                          // Sale -> BigDecimal
                .reduce(BigDecimal.ZERO, BigDecimal::add); // add them all, starting from 0
    }

    /** Q2. Which deferred sales are overdue today? filter + sorted + toList */
    public List<Sale> overdue(LocalDate today) {
        return sales.stream()
                .filter(s -> s.isOverdue(today))
                .sorted(Comparator.comparing(Sale::getDueDate))   // oldest debt first
                .toList();                                         // Java 16+
    }

    /** Q3. How much does each customer owe us? groupingBy + reducing */
    public Map<String, BigDecimal> balanceByCustomer() {
        return sales.stream()
                .filter(s -> s.balance().signum() > 0)
                .collect(Collectors.groupingBy(
                        s -> s.getCustomer().displayName(),
                        TreeMap::new,                                         // sorted by name
                        Collectors.reducing(BigDecimal.ZERO, Sale::balance, BigDecimal::add)));
    }

    /** Q4. Revenue per month, in calendar order. */
    public Map<YearMonth, BigDecimal> revenueByMonth() {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        s -> YearMonth.from(s.getDate()),
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Sale::total, BigDecimal::add)));
    }

    /** Q5. How many sales of each payment type? groupingBy + counting */
    public Map<PaymentType, Long> countByPaymentType() {
        return sales.stream()
                .collect(Collectors.groupingBy(Sale::getPaymentType, Collectors.counting()));
    }

    /** Q6. Top N products by units sold. flatMap: each Sale has many lines. */
    public List<Map.Entry<String, Integer>> topProductsByUnits(int n) {
        Map<String, Integer> unitsBySku = sales.stream()
                .flatMap(s -> s.getLines().stream())                  // Stream<Sale> -> Stream<SaleLine>
                .collect(Collectors.groupingBy(
                        line -> line.product().getSku(),
                        Collectors.summingInt(SaleLine::quantity)));

        return unitsBySku.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))   // ties: alphabetical SKU
                .limit(n)
                .toList();
    }

    /** Q7. Revenue per product category (TIRE vs SPARE_PART). */
    public Map<String, BigDecimal> revenueByCategory() {
        return sales.stream()
                .flatMap(s -> s.getLines().stream())
                .collect(Collectors.groupingBy(
                        line -> line.product().category(),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, SaleLine::lineTotal, BigDecimal::add)));
    }

    /** Q8. Split sales into fully paid (true) and not fully paid (false). partitioningBy */
    public Map<Boolean, List<Long>> paidVersusUnpaid() {
        return sales.stream()
                .collect(Collectors.partitioningBy(
                        s -> s.balance().signum() == 0,
                        Collectors.mapping(Sale::id, Collectors.toList())));
    }

    /** Q9. The biggest single sale, if there is one. max returns Optional */
    public Optional<Sale> biggestSale() {
        return sales.stream().max(Comparator.comparing(Sale::total));
    }

    /** Q10. Names of customers who bought a given product. distinct */
    public List<String> customersWhoBought(Product product) {
        return sales.stream()
                .filter(s -> s.getLines().stream().anyMatch(l -> l.product().equals(product)))
                .map(Sale::getCustomer)
                .map(Customer::displayName)
                .distinct()
                .sorted()
                .toList();
    }
}
