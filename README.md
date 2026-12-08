# Job019 — Payment Processing Code Challenge

A small Java project built for a technical interview: it holds a list of payments in memory and answers common business questions about them using the Java Streams API.

## What it does

`PaymentProcessor` works on a list of `Payment` objects (id, amount, currency, status) and supports:

| Feature | Method | How |
|---|---|---|
| Add a payment | `addPayment(Payment)` | Appends to an in-memory list |
| List all payments | `getAllPayments()` | Returns a defensive copy, so callers cannot change internal state |
| Filter by status | `getPaymentByStatus(PaymentStatusEnum)` | `stream().filter(...)` |
| Statistics | `calculateStatistics()` | One pass with `DoubleSummaryStatistics` over successful payments: total count, success count, total amount, average amount |
| Sort by amount (descending) | `getPaymentsSortByAmountDesc()` | `Comparator.comparingDouble(Payment::getAmount).reversed()` |
| Parallel processing simulation | `processPaymentParallel()` | `parallelStream()` to simulate concurrent processing of independent payments |

Payment status is modeled with an enum: `PENDING`, `SUCCESS`, `FAILED`.

## Project structure

```
src/main/java/com/thaloz/job019/
├── Payment.java              # Payment model
├── PaymentStatusEnum.java    # PENDING | SUCCESS | FAILED
├── PaymentProcessor.java     # Business logic (filters, stats, sorting, parallel)
├── PaymentStatsApp.java      # Console demo with sample payments
└── Job019Application.java    # Spring Boot entry point (scheduling enabled)
```

## Tech stack

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, JMS with embedded ActiveMQ)
- PostgreSQL driver
- Maven (wrapper included)

The Spring Boot setup (JPA, PostgreSQL and an `AuditQueue` JMS destination) is the base for extending the challenge into a service. The core logic in `PaymentProcessor` is plain Java and does not depend on Spring.

## How to run

**Console demo (no database needed):**

```bash
./mvnw -q compile
java -cp target/classes com.thaloz.job019.PaymentStatsApp
```

It creates 5 sample payments in USD, EUR and GBP and prints: all payments, successful payments, statistics, payments sorted by amount (highest first), and the parallel processing simulation.

**Spring Boot application:** needs a local PostgreSQL with a `job019` database (see `src/main/resources/application.properties`):

```bash
./mvnw spring-boot:run
```

## Design notes

- **Streams over loops:** filters, statistics and sorting are declarative and easy to read.
- **Single pass for statistics:** `DoubleSummaryStatistics` gets count, sum and average in one iteration.
- **Encapsulation:** the internal list is never exposed directly.
- **Parallel streams:** used only for independent, CPU or I/O-like work per payment. For real money movement, a production version would add idempotency keys, `BigDecimal` for amounts, persistence and a message queue for retries.

## Author

Rodrigo Leôncio — Senior Backend Engineer (Java, Spring Boot, AWS, distributed systems)
[LinkedIn](https://www.linkedin.com/in/rodrigobrunols/)
