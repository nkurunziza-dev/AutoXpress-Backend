package ug.autoxpress.application;

import ug.autoxpress.inventory.InMemoryRepository;
import ug.autoxpress.inventory.Repository;
import ug.autoxpress.model.*;
import ug.autoxpress.payment.CashPayment;
import ug.autoxpress.payment.DeferredPayment;
import ug.autoxpress.payment.Payment;
import ug.autoxpress.payment.ReceiptPrinter;
import ug.autoxpress.reports.SalesReport;
import ug.autoxpress.service.CatalogService;
import ug.autoxpress.service.ClinicService;
import ug.autoxpress.service.OrderItem;
import ug.autoxpress.service.PaymentService;
import ug.autoxpress.service.SaleService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Small runnable console interface for the AutoXpress business backend. */
public final class BackendApplication {
    private final Scanner input = new Scanner(System.in);
    // These repositories back the stock, customer, sales, and clinic workflows for
    // this runnable phase. They are in-memory; SQL persistence remains outstanding.
    private final Repository<Product, String> products = new InMemoryRepository<>();
    private final Repository<Customer, String> customers = new InMemoryRepository<>();
    private final Repository<Sale, Long> sales = new InMemoryRepository<>();
    private final Repository<ClinicJob, Long> jobs = new InMemoryRepository<>();
    private final Clock clock = Clock.systemDefaultZone();
    private final CatalogService catalog = new CatalogService(products);
    private final SaleService saleService = new SaleService(products, sales, clock);
    private final ClinicService clinicService = new ClinicService(jobs, clock);
    private final PaymentService paymentService = new PaymentService(sales);

    private BackendApplication() {
        SampleData.products().forEach(products::save);
        SampleData.customers().forEach(customers::save);
    }

    public static void main(String[] args) {
        new BackendApplication().run();
    }

    private void run() {
        System.out.println("AutoXpress Uganda - Java backend demo");
        System.out.println("Data is held in memory for this first version and resets when the app closes.");
        boolean running = true;
        while (running) {
            System.out.println("\n1. View stock  2. Receive stock  3. Record sale  4. Record installment"
                    + "  5. View sales/debtors  6. Record clinic job  7. View clinic jobs  0. Exit");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> showStock();
                    case 2 -> receiveStock();
                    case 3 -> recordSale();
                    case 4 -> recordInstallment();
                    case 5 -> showSales();
                    case 6 -> recordClinicJob();
                    case 7 -> showClinicJobs();
                    case 0 -> running = false;
                    default -> System.out.println("Choose one of the listed options.");
                }
            } catch (RuntimeException e) {
                System.out.println("Could not complete that action: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private void showStock() {
        System.out.println("\nStock:");
        for (Product product : catalog.listProducts()) {
            System.out.printf("%s | %s | UGX %s | quantity %d%n", product.getSku(), product.describe(),
                    product.getUnitPrice().toPlainString(), product.getQuantityInStock());
        }
    }

    private void receiveStock() {
        showStock();
        Product product = catalog.findProduct(readRequired("SKU to receive: "));
        int quantity = readPositiveInt("Quantity received: ");
        catalog.receiveStock(product.getSku(), quantity);
        System.out.printf("Received %d of %s. New quantity: %d%n", quantity,
                product.getName(), product.getQuantityInStock());
        System.out.println("Note: import cost, source country and per-batch history will be added with the SQL design.");
    }

    private void recordSale() {
        Customer customer = chooseCustomer();
        List<OrderItem> items = new ArrayList<>();
        boolean addMore = true;
        while (addMore) {
            showStock();
            Product product = catalog.findProduct(readRequired("Product SKU: "));
            int quantity = readPositiveInt("Quantity: ");
            items.add(new OrderItem(product.getSku(), quantity));
            addMore = readYesNo("Add another item? (y/n): ");
        }

        Payment payment;
        String paymentType = readRequired("Payment (cash/deferred): ").toLowerCase();
        if (paymentType.equals("cash")) {
            payment = new CashPayment();
        } else if (paymentType.equals("deferred")) {
            BigDecimal deposit = readMoney("Deposit paid now (UGX): ");
            LocalDate dueDate = readDate("Due date (yyyy-mm-dd): ");
            if (!dueDate.isAfter(LocalDate.now(clock))) {
                throw new IllegalArgumentException("Due date must be in the future.");
            }
            payment = new DeferredPayment(deposit, dueDate);
        } else {
            throw new IllegalArgumentException("Enter cash or deferred.");
        }

        Sale sale = saleService.sell(customer, items, payment);
        ReceiptPrinter.print(sale);
    }

    private Customer chooseCustomer() {
        List<Customer> all = customers.findAll();
        System.out.println("Customers:");
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("%d. %s (%s)%n", i + 1, all.get(i).displayName(), all.get(i).id());
        }
        int selected = readInt("Customer number: ");
        if (selected < 1 || selected > all.size()) {
            throw new IllegalArgumentException("Select a listed customer.");
        }
        return all.get(selected - 1);
    }

    private void recordInstallment() {
        showSales();
        long saleId = readLong("Sale number: ");
        BigDecimal amount = readMoney("Payment amount (UGX): ");
        Sale sale = paymentService.recordPayment(saleId, amount);
        System.out.printf("Payment saved for sale #%d. Remaining balance: UGX %s.%n",
                sale.id(), sale.balance().toPlainString());
    }

    private void showSales() {
        List<Sale> all = sales.findAll();
        if (all.isEmpty()) {
            System.out.println("No sales recorded yet.");
            return;
        }
        for (Sale sale : all) {
            System.out.printf("#%d | %s | %s | total UGX %s | balance UGX %s | due %s%n",
                    sale.id(), sale.getDate(), sale.getCustomer().displayName(), sale.total().toPlainString(),
                    sale.balance().toPlainString(), sale.getDueDate() == null ? "-" : sale.getDueDate());
        }
        List<Sale> overdue = new SalesReport(all).overdue(LocalDate.now(clock));
        System.out.println("Overdue unpaid sales: " + overdue.size());
    }

    private void recordClinicJob() {
        System.out.println("Clinic services:");
        ClinicServiceType[] types = ClinicServiceType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.printf("%d. %s (UGX %s%s)%n", i + 1, types[i].label(),
                    types[i].standardFee().toPlainString(), types[i].chargedPerTire() ? " per tire" : " per vehicle");
        }
        int selected = readInt("Service number: ");
        if (selected < 1 || selected > types.length) {
            throw new IllegalArgumentException("Select a listed service.");
        }
        String plate = readRequired("Vehicle plate: ");
        int tireCount = readPositiveInt("Number of tires involved (1-6): ");
        ClinicJob job = clinicService.recordJob(plate, types[selected - 1], tireCount);
        System.out.printf("Clinic job #%d saved. Fee: UGX %s.%n", job.id(), job.fee().toPlainString());
    }

    private void showClinicJobs() {
        List<ClinicJob> all = clinicService.listJobs();
        if (all.isEmpty()) {
            System.out.println("No clinic jobs recorded yet.");
            return;
        }
        for (ClinicJob job : all) {
            System.out.printf("#%d | %s | %s | tires %d | %s | UGX %s%n", job.id(), job.date(),
                    job.vehiclePlate(), job.tireCount(), job.service().label(), job.fee().toPlainString());
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException e) { System.out.println("Enter a whole number."); }
        }
    }

    private long readLong(String prompt) {
        try { return Long.parseLong(readRequired(prompt)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Enter a valid sale number."); }
    }

    private int readPositiveInt(String prompt) {
        int value = readInt(prompt);
        if (value <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        return value;
    }

    private BigDecimal readMoney(String prompt) {
        try {
            BigDecimal amount = new BigDecimal(readRequired(prompt));
            if (amount.signum() < 0) throw new IllegalArgumentException("Amount cannot be negative.");
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid amount using digits only.");
        }
    }

    private LocalDate readDate(String prompt) {
        try { return LocalDate.parse(readRequired(prompt)); }
        catch (RuntimeException e) { throw new IllegalArgumentException("Use the date format yyyy-mm-dd."); }
    }

    private boolean readYesNo(String prompt) {
        String answer = readRequired(prompt).toLowerCase();
        if (answer.equals("y")) return true;
        if (answer.equals("n")) return false;
        throw new IllegalArgumentException("Enter y or n.");
    }

    private String readRequired(String prompt) {
        System.out.print(prompt);
        String value = input.nextLine().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("A value is required.");
        return value;
    }
}
