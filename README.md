# Job019 — Payment Processing Code Challenge

A small Java 21 / Spring Boot 4 project built for a technical interview: it holds a list of payments in memory and answers common business questions about them with the Java Streams API.

## What it does

`PaymentProcessor` works on a list of `Payment` records (`id`, `amount`, `currency`, `status`) and supports:

| Feature | Method | How |
|---|---|---|
| Add a payment | `addPayment(Payment)` | Appends to an in-memory list (rejects `null`) |
| List all payments | `getAllPayments()` | Returns a defensive copy, so callers cannot change internal state |
| Filter by status | `getPaymentsByStatus(PaymentStatusEnum)` | `stream().filter(...).toList()` |
| Statistics per currency | `calculateStatisticsByCurrency()` | Returns `Map<Currency, PaymentStats>`, ordered by currency code |
| Sort by amount (descending) | `getPaymentsSortedByAmountDesc()` | `Comparator.comparing(Payment::amount).reversed()` |
| Parallel processing simulation | `processPaymentParallel()` | `parallelStream()`; a demo only, see Design decisions |

`PaymentStats` holds, for one currency:

- `totalCount`: number of payments in that currency, any status
- `successCount`: number of `SUCCESS` payments
- `totalAmount`: sum of `SUCCESS` amounts; `0.00` when there are none
- `averageAmount`: average of `SUCCESS` amounts, scale 2, `RoundingMode.HALF_EVEN`; `0.00` when there are none

Payment status is an enum: `PENDING`, `SUCCESS`, `FAILED`.

### Validation

`Payment` is an immutable record that validates in its compact constructor, so an invalid payment cannot be created:

- `id` is not blank
- `amount` is not `null` and not negative
- `currency` is a valid ISO 4217 code (checked with `java.util.Currency`), e.g. `USD`, `EUR`, `BRL`
- `status` is not `null`

## Project structure

```
src/main/java/com/thaloz/job019/
├── Payment.java              # Payment record with validation
├── PaymentStats.java         # Per-currency statistics record
├── PaymentStatusEnum.java    # PENDING | SUCCESS | FAILED
├── PaymentProcessor.java     # Business logic (filters, stats, sorting, parallel demo)
├── PaymentStatsApp.java      # Console demo with sample payments
└── Job019Application.java    # Spring Boot entry point

src/test/java/com/thaloz/job019/
├── PaymentTest.java              # Record validation
├── PaymentProcessorTest.java     # Processor behaviour, rounding, edge cases
└── Job019ApplicationTests.java   # Spring context loads without a database
```

## Tech stack

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, JMS with embedded ActiveMQ)
- PostgreSQL driver (only used with the `postgres` profile)
- JUnit 5 + AssertJ
- Maven (wrapper included)

The core logic in `PaymentProcessor` is plain Java and does not depend on Spring. The Spring Boot setup is the base for extending the challenge into a service.

## How to run

**Tests:**

```bash
./mvnw test
```

The unit tests are plain JUnit (no Spring context, no database).

**Console demo:**

```bash
./mvnw -q compile
java -cp target/classes com.thaloz.job019.PaymentStatsApp
```

It creates 5 sample payments in USD, EUR and GBP and prints: all payments, successful payments, statistics per currency, payments sorted by amount (highest first), and the parallel processing simulation.

**Spring Boot application, no database (default):**

```bash
./mvnw spring-boot:run
```

DataSource and JPA auto-configuration are excluded by default, so the app starts without PostgreSQL.

**Spring Boot application with PostgreSQL:**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

This needs a local PostgreSQL with a `job019` database. The `postgres` profile (`src/main/resources/application-postgres.properties`) holds local development values only; override them with environment variables (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`) anywhere else.

## Design decisions

- **`BigDecimal` for money, never `double`.** Binary floating point cannot represent most decimal amounts exactly (`0.1 + 0.2 != 0.3`), and small errors add up in totals and reconciliation. Amounts are summed with `reduce(BigDecimal.ZERO, BigDecimal::add)`. The average uses scale 2 and `HALF_EVEN` (banker's rounding), which avoids the upward bias of `HALF_UP` over many operations.
- **Totals per currency.** Adding 100 USD to 100 EUR gives a number that means nothing. Statistics are grouped by `java.util.Currency`; converting to one reporting currency would need an explicit FX rate source and timestamp, which is out of scope.
- **Records and validation at the boundary.** `Payment` and `PaymentStats` are immutable records. Invalid data fails fast when it is created instead of producing wrong numbers later.
- **Streams over loops.** Filters, statistics and sorting are declarative and easy to read. `Stream.toList()` returns unmodifiable lists.
- **Encapsulation.** The internal list is never exposed; `getAllPayments()` returns a copy, and the stats map is unmodifiable.

**What a production version would add:**

- **Idempotency:** an idempotency key per payment request, so a client or network retry never charges twice.
- **Persistence:** payments stored in a database (e.g. PostgreSQL) with a state machine for status transitions and an audit trail.
- **Outbox / queue:** a transactional outbox and a message queue for reliable, retryable processing, instead of in-process `parallelStream()`.
- **Observability:** structured logs with correlation IDs, metrics (throughput, failure rate, latency per currency) and tracing.

## Author

Rodrigo Leôncio — Senior Backend Engineer (Java, Spring Boot, AWS, distributed systems)
[LinkedIn](https://www.linkedin.com/in/rodrigobrunols/)
