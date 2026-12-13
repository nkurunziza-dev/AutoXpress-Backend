# AutoXpress Java Backend (Phase 1)

A small Java 21 console backend for the AutoXpress assignment. It reuses the facilitator's domain models, payment types, sale rules, reports, and repository pattern from `autoxpress-core`.

## What it can do

- View sample tire and spare-part stock.
- Receive stock into the current product quantity.
- Record cash and deferred sales with multiple product lines.
- Record later installments and prevent payments above the remaining balance.
- Enforce stock availability and the existing organization credit-limit rule.
- View balances and overdue deferred sales.
- Record and list tire-clinic jobs with calculated fees.

## Run it

Install JDK 21 and Maven, then run these commands from this folder:

```text
mvn package
java -jar target/autoxpress-demo-1.0.0.jar
```

The starting sample customers and products come from the facilitator's `SampleData` class. Currency amounts are entered in UGX using digits only, for example `350000`.

## Current phase boundary

This first version uses the facilitator's `InMemoryRepository`, so records reset when the program exits. It does not yet connect to MySQL. The brief explicitly requires unit cost and resale price to be recorded for each import batch (and says other batch details are also recorded, without listing them). This prototype has no batch records. The remaining fields should be decided during database analysis, then the repository layer can be replaced by JDBC-backed repositories.

## Assignment requirement coverage

The brief asks for Java interfaces and a relational SQL database to digitize the tire/spare-part import book, sales book, and tire-clinic book. This runnable app is a **Java phase-one prototype**, not the complete SQL assignment.

| Brief point | Current implementation | Status |
| --- | --- | --- |
| New and used imported tires, in varied sizes | `Tire`, `Condition`, sample catalog, and stock view | Partial: aggregate stock only, no vehicle-fit field, and no import batches |
| Spare parts sourced from Italy, Germany, Japan, Kenya, and China | `SparePart` stores origin country; samples show Japan, China, and Kenya | Partial: no guided intake or batch history; sample countries are not exhaustive |
| Record each batch's unit cost and resale price | `Product` stores one current sale price and total quantity | Missing: no batch-level cost/resale record; other batch details have not yet been defined |
| Sales book for individuals and organizations, cash and deferred | `Sale`, `SaleLine`, `Customer`, and `SaleService` | Partial: in-memory only; organization debt remains credit-limit checked |
| Tire clinic service and repair book | `ClinicJob`, `ClinicServiceType`, and clinic menu | Partial: one service per job and in-memory only |
| Relational database and corresponding Java interfaces | Generic `Repository` interface with `InMemoryRepository` implementation | Missing for assignment completion: no schema, JDBC repository, or SQL persistence in this app |

The relevant Java comments explain which brief point each model or service supports and where the prototype stops. The facilitator's organization credit limit remains as an extra rule for organizations; individuals can also use deferred sales as stated in the assignment.

The assignment PDF is the requirement source. `output/pdf/AutoXpress_Database_and_Java_Design_Examples.pdf` is a worked design reference, not a checklist to copy unchanged. The English presentation and deep-guide PDFs describe a separate project and are not requirements for this app. This project intentionally omits the course exercise TODOs and generated `target/` files.

## Next: MySQL database

See [MYSQL_DATABASE_GUIDE.md](MYSQL_DATABASE_GUIDE.md) for designing the relational schema, practicing MySQL relationships, and replacing the in-memory repositories with JDBC.
