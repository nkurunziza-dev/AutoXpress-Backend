# AutoXpress Spring Boot App

Java 21, Spring Boot, Thymeleaf, JDBC, and MySQL application for managing products, stock batches, customers, sales, payments, and tire-clinic jobs.

## Run in IntelliJ

1. Open this folder as a Maven project and reload `pom.xml`.
2. Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the `AutoXpressApplication` run configuration's environment variables. The project root `.env` file is not loaded automatically by Java or Spring Boot.
3. Run `ug.autoxpress.AutoXpressApplication`.
4. Open `http://localhost:8080/` while the application is running.

The app expects the MySQL database and tables to exist already. Configure the schema with the SQL guide; `spring.sql.init.mode=never` prevents Spring from creating or changing tables at startup.

## Main request flow

Browser pages and API requests enter through `web` controllers, business rules run in database-backed classes in `service`, and SQL is issued through `repository` classes using `JdbcTemplate`. Sales use a database transaction so sale rows, stock changes, and initial payment succeed or roll back together.

The old console prototype is kept in the sibling `autoXpress-java` project.
