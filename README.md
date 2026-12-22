# Smart EV Charging Network Manager

Java 21, MySQL 8, JDBC, Maven and JUnit 5 console application for the Hexaware capstone.

## Requirements
- JDK 21 or newer
- Maven 3.9 or newer
- MySQL 8.0 or newer

## Database setup
1. From the project root, copy `db.properties.example` to `db.properties`.
2. Edit `db.properties` with your local MySQL hostname, port, database name, username and password. Never commit this file.
3. Create and initialise the application database: `mysql -u root -p < database/01_schema.sql`.
4. Load sample data: `mysql -u root -p SmartEVDB < database/02_sample_data.sql`.
5. For integration tests, create the separate test database: `mysql -u root -p < database/05_test_schema.sql`.
6. Edit `src/test/resources/db-test.properties` with credentials for the test database. Tests clear and recreate table data in this database; never point it at production data.

`DBConnection` reads `db.properties` by default. To select another properties file, set the JVM property `-Dsmartev.db.config=path/to/file.properties`. The integration tests set this to `src/test/resources/db-test.properties`.

## Run
- Start the application without running tests: `./run.sh` (Windows: `run.bat`).
- Run the test suite separately: `./test.sh` (Windows: `test.bat`) or `mvn clean test`.
- Direct application command: `mvn -q compile exec:java`.
You can also run `main.MainModule` from an IDE after importing the Maven project.

## Console menu
1 Add station; 2 Add charger; 3 List stations; 4 Register driver; 5 List drivers; 6 Register vehicle; 7 Search chargers; 8 Reserve charger; 9 Cancel reservation; 10 Start charging; 11 End charging; 12 Settle invoice; 13 R1 station utilisation (enter start and end dates); 14 R2 revenue by city; 15 R3 energy by driver; 16 Export invoices CSV; 17 Update station; 18 Delete station; 19 Update charger status; 20 Delete charger; 21 Update charger; 22 Search stations; 23 Confirm reservation; 24 List connector types; 25 List chargers by station; 26 List all reservations; 27 List reservations by driver; 28 List charging sessions; 29 List invoices (all or unpaid); 30 List vehicles by driver; 0 Exit.

## Business rules and lifecycle
- Reservation lifecycle: `REQUESTED -> CONFIRMED -> COMPLETED`; a `REQUESTED` or `CONFIRMED` reservation can become `CANCELLED`.
- Both `REQUESTED` and `CONFIRMED` reservations block overlapping time slots. Back-to-back slots are allowed.
- A vehicle must support the charger's connector type.
- A charger in `MAINTENANCE` cannot be reserved or started. `IN_USE` does not prevent future non-overlapping reservations.
- Only `CONFIRMED` reservations can start a charging session.
- Energy must be greater than zero. Invoice amount is `energy_kwh × tariff_per_kwh`, rounded to two decimals using `HALF_UP`.
- Wallet settlement is atomic: sufficient balance debits the wallet and marks the invoice `PAID`; insufficient balance leaves the wallet unchanged and invoice `UNPAID`.
- Driver email must be valid; phone must contain 10–15 digits. Registration numbers must contain 4–20 characters.

## Reports
- **R1 station utilisation:** for a user-selected half-open period `[startDate 00:00, endDate 00:00)`, reserved hours are the overlap of each `CONFIRMED` or `COMPLETED` reservation with the period. Available hours are `charger count × hours in period`. Utilisation percentage is `reserved hours / available hours × 100`. Reservations are clipped to the selected period; stations with no chargers have zero utilisation.
- **R2 revenue by city:** sum of `PAID` invoices; `LEFT JOIN` and `COALESCE` retain cities with zero revenue.
- **R3 energy by driver:** sum of completed charging-session kWh for each driver.

## SQL scripts
- `database/01_schema.sql`: nine-table schema, constraints, junction table and revenue view.
- `database/02_sample_data.sql`: illustrative master and transaction records, including requested and cancelled reservations; sample wallet balances are net of the seeded paid invoices.
- `database/03_reports.sql`: R1–R3 SQL reference queries.
- `database/04_transaction_examples.sql`: transaction commit and insufficient-balance rollback examples.
- `database/05_test_schema.sql`: isolated `SmartEVDB_Test` schema for JUnit integration tests.

## Project layers
`entity` contains data objects; `dao` contains service contracts and JDBC/business operations; `exception` contains domain exceptions; `util` contains database configuration; `main` contains console interaction; tests live in `src/test/java/tests`.

## Assumptions
- Database timestamps use MySQL `DATETIME`; console timestamps use `yyyy-MM-dd HH:mm`.
- Report end date is exclusive; report start date is inclusive.
- A charger has one connector type. Vehicle-to-connector support is many-to-many through `VehicleConnector`.
- A reservation can produce zero or one charging session; a session can have at most one invoice.
- Invoice settlement may be retried later when an invoice remains unpaid.
- The transaction demonstration script requires an un-invoiced completed session for its commit path; it does not reuse or charge an existing paid invoice.
- `db.properties` and test credentials are local configuration and must not be committed.

## AI assistance disclosure
AI assistance was used to review and revise parts of the project, documentation, SQL examples and tests. The project owner should review, understand, run and validate the implementation before submission.

## ER diagram
The editable Mermaid source is `docs/er-diagram.md`; the exported image is `docs/er-diagram.png`. Regenerate with Mermaid CLI:
`npx -y @mermaid-js/mermaid-cli -i docs/er-diagram.md -o docs/er-diagram.png`.

## Screenshots
Add your own screenshots after running the application and test suite:
- [ ] Main console menu
- [ ] A1 – reservation conflict message
- [ ] A2 – invoice, wallet deduction and insufficient-balance message
- [ ] R1 – station utilisation report
- [ ] R2 – revenue by city report
- [ ] R3 – energy by driver report
- [ ] Passing Maven test report (`target/surefire-reports`)
