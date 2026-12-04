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

This first version uses the facilitator's `InMemoryRepository`, so records reset when the program exits. It does not yet connect to MySQL. Import batches also need their own persistent records for source country, import date, unit cost, resale price, and remaining quantity. Those will be designed with the SQL schema in the next phase, then the repository layer can be replaced by JDBC-backed repositories.

The assignment PDF is the requirement source; the facilitator code and the separate design example are learning references. This project intentionally omits the course exercise TODOs and generated `target/` files.

## Next: MySQL database

See [MYSQL_DATABASE_GUIDE.md](MYSQL_DATABASE_GUIDE.md) for designing the relational schema, practicing MySQL relationships, and replacing the in-memory repositories with JDBC.
