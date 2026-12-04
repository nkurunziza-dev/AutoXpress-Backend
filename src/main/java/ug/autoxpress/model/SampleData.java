package ug.autoxpress.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Realistic sample records used in demos, exercises and tests. All names and numbers are invented. */
public final class SampleData {

    private SampleData() { }   // utility class: no objects

    public static final Tire BRIDGESTONE_15 =
            new Tire("TYR-0001", "Bridgestone", "195/65R15", Condition.NEW, ugx(350_000), 40);
    public static final Tire MICHELIN_16 =
            new Tire("TYR-0002", "Michelin", "205/55R16", Condition.NEW, ugx(480_000), 12);
    public static final Tire DUNLOP_13_USED =
            new Tire("TYR-0003", "Dunlop", "175/70R13", Condition.USED, ugx(90_000), 25);
    public static final Tire YOKOHAMA_17 =
            new Tire("TYR-0004", "Yokohama", "265/65R17", Condition.NEW, ugx(720_000), 3);
    public static final SparePart BRAKE_PADS =
            new SparePart("SPR-0001", "Brake pads (front)", "04465-0K290", "Toyota", "Japan", ugx(185_000), 18);
    public static final SparePart OIL_FILTER =
            new SparePart("SPR-0002", "Oil filter", "15400-PLM-A02", "Honda", "China", ugx(25_000), 60);
    public static final SparePart SHOCK_ABSORBER =
            new SparePart("SPR-0003", "Shock absorber (rear)", "KYB-343459", "Nissan", "Kenya", ugx(260_000), 2);

    public static final IndividualCustomer OKELLO =
            new IndividualCustomer("C-001", "Okello James", "+256700000001");
    public static final IndividualCustomer NAMBI =
            new IndividualCustomer("C-002", "Nambi Sarah", "+256700000002");
    public static final OrganizationCustomer SAFE_BODA =
            new OrganizationCustomer("C-101", "SafeBoda Fleet Ltd", "1000123456", "+256414000101", ugx(10_000_000));
    public static final OrganizationCustomer KCCA =
            new OrganizationCustomer("C-102", "City Works Department", "1000654321", "+256414000102", ugx(25_000_000));

    public static List<Product> products() {
        return List.of(BRIDGESTONE_15, MICHELIN_16, DUNLOP_13_USED, YOKOHAMA_17,
                BRAKE_PADS, OIL_FILTER, SHOCK_ABSORBER);
    }

    public static List<Customer> customers() {
        return List.of(OKELLO, NAMBI, SAFE_BODA, KCCA);
    }

    /** Eight sales across October and November 2026. */
    public static List<Sale> sales() {
        Sale s1 = sale(1L, OKELLO, LocalDate.of(2026, 10, 3), PaymentType.CASH, null,
                new SaleLine(BRIDGESTONE_15, 4, ugx(350_000)));
        s1.recordPayment(s1.total());

        Sale s2 = sale(2L, SAFE_BODA, LocalDate.of(2026, 10, 10), PaymentType.DEFERRED,
                LocalDate.of(2026, 11, 9),
                new SaleLine(DUNLOP_13_USED, 10, ugx(90_000)),
                new SaleLine(OIL_FILTER, 10, ugx(25_000)));
        s2.recordPayment(ugx(500_000));                         // still owes 650,000 - overdue

        Sale s3 = sale(3L, NAMBI, LocalDate.of(2026, 10, 21), PaymentType.CASH, null,
                new SaleLine(BRAKE_PADS, 1, ugx(185_000)));
        s3.recordPayment(s3.total());

        Sale s4 = sale(4L, KCCA, LocalDate.of(2026, 10, 28), PaymentType.DEFERRED,
                LocalDate.of(2026, 12, 27),
                new SaleLine(YOKOHAMA_17, 4, ugx(720_000)),
                new SaleLine(SHOCK_ABSORBER, 2, ugx(260_000)));  // not yet due

        Sale s5 = sale(5L, OKELLO, LocalDate.of(2026, 11, 2), PaymentType.CASH, null,
                new SaleLine(OIL_FILTER, 2, ugx(25_000)));
        s5.recordPayment(s5.total());

        Sale s6 = sale(6L, SAFE_BODA, LocalDate.of(2026, 11, 5), PaymentType.DEFERRED,
                LocalDate.of(2026, 11, 20),
                new SaleLine(BRIDGESTONE_15, 8, ugx(340_000)));   // negotiated price
        s6.recordPayment(ugx(2_720_000));                       // fully paid

        Sale s7 = sale(7L, NAMBI, LocalDate.of(2026, 11, 14), PaymentType.CASH, null,
                new SaleLine(MICHELIN_16, 2, ugx(480_000)));
        s7.recordPayment(s7.total());

        Sale s8 = sale(8L, KCCA, LocalDate.of(2026, 11, 18), PaymentType.DEFERRED,
                LocalDate.of(2026, 11, 25),
                new SaleLine(MICHELIN_16, 4, ugx(470_000)));
        s8.recordPayment(ugx(1_000_000));                       // owes 880,000 - overdue after 25 Nov

        return List.of(s1, s2, s3, s4, s5, s6, s7, s8);
    }

    private static Sale sale(Long id, Customer c, LocalDate date, PaymentType type, LocalDate due,
                             SaleLine... lines) {               // varargs: any number of lines
        Sale s = new Sale(id, c, date, type, due);
        for (SaleLine l : lines) {
            s.addLine(l);
        }
        return s;
    }

    public static BigDecimal ugx(long amount) {
        return BigDecimal.valueOf(amount);
    }
}
